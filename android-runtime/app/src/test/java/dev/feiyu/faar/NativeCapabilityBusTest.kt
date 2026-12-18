package dev.feiyu.faar

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.concurrent.CountDownLatch
import java.util.concurrent.atomic.AtomicInteger

class NativeCapabilityBusTest {
    private fun controlCapability(id: String = "test.control") = AndroidCapability(
        id = id,
        title = "Test control",
        description = "Test capability",
        category = CapabilityCategory.ACCESSIBILITY,
        source = CapabilitySource.ANDROID_ACCESSIBILITY,
        access = CapabilityAccess.CONTROL,
        risk = RiskLevel.MODERATE,
        reversibility = Reversibility.UNKNOWN,
        availability = CapabilityAvailability.AVAILABLE
    )

    private class FakeAdapter(
        private val capability: AndroidCapability,
        trust: AdapterTrust = AdapterTrust.BUILT_IN,
        private val inspectTransform: (AndroidCapability) -> AndroidCapability = { it }
    ) : NativeCapabilityAdapter {
        var invokeCount = 0
        override val info = CapabilityAdapterInfo("test.adapter", "Test adapter", "1", trust)
        override fun discover() = listOf(capability)
        override fun inspect(capabilityId: String): AndroidCapability? =
            if (capabilityId == capability.id) inspectTransform(capability) else null
        override fun invoke(invocation: CapabilityInvocation): CapabilityInvocationResult {
            invokeCount++
            return CapabilityInvocationResult(ExecutionStatus.COMPLETED, "ok")
        }
    }

    @Test
    fun refusesThirdPartyAdaptersUntilIsolatedExecutionIsAvailable() {
        listOf(AdapterTrust.VERIFIED_PLUGIN, AdapterTrust.UNVERIFIED_PLUGIN).forEach { trust ->
            val bus = NativeCapabilityBus()
            val adapter = FakeAdapter(controlCapability(), trust = trust)
            var rejected = false
            try { bus.registerAdapter(adapter) } catch (_: IllegalArgumentException) { rejected = true }
            assertTrue("Expected $trust to be blocked", rejected)
            assertTrue(bus.snapshot().isEmpty())
            assertEquals(0L, bus.generation())
        }
    }

    @Test
    fun approvalIsBoundToExactInvocationAndConsumedOnce() {
        val adapter = FakeAdapter(controlCapability())
        val bus = NativeCapabilityBus().apply { registerAdapter(adapter) }
        val invocation = CapabilityInvocation("test.control", "tap", mapOf("x" to "10", "y" to "20"))
        val approval = bus.approve(invocation)

        val changed = invocation.copy(input = mapOf("x" to "11", "y" to "20"))
        assertEquals("APPROVAL_REQUIRED", bus.invoke(changed, approval).errorCode)
        assertEquals(0, adapter.invokeCount)

        assertEquals(ExecutionStatus.COMPLETED, bus.invoke(invocation, approval).status)
        assertEquals("APPROVAL_REQUIRED", bus.invoke(invocation, approval).errorCode)
        assertEquals(1, adapter.invokeCount)
    }

    @Test
    fun expiredApprovalCannotExecute() {
        var now = 1_000L
        val adapter = FakeAdapter(controlCapability())
        val bus = NativeCapabilityBus(clock = { now }, approvalTtlMs = 500L).apply {
            registerAdapter(adapter)
        }
        val invocation = CapabilityInvocation("test.control", "tap")
        val approval = bus.approve(invocation)

        now = 1_500L
        assertEquals("APPROVAL_REQUIRED", bus.invoke(invocation, approval).errorCode)
        assertEquals(0, adapter.invokeCount)
    }

    @Test
    fun failedRegistrationDoesNotLeavePartialState() {
        val capability = controlCapability()
        val faulty = FakeAdapter(capability) {
            it.copy(id = "different.id")
        }
        val bus = NativeCapabilityBus()

        var rejected = false
        try {
            bus.registerAdapter(faulty)
        } catch (_: IllegalArgumentException) {
            rejected = true
        }

        assertTrue(rejected)
        assertTrue(bus.snapshot().isEmpty())
        assertEquals(0L, bus.generation())

        val valid = FakeAdapter(capability)
        bus.registerAdapter(valid)
        assertEquals(1, bus.snapshot().size)
    }

    @Test
    fun permissionRevocationBlocksPreviouslyApprovedInvocation() {
        var permissionState = PermissionState.GRANTED
        val requirement = PermissionRequirement(
            permissionId = "test.permission",
            userFacingName = "Test permission",
            explanation = "Needed for test",
            state = PermissionState.GRANTED
        )
        val capability = controlCapability().copy(permissionRequirements = listOf(requirement))
        val adapter = FakeAdapter(capability) {
            it.copy(permissionRequirements = listOf(requirement.copy(state = permissionState)))
        }
        val bus = NativeCapabilityBus().apply { registerAdapter(adapter) }
        val invocation = CapabilityInvocation("test.control", "tap")
        val approval = bus.approve(invocation)

        permissionState = PermissionState.NOT_GRANTED
        val result = bus.invoke(invocation, approval)

        assertEquals("PERMISSION_REQUIRED", result.errorCode)
        assertEquals(0, adapter.invokeCount)
    }

