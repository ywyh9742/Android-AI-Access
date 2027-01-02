package dev.feiyu.faar

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CapabilityTaskEngineTest {
    private fun readCapability(id: String = "test.read") = AndroidCapability(
        id = id,
        title = "Test read",
        description = "Read-only test capability",
        category = CapabilityCategory.DEVICE_STATE,
        source = CapabilitySource.ANDROID_SENSOR_API,
        access = CapabilityAccess.READ,
        risk = RiskLevel.LOW,
        reversibility = Reversibility.REVERSIBLE,
        availability = CapabilityAvailability.AVAILABLE
    )

    private class Adapter(private val capability: AndroidCapability, private val delayMs: Long = 0L) : NativeCapabilityAdapter {
        var calls = 0
        override val info = CapabilityAdapterInfo("task.test.adapter.${capability.id}", "Task test adapter", "1")
        override fun discover() = listOf(capability)
        override fun inspect(capabilityId: String) = if (capabilityId == capability.id) capability else null
        override fun invoke(invocation: CapabilityInvocation): CapabilityInvocationResult {
            calls++
            if (delayMs > 0L) Thread.sleep(delayMs)
            return CapabilityInvocationResult(
                ExecutionStatus.COMPLETED, "dispatched",
                output = mapOf("value" to "ok"),
                evidence = listOf("test.adapter")
            )
        }
    }

    @Test
    fun runsStepsInOrderAndVerifiesRequestedPostconditions() {
        val adapter = Adapter(readCapability())
        val bus = NativeCapabilityBus().apply { registerAdapter(adapter) }
        val engine = CapabilityTaskEngine(bus)
        val task = CapabilityTask("ordered", listOf(
            CapabilityTaskStep("first", CapabilityInvocation("test.read", "read"), true),
            CapabilityTaskStep("second", CapabilityInvocation("test.read", "read"), true)
        ))

        val result = engine.execute(task, approvalProvider = { null }) { _, _ -> true }

        assertEquals(CapabilityTaskStatus.COMPLETED, result.status)
        assertEquals(2, result.completedSteps)
        assertEquals(2, adapter.calls)
        assertTrue(result.stepResults.all { it.verified == true })
        assertEquals("ok", result.stepResults.first().output["value"])
        assertEquals(listOf("test.adapter"), result.stepResults.first().evidence)
    }

    @Test
    fun stopsWhenOutcomeCannotBeVerified() {
        val adapter = Adapter(readCapability())
        val bus = NativeCapabilityBus().apply { registerAdapter(adapter) }
        val task = CapabilityTask("verify", listOf(
            CapabilityTaskStep("first", CapabilityInvocation("test.read", "read"), true),
            CapabilityTaskStep("second", CapabilityInvocation("test.read", "read"))
        ))

        val result = CapabilityTaskEngine(bus).execute(task, approvalProvider = { null }) { _, _ -> false }

        assertEquals(CapabilityTaskStatus.PARTIAL, result.status)
        assertEquals(1, result.stepResults.size)
        assertEquals(1, adapter.calls)
        assertEquals("OUTCOME_UNVERIFIED", result.stepResults.single().errorCode)
    }

    @Test
    fun cancellationPreventsAnyFurtherDispatch() {
        val adapter = Adapter(readCapability())
        val bus = NativeCapabilityBus().apply { registerAdapter(adapter) }
        val cancellation = CapabilityTaskCancellation().apply { cancel() }
        val task = CapabilityTask("cancel", listOf(
            CapabilityTaskStep("first", CapabilityInvocation("test.read", "read"))
        ))

        val result = CapabilityTaskEngine(bus).execute(task, cancellation, approvalProvider = { null })

        assertEquals(CapabilityTaskStatus.CANCELLED, result.status)
        assertEquals(0, adapter.calls)
    }

    @Test
    fun rejectsDuplicateStepIdsAndUnboundedPlans() {
        val adapter = Adapter(readCapability())
        val bus = NativeCapabilityBus().apply { registerAdapter(adapter) }
        val engine = CapabilityTaskEngine(bus, maxSteps = 2)
        val duplicate = CapabilityTask("bad", listOf(
            CapabilityTaskStep("same", CapabilityInvocation("test.read", "read")),
            CapabilityTaskStep("same", CapabilityInvocation("test.read", "read"))
        ))
        val tooMany = CapabilityTask("large", (1..3).map {
            CapabilityTaskStep("step-$it", CapabilityInvocation("test.read", "read"))
        })

        assertEquals(CapabilityTaskStatus.INVALID, engine.execute(duplicate, approvalProvider = { null }).status)
        assertEquals(CapabilityTaskStatus.INVALID, engine.execute(tooMany, approvalProvider = { null }).status)
        assertEquals(0, adapter.calls)
    }



    @Test
    fun timesOutAStepRecordsItAndDoesNotDispatchLaterSteps() {
        val adapter = Adapter(readCapability(), delayMs = 1_500L)
        val bus = NativeCapabilityBus().apply { registerAdapter(adapter) }
        val recorded = mutableListOf<CapabilityTaskStepResult>()
        val task = CapabilityTask("timeout", listOf(
            CapabilityTaskStep("slow", CapabilityInvocation("test.read", "read"), timeoutMs = 250L),
            CapabilityTaskStep("later", CapabilityInvocation("test.read", "read"), timeoutMs = 500L)
        ), timeoutMs = 1_000L)

        val result = CapabilityTaskEngine(bus).execute(
            task,
            approvalProvider = { null },
            onStepResult = { recorded += it }
        )

        assertEquals(CapabilityTaskStatus.TIMED_OUT, result.status)
        assertEquals(1, result.stepResults.size)
        assertEquals("slow", result.stepResults.single().stepId)
        assertEquals("STEP_TIMEOUT", result.stepResults.single().errorCode)
        assertTrue(result.stepResults.single().outcomeUnknown)
        assertEquals("unknown", result.stepResults.single().output["outcome"])
        assertEquals("false", result.stepResults.single().output["retrySafe"])
        assertEquals(1, adapter.calls)
        assertEquals(result.stepResults, recorded)
    }

    @Test
    fun approvalWaitIsBoundedByTheStepTimeout() {
        val capability = readCapability().copy(access = CapabilityAccess.CONTROL, risk = RiskLevel.HIGH)
        val adapter = Adapter(capability)
        val bus = NativeCapabilityBus().apply { registerAdapter(adapter) }
        val task = CapabilityTask("approval-timeout", listOf(
            CapabilityTaskStep("approval", CapabilityInvocation(capability.id, "control"), timeoutMs = 500L)
        ), timeoutMs = 1_000L)

        val result = CapabilityTaskEngine(bus).execute(
            task,
            approvalProvider = { invocation ->
                val deadline = System.nanoTime() + 2_000_000_000L
                while (System.nanoTime() < deadline) Thread.yield() // Deliberately ignores interruption to model a stuck UI/provider.
                bus.approve(invocation)
            }
        )

        assertEquals(CapabilityTaskStatus.TIMED_OUT, result.status)
        assertEquals("STEP_TIMEOUT", result.stepResults.single().errorCode)
        assertEquals(0, adapter.calls)
    }
    @Test
    fun rejectsStepTimeoutOutsideSafeBounds() {
        val adapter = Adapter(readCapability())
        val bus = NativeCapabilityBus().apply { registerAdapter(adapter) }
        val task = CapabilityTask("invalid-timeout", listOf(
            CapabilityTaskStep("step", CapabilityInvocation("test.read", "read"), timeoutMs = 0L)
        ))
        assertEquals(CapabilityTaskStatus.INVALID, CapabilityTaskEngine(bus).execute(task, approvalProvider = { null }).status)
        assertEquals(0, adapter.calls)
    }

    @Test
    fun batchStopsAfterAnUnknownSideEffectOutcome() {
        val slowCapability = readCapability("test.slow").copy(access = CapabilityAccess.CONTROL)
        // Leave enough headroom for the initial approval probe and approval receipt
        // before the deliberately slow side effect reaches its execution timeout.
        val slow = Adapter(slowCapability, delayMs = 5_000L)
        val fast = Adapter(readCapability("test.fast"))
        val bus = NativeCapabilityBus().apply { registerAdapter(slow); registerAdapter(fast) }
        val first = CapabilityTask("slow-task", listOf(
            CapabilityTaskStep("slow-step", CapabilityInvocation("test.slow", "tap"), timeoutMs = 2_000L)
        ), timeoutMs = 8_000L)
        val second = CapabilityTask("fast-task", listOf(
            CapabilityTaskStep("fast-step", CapabilityInvocation("test.fast", "read"), timeoutMs = 500L)
        ), timeoutMs = 1_000L)
        val recorded = mutableListOf<CapabilityTaskResult>()

        val results = CapabilityTaskEngine(bus).executeBatch(
            listOf(first, second),
            approvalProvider = { invocation -> bus.approve(invocation) },
            onTaskResult = { recorded += it }
        )

        assertEquals(CapabilityTaskStatus.TIMED_OUT, results[0].status)
        assertTrue(results[0].stepResults.single().outcomeUnknown)
        assertEquals(CapabilityTaskStatus.CANCELLED, results[1].status)
        assertEquals(0, fast.calls)
        assertEquals(results, recorded)
    }

    @Test(expected = IllegalArgumentException::class)
    fun batchRejectsDuplicateTaskIds() {
        val bus = NativeCapabilityBus()
        val task = CapabilityTask("same", listOf(
            CapabilityTaskStep("step", CapabilityInvocation("missing", "read"))
        ))
        CapabilityTaskEngine(bus).executeBatch(listOf(task, task), approvalProvider = { null })
    }
    @Test
    fun snapshotsMutableTaskPlanBeforeApprovalAndExecution() {
        val controlled = readCapability().copy(access = CapabilityAccess.CONTROL)
        val adapter = Adapter(controlled)
        val bus = NativeCapabilityBus().apply { registerAdapter(adapter) }
        val input = mutableMapOf("value" to "approved-value")
        val steps = mutableListOf(
            CapabilityTaskStep("step-1", CapabilityInvocation("test.read", "control", input = input))
        )
        val task = CapabilityTask("mutable", steps)
        val result = CapabilityTaskEngine(bus).execute(task, approvalProvider = { invocation ->
            input["value"] = "mutated-after-plan"
            steps.clear()
            bus.approve(invocation)
        })

        assertEquals(CapabilityTaskStatus.COMPLETED, result.status)
        assertEquals(1, result.totalSteps)
        assertEquals(1, result.completedSteps)
        assertEquals(1, adapter.calls)
    }

    @Test
    fun doesNotRetryAnOperationWhenApprovalIsMissing() {
        val controlled = readCapability().copy(access = CapabilityAccess.CONTROL)
        val adapter = Adapter(controlled)
        val bus = NativeCapabilityBus().apply { registerAdapter(adapter) }
        val task = CapabilityTask("approval", listOf(
            CapabilityTaskStep("tap", CapabilityInvocation("test.read", "tap"))
        ))

        val result = CapabilityTaskEngine(bus).execute(task, approvalProvider = { null })

        assertEquals(CapabilityTaskStatus.FAILED, result.status)
        assertEquals(0, adapter.calls)
        assertFalse(result.stepResults.single().status == ExecutionStatus.COMPLETED)
    }


    @Test
    fun adapterReportedUnknownOutcomeStopsTheEntireBatch() {
        val controlled = readCapability("test.gesture").copy(access = CapabilityAccess.CONTROL)
        val uncertainAdapter = object : NativeCapabilityAdapter {
            var calls = 0
            override val info = CapabilityAdapterInfo("task.test.uncertain", "Uncertain gesture adapter", "1")
            override fun discover() = listOf(controlled)
            override fun inspect(capabilityId: String) = if (capabilityId == controlled.id) controlled else null
            override fun invoke(invocation: CapabilityInvocation): CapabilityInvocationResult {
                calls++
                return CapabilityInvocationResult(
                    ExecutionStatus.TIMED_OUT,
                    "Gesture completion was not confirmed; device state must be reconciled.",
                    output = mapOf("outcome" to "unknown", "retrySafe" to "false"),
                    errorCode = "GESTURE_OUTCOME_UNKNOWN"
                )
            }
        }
        val laterAdapter = Adapter(readCapability("test.later"))
        val bus = NativeCapabilityBus().apply {
            registerAdapter(uncertainAdapter)
            registerAdapter(laterAdapter)
        }
        val uncertainTask = CapabilityTask("uncertain-task", listOf(
            CapabilityTaskStep("gesture", CapabilityInvocation(controlled.id, "tap"))
        ))
        val laterTask = CapabilityTask("later-task", listOf(
            CapabilityTaskStep("read", CapabilityInvocation("test.later", "read"))
        ))

        val results = CapabilityTaskEngine(bus).executeBatch(
            listOf(uncertainTask, laterTask),
            approvalProvider = { invocation -> bus.approve(invocation) }
        )

        assertEquals(CapabilityTaskStatus.TIMED_OUT, results[0].status)
        assertTrue(results[0].stepResults.single().outcomeUnknown)
        assertEquals("false", results[0].stepResults.single().output["retrySafe"])
        assertEquals(CapabilityTaskStatus.CANCELLED, results[1].status)
        assertEquals(1, uncertainAdapter.calls)
        assertEquals(0, laterAdapter.calls)
    }

    @Test
    fun approvalProviderFailureIsNotReportedAsUserDecline() {
        val controlled = readCapability().copy(access = CapabilityAccess.CONTROL, risk = RiskLevel.HIGH)
        val adapter = Adapter(controlled)
        val bus = NativeCapabilityBus().apply { registerAdapter(adapter) }
        val task = CapabilityTask("approval-provider-failure", listOf(
            CapabilityTaskStep("controlled", CapabilityInvocation(controlled.id, "control"))
        ))

        val result = CapabilityTaskEngine(bus).execute(
            task,
            approvalProvider = { throw IllegalStateException("adapter is busy") }
        )

        assertEquals(CapabilityTaskStatus.FAILED, result.status)
        assertEquals("APPROVAL_PROVIDER_FAILED", result.stepResults.single().errorCode)
        assertEquals(0, adapter.calls)
    }
}
