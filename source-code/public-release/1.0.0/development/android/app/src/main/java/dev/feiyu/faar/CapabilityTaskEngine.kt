package dev.feiyu.faar

import java.util.concurrent.CountDownLatch
import java.util.concurrent.ExecutionException
import java.util.concurrent.FutureTask
import java.util.concurrent.Semaphore
import java.util.concurrent.TimeUnit
import java.util.concurrent.TimeoutException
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
    val verifyAfterExecution: Boolean = false,
    val timeoutMs: Long = 15_000L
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
    val evidence: List<String> = emptyList(),
    /** True when a timed-out side effect may still be executing or its result is unknown. */
    val outcomeUnknown: Boolean = false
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
    /**
     * Runs independent tasks in order. A timeout with a known non-dispatched
     * outcome may be followed by another independent task. An unknown side-effect
     * outcome halts the batch until the caller reconciles device state.
     */
    fun executeBatch(
        tasks: List<CapabilityTask>,
        cancellation: CapabilityTaskCancellation = CapabilityTaskCancellation(),
        approvalProvider: (CapabilityInvocation) -> CapabilityApproval?,
        verifier: (CapabilityTaskStep, CapabilityInvocationResult) -> Boolean = { _, _ -> false },
        onTaskResult: (CapabilityTaskResult) -> Unit = {}
    ): List<CapabilityTaskResult> {
        require(tasks.size in 1..20) { "Task batch must contain between 1 and 20 independent tasks." }
        val stableTasks = tasks.map { snapshot(it) }
        require(stableTasks.map { it.id }.toSet().size == stableTasks.size) { "Task batch ids must be unique." }
        val results = ArrayList<CapabilityTaskResult>(stableTasks.size)
        for (task in stableTasks) {
            val taskResult = if (cancellation.isCancelled()) {
                result(task, CapabilityTaskStatus.CANCELLED, emptyList(), "Batch cancelled before this task was dispatched.")
            } else {
                execute(task, cancellation, approvalProvider, verifier = verifier)
            }
            results += taskResult
            try { onTaskResult(taskResult) } catch (_: Exception) { }
            if (taskResult.stepResults.any { it.outcomeUnknown }) {
                // A timed-out side effect may still be running. Do not dispatch
                // later batch items until the caller reconciles the unknown state.
                stableTasks.drop(results.size).forEach { pending ->
                    val skipped = result(
                        pending, CapabilityTaskStatus.CANCELLED, emptyList(),
                        "Not dispatched because a previous task has an unknown execution outcome."
                    )
                    results += skipped
                    try { onTaskResult(skipped) } catch (_: Exception) { }
                }
                break
            }
        }
        return results
    }
    fun execute(
        task: CapabilityTask,
        cancellation: CapabilityTaskCancellation = CapabilityTaskCancellation(),
        approvalProvider: (CapabilityInvocation) -> CapabilityApproval?,
        onStepResult: (CapabilityTaskStepResult) -> Unit = {},
        verifier: (CapabilityTaskStep, CapabilityInvocationResult) -> Boolean = { _, _ -> false }
    ): CapabilityTaskResult {
        val stableTask = snapshot(task)
        val invalid = validate(stableTask)
        if (invalid != null) return result(stableTask, CapabilityTaskStatus.INVALID, emptyList(), invalid)
        val deadline = try { Math.addExact(clock(), stableTask.timeoutMs) } catch (_: ArithmeticException) {
            return result(stableTask, CapabilityTaskStatus.INVALID, emptyList(), "Task deadline overflowed.")
        }
        val results = ArrayList<CapabilityTaskStepResult>(stableTask.steps.size)

        for (step in stableTask.steps) {
            if (cancellation.isCancelled()) return result(stableTask, CapabilityTaskStatus.CANCELLED, results, "Task cancelled before the next step.")
            val stepDeadline = try {
                minOf(deadline, Math.addExact(clock(), step.timeoutMs))
            } catch (_: ArithmeticException) {
                deadline
            }
            fun invokeWithinBudget(approval: CapabilityApproval?): CapabilityTaskStepResult {
                val remaining = stepDeadline - clock()
                if (remaining <= 0L) return CapabilityTaskStepResult(step.id, ExecutionStatus.FAILED, "Step time limit reached before dispatch.", "STEP_TIMEOUT")
                return runStepWithTimeout(step.id, remaining) {
                    val invocationResult = bus.invoke(step.invocation, approval)
                    val output = invocationResult.output.toMap()
                    val outcomeUnknown = invocationResult.status == ExecutionStatus.TIMED_OUT ||
                        output["outcome"] == "unknown" || output["retrySafe"] == "false"
                    CapabilityTaskStepResult(
                        step.id, invocationResult.status, invocationResult.summary, invocationResult.errorCode,
                        output = if (outcomeUnknown) output + mapOf("outcome" to "unknown", "retrySafe" to "false") else output,
                        evidence = invocationResult.evidence.toList(),
                        outcomeUnknown = outcomeUnknown
                    )
                }
            }

            var stepResult = invokeWithinBudget(null)
            if (stepResult.errorCode == "APPROVAL_REQUIRED") {
                // Approval may wait for UI input, so it must consume the same step budget.
                val approvalWaitMs = (stepDeadline - clock()).coerceAtLeast(0L)
                val approvalAttempt = requestApprovalWithTimeout(approvalWaitMs) { approvalProvider(step.invocation) }
                val approval = approvalAttempt.approval
                if (approvalAttempt.timedOut) {
                    stepResult = CapabilityTaskStepResult(step.id, ExecutionStatus.FAILED, "Approval wait exceeded the step time limit.", "STEP_TIMEOUT")
                } else if (approvalAttempt.errorCode == "TASK_CANCELLED") {
                    stepResult = CapabilityTaskStepResult(step.id, ExecutionStatus.NOT_STARTED, "Task cancelled while waiting for approval.", "TASK_CANCELLED")
                } else if (approvalAttempt.errorCode != null) {
                    val message = if (approvalAttempt.errorCode == "WORKER_CAPACITY_EXHAUSTED" ||
                        approvalAttempt.errorCode == "WORKER_START_FAILED") {
                        "Approval worker capacity is unavailable."
                    } else {
                        "The approval provider failed; no operation was dispatched."
                    }
                    stepResult = CapabilityTaskStepResult(step.id, ExecutionStatus.FAILED, message, approvalAttempt.errorCode)
                } else if (approval == null) {
                    stepResult = CapabilityTaskStepResult(step.id, ExecutionStatus.NOT_STARTED, "The required approval was not granted.", "APPROVAL_REQUIRED")
                } else if (cancellation.isCancelled()) {
                    stepResult = CapabilityTaskStepResult(step.id, ExecutionStatus.NOT_STARTED, "Task cancelled before approved execution.", "TASK_CANCELLED")
                } else {
                    stepResult = invokeWithinBudget(approval)
                }
            }

            if (stepResult.status == ExecutionStatus.COMPLETED && step.verifyAfterExecution) {
                val invocationResult = CapabilityInvocationResult(
                    stepResult.status, stepResult.summary, stepResult.output, stepResult.evidence, stepResult.errorCode
                )
                val verified = try { verifier(step, invocationResult) } catch (_: Exception) { false }
                stepResult = stepResult.copy(
                    status = if (verified) ExecutionStatus.COMPLETED else ExecutionStatus.UNVERIFIED,
                    summary = if (verified) "Step completed and its postcondition was verified." else "Operation was dispatched, but its postcondition could not be verified.",
                    errorCode = if (verified) null else "OUTCOME_UNVERIFIED",
                    verified = verified
                )
            }

            results += stepResult
            safelyNotify(onStepResult, stepResult)
            if (stepResult.status != ExecutionStatus.COMPLETED) {
                val status = when {
                    stepResult.errorCode == "TASK_CANCELLED" -> CapabilityTaskStatus.CANCELLED
                    stepResult.errorCode == "STEP_TIMEOUT" || stepResult.outcomeUnknown -> CapabilityTaskStatus.TIMED_OUT
                    else -> terminalStatus(results)
                }
                return result(stableTask, status, results, "Task stopped after a step did not complete.")
            }
        }
        return result(stableTask, CapabilityTaskStatus.COMPLETED, results, "All task steps completed.")
    }

    private data class ApprovalAttempt(
        val approval: CapabilityApproval?,
        val timedOut: Boolean = false,
        val errorCode: String? = null
    )

    private fun requestApprovalWithTimeout(
        timeoutMs: Long,
        provider: () -> CapabilityApproval?
    ): ApprovalAttempt {
        if (timeoutMs <= 0L) return ApprovalAttempt(null, timedOut = true)
        if (!activeWorkers.tryAcquire()) return ApprovalAttempt(null, errorCode = "WORKER_CAPACITY_EXHAUSTED")
        val future = FutureTask<CapabilityApproval?> { provider() }
        val workerExited = CountDownLatch(1)
        val worker = Thread({
            try { future.run() } finally {
                activeWorkers.release()
                workerExited.countDown()
            }
        }, "faar-task-approval").apply { isDaemon = true }
        try {
            worker.start()
        } catch (_: Exception) {
            activeWorkers.release()
            return ApprovalAttempt(null, errorCode = "WORKER_START_FAILED")
        }
        return try {
            val approval = future.get(timeoutMs, TimeUnit.MILLISECONDS)
            awaitWorkerExit(workerExited)
            ApprovalAttempt(approval)
        } catch (_: TimeoutException) {
            future.cancel(true)
            ApprovalAttempt(null, timedOut = true)
        } catch (_: ExecutionException) {
            awaitWorkerExit(workerExited)
            ApprovalAttempt(null, errorCode = "APPROVAL_PROVIDER_FAILED")
        } catch (_: InterruptedException) {
            future.cancel(true)
            Thread.currentThread().interrupt()
            ApprovalAttempt(null, errorCode = "TASK_CANCELLED")
        }
    }
    private fun runStepWithTimeout(stepId: String, timeoutMs: Long, operation: () -> CapabilityTaskStepResult): CapabilityTaskStepResult {
        if (!activeWorkers.tryAcquire()) return CapabilityTaskStepResult(
            stepId, ExecutionStatus.FAILED, "The bounded task worker pool is full; no new operation was dispatched.", "WORKER_CAPACITY_EXHAUSTED"
        )
        val future = FutureTask<CapabilityTaskStepResult> { operation() }
        val workerExited = CountDownLatch(1)
        val worker = Thread({
            try { future.run() } finally {
                activeWorkers.release()
                workerExited.countDown()
            }
        }, "faar-task-step").apply { isDaemon = true }
        try {
            worker.start()
        } catch (_: Exception) {
            activeWorkers.release()
            return CapabilityTaskStepResult(stepId, ExecutionStatus.FAILED, "Unable to start a bounded task worker; no operation was dispatched.", "WORKER_START_FAILED")
        }
        return try {
            val result = future.get(timeoutMs, TimeUnit.MILLISECONDS)
            awaitWorkerExit(workerExited)
            result
        } catch (_: TimeoutException) {
            future.cancel(true)
            CapabilityTaskStepResult(
                stepId, ExecutionStatus.FAILED,
                "Step exceeded its ${timeoutMs}ms time limit. Its outcome is unknown; the operation may still be running. Do not retry until its state is reconciled.",
                "STEP_TIMEOUT",
                output = mapOf("outcome" to "unknown", "retrySafe" to "false"),
                outcomeUnknown = true
            )
        } catch (error: ExecutionException) {
            awaitWorkerExit(workerExited)
            CapabilityTaskStepResult(stepId, ExecutionStatus.FAILED, error.cause?.message ?: "Step execution failed.", "STEP_EXECUTION_EXCEPTION")
        } catch (_: InterruptedException) {
            future.cancel(true)
            Thread.currentThread().interrupt()
            CapabilityTaskStepResult(stepId, ExecutionStatus.NOT_STARTED, "Task worker was interrupted.", "TASK_CANCELLED")
        }
    }

    /**
     * FutureTask publishes completion before its worker wrapper releases the
     * semaphore permit. Wait for that wrapper only after normal completion so
     * the next phase of the same step cannot spuriously exhaust worker capacity.
     */
    private fun awaitWorkerExit(workerExited: CountDownLatch) {
        var interrupted = false
        while (true) {
            try {
                workerExited.await()
                break
            } catch (_: InterruptedException) {
                interrupted = true
            }
        }
        if (interrupted) Thread.currentThread().interrupt()
    }

    private fun safelyNotify(callback: (CapabilityTaskStepResult) -> Unit, result: CapabilityTaskStepResult) {
        try { callback(result) } catch (_: Exception) { }
    }
    internal fun snapshot(task: CapabilityTask): CapabilityTask = task.copy(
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
        if (task.steps.any { it.timeoutMs !in 1L..120_000L }) return "Every step timeout must be between 1 ms and 2 minutes."
        if (task.steps.any { it.id.isBlank() || it.id.length > 80 }) return "Every step needs a valid id."
        if (task.steps.map { it.id }.toSet().size != task.steps.size) return "Step ids must be unique."
        return null
    }

    private fun terminalStatus(results: List<CapabilityTaskStepResult>): CapabilityTaskStatus =
        if (results.any { it.status == ExecutionStatus.COMPLETED || it.status == ExecutionStatus.UNVERIFIED }) CapabilityTaskStatus.PARTIAL
        else CapabilityTaskStatus.FAILED

    companion object {
        // A permanently blocked adapter cannot create an unbounded number of worker threads.
        private val activeWorkers = Semaphore(2)
    }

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
