package dev.feiyu.faar

/**
 * A dependency-aware plan composed only of already-compiled native capability tasks.
 * The planner does not invent operations or bypass NativeCapabilityBus approvals.
 */
data class CapabilityPlanNode(
    val task: CapabilityTask,
    val dependsOn: Set<String> = emptySet()
)

data class CapabilityPlan(
    val id: String,
    val nodes: List<CapabilityPlanNode>
)

enum class CapabilityPlanStatus { COMPLETED, PARTIAL, FAILED, CANCELLED, INVALID }

data class CapabilityPlanResult(
    val planId: String,
    val status: CapabilityPlanStatus,
    val taskResults: List<CapabilityTaskResult>,
    val blockedTaskReasons: Map<String, String>,
    val summary: String
)

/**
 * Executes a bounded dependency graph in topological waves. Ordinary failures
 * block dependants while unrelated branches continue. An unknown side-effect
 * outcome is different: all further dispatch is halted until reconciliation.
 */
class CapabilityPlanEngine(
    private val taskEngine: CapabilityTaskEngine,
    private val maxTasks: Int = 20
) {
    init {
        require(maxTasks in 1..20) { "Plan task limit must be between 1 and 20." }
    }

    fun execute(
        plan: CapabilityPlan,
        cancellation: CapabilityTaskCancellation = CapabilityTaskCancellation(),
        approvalProvider: (CapabilityInvocation) -> CapabilityApproval?,
        verifier: (CapabilityTaskStep, CapabilityInvocationResult) -> Boolean = { _, _ -> false },
        onTaskResult: (CapabilityTaskResult) -> Unit = {}
    ): CapabilityPlanResult {
        val stablePlan = plan.copy(nodes = plan.nodes.map { node ->
            node.copy(task = taskEngine.snapshot(node.task), dependsOn = node.dependsOn.toSet())
        })
        val validation = validate(stablePlan)
        if (validation != null) {
            return CapabilityPlanResult(stablePlan.id, CapabilityPlanStatus.INVALID, emptyList(), emptyMap(), validation)
        }

        val pending = LinkedHashMap<String, CapabilityPlanNode>().apply {
            stablePlan.nodes.forEach { put(it.task.id, it) }
        }
        val results = LinkedHashMap<String, CapabilityTaskResult>()
        val blocked = LinkedHashMap<String, String>()

        while (pending.isNotEmpty()) {
            if (cancellation.isCancelled()) {
                pending.keys.forEach { blocked[it] = "Plan cancelled before this task became eligible." }
                break
            }

            // Propagate failed prerequisites without stopping unrelated branches.
            val blockedNow = pending.values.filter { node ->
                node.dependsOn.any { dependency ->
                    results[dependency]?.status?.let { it != CapabilityTaskStatus.COMPLETED } == true ||
                        dependency in blocked
                }
            }
            blockedNow.forEach { node ->
                val failed = node.dependsOn.firstOrNull { dependency ->
                    results[dependency]?.status?.let { it != CapabilityTaskStatus.COMPLETED } == true ||
                        dependency in blocked
                }
                blocked[node.task.id] = "Dependency '$failed' did not complete."
                pending.remove(node.task.id)
            }

            val ready = pending.values.filter { node ->
                node.dependsOn.all { results[it]?.status == CapabilityTaskStatus.COMPLETED }
            }
            if (ready.isEmpty()) {
                // validate() already rejects cycles; this is a defensive guard.
                pending.keys.forEach { blocked[it] = "No eligible task remained; dependency graph could not advance." }
                break
            }

            var unknownOutcome = false
            // Dispatch ready tasks individually so an unknown side-effect outcome
            // can stop the plan before another independent branch is submitted.
            for (node in ready) {
                val taskResult = taskEngine.executeBatch(
                    listOf(node.task),
                    cancellation = cancellation,
                    approvalProvider = approvalProvider,
                    verifier = verifier,
                    onTaskResult = onTaskResult
                ).single()
                results[taskResult.taskId] = taskResult
                pending.remove(node.task.id)
                if (taskResult.stepResults.any { it.outcomeUnknown }) {
                    unknownOutcome = true
                    break
                }
            }
            if (unknownOutcome) {
                // The device may still be changing. Halt every undispatched task;
                // a caller must reconcile the device before starting another plan.
                pending.keys.forEach { blocked[it] =
                    "Not dispatched because a previous operation has an unknown execution outcome."
                }
                pending.clear()
                break
            }
        }

        val completed = results.values.count { it.status == CapabilityTaskStatus.COMPLETED }
        val status = when {
            cancellation.isCancelled() -> CapabilityPlanStatus.CANCELLED
            blocked.isEmpty() && results.values.all { it.status == CapabilityTaskStatus.COMPLETED } ->
                CapabilityPlanStatus.COMPLETED
            completed > 0 -> CapabilityPlanStatus.PARTIAL
            results.isNotEmpty() -> CapabilityPlanStatus.FAILED
            else -> CapabilityPlanStatus.PARTIAL
        }
        return CapabilityPlanResult(
            plan.id,
            status,
            results.values.toList(),
            blocked.toMap(),
            "Completed $completed of ${stablePlan.nodes.size} tasks; ${blocked.size} tasks were blocked."
        )
    }

    private fun validate(plan: CapabilityPlan): String? {
        if (plan.id.isBlank() || plan.id.length > 80) return "Plan id must contain 1 to 80 characters."
        if (plan.nodes.isEmpty() || plan.nodes.size > maxTasks) return "Plan must contain 1 to $maxTasks tasks."
        val ids = plan.nodes.map { it.task.id }
        if (ids.any { it.isBlank() || it.length > 80 }) return "Every task needs a valid id."
        if (ids.size != ids.toSet().size) return "Task ids must be unique."
        val idSet = ids.toSet()
        plan.nodes.forEach { node ->
            val task = node.task
            if (task.id.isBlank() || task.id.length > 80) return "Task id must contain 1 to 80 characters."
            if (task.steps.isEmpty() || task.steps.size > 20) return "Task '${task.id}' must contain 1 to 20 steps."
            if (task.timeoutMs !in 1L..300_000L) return "Task '${task.id}' timeout must be between 1 ms and 5 minutes."
            if (task.steps.any { it.timeoutMs !in 1L..120_000L }) return "Task '${task.id}' contains a step timeout outside safe bounds."
            if (task.steps.any { it.id.isBlank() || it.id.length > 80 }) return "Task '${task.id}' contains an invalid step id."
            if (task.steps.map { it.id }.toSet().size != task.steps.size) return "Task '${task.id}' contains duplicate step ids."
            if (node.dependsOn.contains(task.id)) return "Task '${task.id}' cannot depend on itself."
            val missing = node.dependsOn - idSet
            if (missing.isNotEmpty()) return "Task '${task.id}' has unknown dependencies: ${missing.joinToString()}."
        }

        // Kahn's algorithm rejects cycles before any operation can be dispatched.
        val remaining = ids.toMutableSet()
        val resolved = mutableSetOf<String>()
        while (remaining.isNotEmpty()) {
            val ready = plan.nodes.filter { it.task.id in remaining && resolved.containsAll(it.dependsOn) }
            if (ready.isEmpty()) return "Plan contains a dependency cycle."
            ready.forEach {
                remaining.remove(it.task.id)
                resolved.add(it.task.id)
            }
        }
        return null
    }
}
