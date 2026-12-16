package dev.feiyu.faar

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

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
        private val inspectTransform: (AndroidCapability) -> AndroidCapability = { it }
    ) : NativeCapabilityAdapter {
        var invokeCount = 0
        override val info = CapabilityAdapterInfo("test.adapter", "Test adapter", "1")
        override fun discover() = listOf(capability)
        override fun inspect(capabilityId: String): AndroidCapability? =
            if (capabilityId == capability.id) inspectTransform(capability) else null
        override fun invoke(invocation: CapabilityInvocation): CapabilityInvocationResult {
            invokeCount++
            return CapabilityInvocationResult(ExecutionStatus.COMPLETED, "ok")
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
        val adapter = object : NativeCapabilityAdapter {
            override val info = CapabilityAdapterInfo("test.throwing", "Throwing adapter", "1")
            override fun discover() = listOf(controlCapability("test.throwing.capability"))
            override fun inspect(capabilityId: String): AndroidCapability? =
                throw IllegalStateException("inspection exploded")
            override fun invoke(invocation: CapabilityInvocation) =
                CapabilityInvocationResult(ExecutionStatus.COMPLETED, "unexpected")
        }
        val bus = NativeCapabilityBus()
        // Register with a healthy adapter, then exercise a live inspection failure.
        val healthy = FakeAdapter(controlCapability("test.throwing.capability"))
        bus.registerAdapter(healthy)
        bus.unregisterAdapter("test.adapter")
        bus.registerAdapter(adapter)

        val result = bus.invoke(CapabilityInvocation("test.throwing.capability", "read"))

        assertEquals("CAPABILITY_INSPECTION_FAILED", result.errorCode)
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
}
