package dev.feiyu.faar

import java.util.concurrent.Semaphore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CapabilityPlanEngineTest {
    private class Adapter(
        private val capabilities: List<AndroidCapability>,
        private val failCapability: String? = null,
        private val delayCapability: String? = null,
        private val delayMs: Long = 0L
    ) : NativeCapabilityAdapter {
        val calls = mutableListOf<String>()
        override val info = CapabilityAdapterInfo("plan.test.adapter", "Plan test adapter", "1")
        override fun discover() = capabilities
        override fun inspect(capabilityId: String) = capabilities.firstOrNull { it.id == capabilityId }
        override fun invoke(invocation: CapabilityInvocation): CapabilityInvocationResult {
            calls += invocation.capabilityId
            if (invocation.capabilityId == delayCapability && delayMs > 0L) Thread.sleep(delayMs)
            return if (invocation.capabilityId == failCapability) {
                CapabilityInvocationResult(ExecutionStatus.FAILED, "simulated failure", errorCode = "TEST_FAILURE")
            } else {
                CapabilityInvocationResult(ExecutionStatus.COMPLETED, "done")
            }
        }
    }

    private fun capability(id: String) = AndroidCapability(
        id = id, title = id, description = "test", category = CapabilityCategory.DEVICE_STATE,
        source = CapabilitySource.ANDROID_SENSOR_API, access = CapabilityAccess.READ,
        risk = RiskLevel.LOW, reversibility = Reversibility.REVERSIBLE,
        availability = CapabilityAvailability.AVAILABLE
    )

    private fun task(id: String, capabilityId: String) = CapabilityTask(
        id, listOf(CapabilityTaskStep("step-$id", CapabilityInvocation(capabilityId, "read")))
    )

    @Test
    fun independentBranchesContinueWhenAnotherBranchFails() {
        val adapter = Adapter(listOf(capability("a"), capability("b"), capability("c")), failCapability = "a")
        val bus = NativeCapabilityBus().apply { registerAdapter(adapter) }
        val engine = CapabilityPlanEngine(CapabilityTaskEngine(bus, workerSlots = Semaphore(2)))
        val plan = CapabilityPlan("branches", listOf(
            CapabilityPlanNode(task("root-a", "a")),
            CapabilityPlanNode(task("root-b", "b")),
            CapabilityPlanNode(task("child-a", "c"), setOf("root-a"))
        ))

        val result = engine.execute(plan, approvalProvider = { null })

        assertEquals("Unexpected plan result: status=${result.status}, taskIds=${result.taskResults.map { it.taskId }}, taskStatuses=${result.taskResults.map { it.status }}, blocked=${result.blockedTaskReasons}, calls=${adapter.calls}", CapabilityPlanStatus.PARTIAL, result.status)
        assertEquals(setOf("root-a", "root-b"), result.taskResults.map { it.taskId }.toSet())
        assertTrue(result.blockedTaskReasons.containsKey("child-a"))
        assertEquals(listOf("a", "b"), adapter.calls)
    }

    @Test
    fun dependenciesRunOnlyAfterPrerequisiteCompletes() {
        val adapter = Adapter(listOf(capability("a"), capability("b")))
        val engine = CapabilityPlanEngine(CapabilityTaskEngine(
            NativeCapabilityBus().apply { registerAdapter(adapter) }
        ))
        val result = engine.execute(CapabilityPlan("chain", listOf(
            CapabilityPlanNode(task("first", "a")),
            CapabilityPlanNode(task("second", "b"), setOf("first"))
        )), approvalProvider = { null })

        assertEquals(CapabilityPlanStatus.COMPLETED, result.status)
        assertEquals(listOf("a", "b"), adapter.calls)
        assertEquals(2, result.taskResults.size)
    }

    @Test
    fun unknownSideEffectOutcomeStopsUnrelatedPlanBranches() {
        val slowCapability = capability("slow").copy(access = CapabilityAccess.CONTROL)
        val adapter = Adapter(
            listOf(slowCapability, capability("fast"), capability("dependent")),
            delayCapability = "slow",
            delayMs = 2_000L
        )
        val bus = NativeCapabilityBus().apply { registerAdapter(adapter) }
        val engine = CapabilityPlanEngine(CapabilityTaskEngine(bus))
        val plan = CapabilityPlan("unknown-outcome", listOf(
            CapabilityPlanNode(CapabilityTask(
                "slow-task",
                listOf(CapabilityTaskStep("slow-step", CapabilityInvocation("slow", "tap"), timeoutMs = 1_000L)),
                timeoutMs = 2_000L
            )),
            CapabilityPlanNode(task("fast-task", "fast")),
            CapabilityPlanNode(task("dependent-task", "dependent"), setOf("fast-task"))
        ))

        val result = engine.execute(plan, approvalProvider = { bus.approve(it) })

        assertEquals(CapabilityPlanStatus.FAILED, result.status)
        assertTrue(result.taskResults.first { it.taskId == "slow-task" }.stepResults.single().outcomeUnknown)
        assertEquals(listOf("slow"), adapter.calls)
        assertTrue(result.blockedTaskReasons.containsKey("dependent-task"))
    }

    @Test
    fun rejectsCyclesBeforeDispatch() {
        val adapter = Adapter(listOf(capability("a"), capability("b")))
        val engine = CapabilityPlanEngine(CapabilityTaskEngine(
            NativeCapabilityBus().apply { registerAdapter(adapter) }
        ))
        val result = engine.execute(CapabilityPlan("cycle", listOf(
            CapabilityPlanNode(task("first", "a"), setOf("second")),
            CapabilityPlanNode(task("second", "b"), setOf("first"))
        )), approvalProvider = { null })

        assertEquals(CapabilityPlanStatus.INVALID, result.status)
        assertTrue(adapter.calls.isEmpty())
    }

    @Test
    fun rejectsUnknownDependenciesBeforeDispatch() {
        val adapter = Adapter(listOf(capability("a")))
        val engine = CapabilityPlanEngine(CapabilityTaskEngine(
            NativeCapabilityBus().apply { registerAdapter(adapter) }
        ))
        val result = engine.execute(CapabilityPlan("missing", listOf(
            CapabilityPlanNode(task("first", "a"), setOf("unknown"))
        )), approvalProvider = { null })

        assertEquals(CapabilityPlanStatus.INVALID, result.status)
        assertTrue(adapter.calls.isEmpty())
    }

    @Test
    fun rejectsInvalidLaterTaskBeforeAnyEarlierTaskCanDispatch() {
        val adapter = Adapter(listOf(capability("a"), capability("b")))
        val engine = CapabilityPlanEngine(CapabilityTaskEngine(
            NativeCapabilityBus().apply { registerAdapter(adapter) }
        ))
        val invalid = task("second", "b").copy(timeoutMs = 0L)
        val result = engine.execute(CapabilityPlan("preflight", listOf(
            CapabilityPlanNode(task("first", "a")),
            CapabilityPlanNode(invalid, setOf("first"))
        )), approvalProvider = { null })

        assertEquals(CapabilityPlanStatus.INVALID, result.status)
        assertTrue(adapter.calls.isEmpty())
    }
}