    @Test
    fun externalDataEgressRequiresExactApprovalEvenForReadCapability() {
        val readCapability = controlCapability().copy(
            access = CapabilityAccess.READ,
            risk = RiskLevel.LOW
        )
        val adapter = FakeAdapter(readCapability)
        val bus = NativeCapabilityBus().apply { registerAdapter(adapter) }
        val invocation = CapabilityInvocation(
            capabilityId = "test.control",
            operation = "export_snapshot",
            dataEgress = listOf(DataEgress("https://example.invalid", listOf("device_state")))
        )

        assertEquals("APPROVAL_REQUIRED", bus.invoke(invocation).errorCode)
        val approval = bus.approve(invocation)
        assertEquals(ExecutionStatus.COMPLETED, bus.invoke(invocation, approval).status)
        assertEquals(1, adapter.invokeCount)
    }

    @Test
    fun liveCapabilityIdentityMismatchBlocksExecution() {
        var mismatch = false
        val capability = controlCapability()
        val adapter = FakeAdapter(capability) {
            if (mismatch) it.copy(id = "different.capability") else it
        }
        val bus = NativeCapabilityBus().apply { registerAdapter(adapter) }
        mismatch = true

        val result = bus.invoke(CapabilityInvocation("test.control", "tap"))

        assertEquals("CAPABILITY_IDENTITY_MISMATCH", result.errorCode)
        assertEquals(0, adapter.invokeCount)
    }

    @Test
    fun inspectionExceptionIsReturnedInsteadOfEscapingCaller() {
        var shouldThrow = false
        val capability = controlCapability("test.throwing.capability")
        val adapter = object : NativeCapabilityAdapter {
            override val info = CapabilityAdapterInfo("test.throwing", "Throwing adapter", "1")
            override fun discover() = listOf(capability)
            override fun inspect(capabilityId: String): AndroidCapability? {
                if (shouldThrow) throw IllegalStateException("inspection exploded")
                return if (capabilityId == capability.id) capability else null
            }
            override fun invoke(invocation: CapabilityInvocation) =
                CapabilityInvocationResult(ExecutionStatus.COMPLETED, "unexpected")
        }
        val bus = NativeCapabilityBus()
        bus.registerAdapter(adapter)
        shouldThrow = true

        val result = bus.invoke(CapabilityInvocation("test.throwing.capability", "read"))

        assertEquals("CAPABILITY_INSPECTION_FAILED", result.errorCode)
    }

    @Test
    fun invocationsForOneAdapterAreSerialized() {
        val active = AtomicInteger(0)
        val maximumActive = AtomicInteger(0)
        val capability = controlCapability().copy(
            access = CapabilityAccess.READ,
            risk = RiskLevel.LOW
        )
        val adapter = object : NativeCapabilityAdapter {
            override val info = CapabilityAdapterInfo("test.serial", "Serial adapter", "1")
            override fun discover() = listOf(capability)
            override fun inspect(capabilityId: String) =
                if (capabilityId == capability.id) capability else null
            override fun invoke(invocation: CapabilityInvocation): CapabilityInvocationResult {
                val now = active.incrementAndGet()
                maximumActive.updateAndGet { previous -> maxOf(previous, now) }
                try {
                    Thread.sleep(60)
                } finally {
                    active.decrementAndGet()
                }
                return CapabilityInvocationResult(ExecutionStatus.COMPLETED, "ok")
            }
        }
        val bus = NativeCapabilityBus().apply { registerAdapter(adapter) }
        val start = CountDownLatch(1)
        val first = Thread {
            start.await()
            bus.invoke(CapabilityInvocation(capability.id, "snapshot"))
        }
        val second = Thread {
            start.await()
            bus.invoke(CapabilityInvocation(capability.id, "snapshot"))
        }

        first.start()
        second.start()
        start.countDown()
        first.join(2_000)
        second.join(2_000)

        assertFalse(first.isAlive)
        assertFalse(second.isAlive)
        assertEquals(1, maximumActive.get())
    }

    @Test
    fun failedRefreshPreservesLastGoodSnapshotAndGeneration() {
        val capability = controlCapability()
        val adapter = object : NativeCapabilityAdapter {
            override val info = CapabilityAdapterInfo("test.atomic.refresh", "Atomic refresh", "1")
            @Volatile var fail = false
            override fun discover(): List<AndroidCapability> {
                if (fail) throw IllegalStateException("temporary adapter failure")
                return listOf(capability)
            }
            override fun inspect(capabilityId: String) = if (capabilityId == capability.id) capability else null
            override fun invoke(invocation: CapabilityInvocation) =
                CapabilityInvocationResult(ExecutionStatus.COMPLETED, "ok")
        }
        val bus = NativeCapabilityBus().apply { registerAdapter(adapter) }
        val before = bus.snapshot()
        val generation = bus.generation()
        adapter.fail = true

        var failed = false
        try { bus.refresh() } catch (_: IllegalStateException) { failed = true }

        assertTrue(failed)
        assertEquals(before, bus.snapshot())
        assertEquals(generation, bus.generation())
    }

