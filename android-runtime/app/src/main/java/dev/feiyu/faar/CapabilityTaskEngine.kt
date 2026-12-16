package dev.feiyu.faar

import java.util.concurrent.atomic.AtomicBoolean

/**
 * Bounded, deterministic orchestration above NativeCapabilityBus.
 *
 * The engine never invents operations, retries controls, or treats dispatch as
 * proof of success. Every step is an exact capability invocation; approvals
 * are requested per invocation and verification is supplied by the caller.
 */
data class CapabilityTaskStep(
    val id: String,
    val invocation: CapabilityInvocation,
    val verifyAfterExecution: Boolean = false
)

data class CapabilityTask(
    val id: String,
    val steps: List<CapabilityTaskStep>,
    val timeoutMs: Long = 60_000L
)

enum class CapabilityTaskStatus {
    COMPLETED, PARTIAL, FAILED, CANCELLED, TIMED_OUT, INVALID
}

data class CapabilityTaskStepResult(
    val stepId: String,
    val status: ExecutionStatus,
    val summary: String,
    val errorCode: String? = null,
    val verified: Boolean? = null,
    val output: Map<String, String> = emptyMap(),
    val evidence: List<String> = emptyList()
)

data class CapabilityTaskResult(
    val taskId: String,
    val status: CapabilityTaskStatus,
    val completedSteps: Int,
    val totalSteps: Int,
    val stepResults: List<CapabilityTaskStepResult>,
    val summary: String
)

class CapabilityTaskCancellation {
    private val cancelled = AtomicBoolean(false)
    fun cancel() { cancelled.set(true) }
    fun isCancelled(): Boolean = cancelled.get()
}

class CapabilityTaskEngine(
    private val bus: NativeCapabilityBus,
    private val clock: () -> Long = { System.nanoTime() / 1_000_000L },
    private val maxSteps: Int = 20
) {
    init {
        require(maxSteps in 1..100) { "Task step limit must be between 1 and 100." }
    }

    /**
     * approvalProvider is called only when the bus says this exact invocation
     * needs approval. Returning null means the user declined or approval is
     * unavailable. verifier must independently inspect postconditions.
     */
    fun execute(
        task: CapabilityTask,
        cancellation: CapabilityTaskCancellation = CapabilityTaskCancellation(),
        approvalProvider: (CapabilityInvocation) -> CapabilityApproval?,
        verifier: (CapabilityTaskStep, CapabilityInvocationResult) -> Boolean = { _, _ -> false }
    ): CapabilityTaskResult {
        // Snapshot caller-owned collections before validation and execution.
        // A mutable plan must not be able to change after the user approves it.
        val stableTask = snapshot(task)
        val invalid = validate(stableTask)
        if (invalid != null) {
            return result(stableTask, CapabilityTaskStatus.INVALID, emptyList(), invalid)
        }

        val deadline = try {
            Math.addExact(clock(), stableTask.timeoutMs)
        } catch (_: ArithmeticException) {
            return result(stableTask, CapabilityTaskStatus.INVALID, emptyList(), "Task deadline overflowed.")
        }
        val results = ArrayList<CapabilityTaskStepResult>(stableTask.steps.size)

        for (step in stableTask.steps) {
            if (cancellation.isCancelled()) {
                return result(stableTask, CapabilityTaskStatus.CANCELLED, results, "Task cancelled before the next step.")
            }
            if (clock() >= deadline) {
                return result(stableTask, CapabilityTaskStatus.TIMED_OUT, results, "Task deadline reached before the next step.")
            }

            var invocationResult = bus.invoke(step.invocation)
            if (invocationResult.errorCode == "APPROVAL_REQUIRED") {
                val approval = try { approvalProvider(step.invocation) } catch (error: Exception) { null }
                if (approval == null) {
                    results += CapabilityTaskStepResult(
                        step.id, ExecutionStatus.NOT_STARTED,
                        "The required approval was not granted.", "APPROVAL_REQUIRED"
                    )
                    return result(stableTask, terminalStatus(results), results, "Task stopped because approval was not granted.")
                }
                if (cancellation.isCancelled()) {
                    return result(stableTask, CapabilityTaskStatus.CANCELLED, results, "Task cancelled before approved execution.")
                }
                if (clock() >= deadline) {
                    return result(stableTask, CapabilityTaskStatus.TIMED_OUT, results, "Task deadline reached before approved execution.")
                }
                invocationResult = bus.invoke(step.invocation, approval)
            }

            if (invocationResult.status != ExecutionStatus.COMPLETED) {
                results += CapabilityTaskStepResult(
                    step.id, invocationResult.status, invocationResult.summary, invocationResult.errorCode,
                    output = invocationResult.output.toMap(), evidence = invocationResult.evidence.toList()
                )
                return result(stableTask, terminalStatus(results), results, "Task stopped after a step did not complete.")
            }

            if (step.verifyAfterExecution) {
                val verified = try { verifier(step, invocationResult) } catch (_: Exception) { false }
                results += CapabilityTaskStepResult(
                    step.id,
                    if (verified) ExecutionStatus.COMPLETED else ExecutionStatus.UNVERIFIED,
                    if (verified) "Step completed and its postcondition was verified."
                    else "Operation was dispatched, but its postcondition could not be verified.",
                    if (verified) null else "OUTCOME_UNVERIFIED",
                    verified,
                    invocationResult.output.toMap(),
                    invocationResult.evidence.toList()
                )
                if (!verified) {
                    return result(stableTask, CapabilityTaskStatus.PARTIAL, results, "Task stopped because an outcome was not verified.")
                }
            } else {
                results += CapabilityTaskStepResult(
                    step.id, ExecutionStatus.COMPLETED,
                    invocationResult.summary, invocationResult.errorCode,
                    output = invocationResult.output.toMap(), evidence = invocationResult.evidence.toList()
                )
            }
        }

        return result(stableTask, CapabilityTaskStatus.COMPLETED, results, "All task steps completed.")
    }

    private fun snapshot(task: CapabilityTask): CapabilityTask = task.copy(
        steps = task.steps.map { step ->
            val invocation = step.invocation.copy(
                input = step.invocation.input.toMap(),
                dataEgress = step.invocation.dataEgress.map { egress ->
                    egress.copy(dataCategories = egress.dataCategories.toList())
                }
            )
            step.copy(invocation = invocation)
        }
    )

    private fun validate(task: CapabilityTask): String? {
        if (task.id.isBlank() || task.id.length > 80) return "Task id must contain 1 to 80 characters."
        if (task.steps.isEmpty()) return "Task must contain at least one step."
        if (task.steps.size > maxSteps) return "Task exceeds the configured step limit of $maxSteps."
        if (task.timeoutMs !in 1L..300_000L) return "Task timeout must be between 1 ms and 5 minutes."
        if (task.steps.any { it.id.isBlank() || it.id.length > 80 }) return "Every step needs a valid id."
        if (task.steps.map { it.id }.toSet().size != task.steps.size) return "Step ids must be unique."
        return null
    }

    private fun terminalStatus(results: List<CapabilityTaskStepResult>): CapabilityTaskStatus =
        if (results.any { it.status == ExecutionStatus.COMPLETED }) CapabilityTaskStatus.PARTIAL
        else CapabilityTaskStatus.FAILED

    private fun result(
        task: CapabilityTask,
        status: CapabilityTaskStatus,
        results: List<CapabilityTaskStepResult>,
        summary: String
    ) = CapabilityTaskResult(
        task.id, status, results.count { it.status == ExecutionStatus.COMPLETED },
        task.steps.size, results.toList(), summary
    )
}