    @Test
    fun refreshInvalidatesPreviouslyIssuedApproval() {
        val adapter = FakeAdapter(controlCapability())
        val bus = NativeCapabilityBus().apply { registerAdapter(adapter) }
        val invocation = CapabilityInvocation("test.control", "tap")
        val approval = bus.approve(invocation)
        bus.refresh()

        assertEquals("APPROVAL_REQUIRED", bus.invoke(invocation, approval).errorCode)
        assertEquals(0, adapter.invokeCount)
    }

    @Test
    fun slowRefreshDoesNotHoldTheGlobalRegistryLock() {
        val entered = CountDownLatch(1)
        val release = CountDownLatch(1)
        val capability = controlCapability().copy(access = CapabilityAccess.READ, risk = RiskLevel.LOW)
        val adapter = object : NativeCapabilityAdapter {
            override val info = CapabilityAdapterInfo("test.slow.refresh", "Slow refresh adapter", "1")
            @Volatile var shouldBlock = false
            override fun discover() = listOf(capability)
            override fun inspect(capabilityId: String): AndroidCapability? {
                if (shouldBlock) {
                    entered.countDown()
                    check(release.await(2, java.util.concurrent.TimeUnit.SECONDS))
                }
                return if (capabilityId == capability.id) capability else null
            }
            override fun invoke(invocation: CapabilityInvocation) =
                CapabilityInvocationResult(ExecutionStatus.COMPLETED, "ok")
        }
        val bus = NativeCapabilityBus().apply { registerAdapter(adapter) }
        adapter.shouldBlock = true
        val refresh = Thread { bus.refresh() }
        refresh.start()
        assertTrue("refresh did not reach the slow adapter", entered.await(1, java.util.concurrent.TimeUnit.SECONDS))

        val snapshotDone = CountDownLatch(1)
        val snapshotThread = Thread {
            assertEquals(1, bus.snapshot().size)
            snapshotDone.countDown()
        }
        snapshotThread.start()
        val snapshotWasAvailable = snapshotDone.await(250, java.util.concurrent.TimeUnit.MILLISECONDS)
        release.countDown()
        refresh.join(2_000)
        snapshotThread.join(2_000)

        assertTrue("snapshot must remain available while refresh performs slow platform work", snapshotWasAvailable)
        assertFalse(refresh.isAlive)
    }

    @Test
    fun registryDefensivelyCopiesNestedPermissionLists() {
        val requirements = mutableListOf(
            PermissionRequirement(
                permissionId = "test.permission",
                userFacingName = "Test permission",
                explanation = "Needed for test",
                state = PermissionState.GRANTED
            )
        )
        val capability = controlCapability().copy(permissionRequirements = requirements)
        val registry = CapabilityRegistry()
        registry.register(capability)

        requirements.clear()
        val stored = registry.get("test.control")
        assertNotNull(stored)
        assertEquals(1, stored!!.permissionRequirements.size)
        assertFalse(registry.snapshot().capabilities.isEmpty())
    }


    @Test
    fun invocationReturnsBoundedBusyResultInsteadOfWaitingIndefinitely() {
        val entered = CountDownLatch(1)
        val release = CountDownLatch(1)
        val capability = controlCapability().copy(access = CapabilityAccess.READ, risk = RiskLevel.LOW)
        val adapter = object : NativeCapabilityAdapter {
            override val info = CapabilityAdapterInfo("test.busy", "Busy adapter", "1")
            override fun discover() = listOf(capability)
            override fun inspect(capabilityId: String) = if (capabilityId == capability.id) capability else null
            override fun invoke(invocation: CapabilityInvocation): CapabilityInvocationResult {
                entered.countDown()
                release.await(5, java.util.concurrent.TimeUnit.SECONDS)
                return CapabilityInvocationResult(ExecutionStatus.COMPLETED, "released")
            }
        }
        val bus = NativeCapabilityBus().apply { registerAdapter(adapter) }
        val first = Thread { bus.invoke(CapabilityInvocation(capability.id, "read")) }
        first.start()
        assertTrue("first invocation did not acquire adapter", entered.await(1, java.util.concurrent.TimeUnit.SECONDS))

        val startedAt = System.nanoTime()
        val second = bus.invoke(CapabilityInvocation(capability.id, "read"))
        val elapsedMs = java.util.concurrent.TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startedAt)
        assertEquals("ADAPTER_BUSY", second.errorCode)
        assertTrue("busy wait should remain bounded", elapsedMs < 4_000L)

        release.countDown()
        first.join(2_000)
        assertFalse(first.isAlive)
    }
}
