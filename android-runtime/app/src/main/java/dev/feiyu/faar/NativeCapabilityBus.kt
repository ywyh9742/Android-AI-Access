package dev.feiyu.faar

import java.security.MessageDigest
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.locks.ReentrantReadWriteLock
import kotlin.concurrent.read
import kotlin.concurrent.write

/**
 * A single runtime boundary for Android framework, system-service, accessibility,
 * optional privileged, vendor and third-party capability adapters.
 *
 * Adapters own platform-specific APIs. Callers only see typed capability
 * descriptors and invocations; no adapter is allowed to silently elevate access.
 */
data class CapabilityAdapterInfo(
    val id: String,
    val name: String,
    val version: String,
    val trust: AdapterTrust = AdapterTrust.BUILT_IN
)

enum class AdapterTrust { BUILT_IN, VERIFIED_PLUGIN, UNVERIFIED_PLUGIN }

data class CapabilityInvocation(
    val capabilityId: String,
    val operation: String,
    val input: Map<String, String> = emptyMap(),
    val target: String? = null,
    val dataEgress: List<DataEgress> = emptyList()
)

data class CapabilityInvocationResult(
    val status: ExecutionStatus,
    val summary: String,
    val output: Map<String, String> = emptyMap(),
    val evidence: List<String> = emptyList(),
    val errorCode: String? = null
)

data class CapabilityRuntimeState(
    val capability: AndroidCapability,
    val adapter: CapabilityAdapterInfo,
    val checkedAtEpochMs: Long
)

/**
 * Implementations wrap one or more native Android APIs. discover() must be
 * cheap and side-effect free. inspect() must re-check live availability and
 * permission/session state immediately before dispatch.
 */
interface NativeCapabilityAdapter {
    val info: CapabilityAdapterInfo
    fun discover(): List<AndroidCapability>
    fun inspect(capabilityId: String): AndroidCapability?
    fun invoke(
        invocation: CapabilityInvocation,
        approval: CapabilityApproval? = null
    ): CapabilityInvocationResult = lock.read {
        val owner = owners[invocation.capabilityId]
            ?: return@read CapabilityInvocationResult(
                ExecutionStatus.FAILED, "Capability is not registered.", errorCode = "CAPABILITY_NOT_FOUND"
            )
        val adapter = adapters[owner]
            ?: return@read CapabilityInvocationResult(
                ExecutionStatus.FAILED, "Capability adapter is unavailable.", errorCode = "ADAPTER_NOT_FOUND"
            )
        val live = adapter.inspect(invocation.capabilityId)
            ?: return@read CapabilityInvocationResult(
                ExecutionStatus.FAILED, "Adapter no longer exposes this capability.", errorCode = "CAPABILITY_GONE"
            )

        val validationError = validationError(live, invocation)
        if (validationError != null) {
            return@read CapabilityInvocationResult(
                ExecutionStatus.NOT_STARTED, validationError.second, errorCode = validationError.first
            )
        }

        if (requiresApproval(live, invocation)) {
            if (approval == null ||
                approval.generation != generation ||
                approval.fingerprint != fingerprint(invocation, generation) ||
                !approval.consume()
            ) {
                return@read CapabilityInvocationResult(
                    ExecutionStatus.NOT_STARTED,
                    "This exact operation requires a fresh user approval.",
                    errorCode = "APPROVAL_REQUIRED"
                )
            }
        }

        try {
            adapter.invoke(invocation)
        } catch (error: SecurityException) {
            CapabilityInvocationResult(
                ExecutionStatus.FAILED,
                "Android denied the operation: ${error.message ?: "permission or policy restriction"}.",
                errorCode = "PLATFORM_SECURITY_EXCEPTION"
            )
        } catch (error: IllegalArgumentException) {
            CapabilityInvocationResult(
                ExecutionStatus.FAILED,
                error.message ?: "Invalid capability invocation.",
                errorCode = "INVALID_INVOCATION"
            )
        } catch (error: Exception) {
            CapabilityInvocationResult(
                ExecutionStatus.FAILED,
                error.message ?: "Adapter execution failed.",
                errorCode = "ADAPTER_FAILURE"
            )
        }
    }

    private fun validateInvocation(
        capability: AndroidCapability,
        invocation: CapabilityInvocation
    ) {
        require(validationError(capability, invocation) == null) {
            validationError(capability, invocation)?.second ?: "Invalid invocation"
        }
    }

    private fun validationError(
        capability: AndroidCapability,
        invocation: CapabilityInvocation
    ): Pair<String, String>? {
        if (capability.availability != CapabilityAvailability.AVAILABLE) {
            return "CAPABILITY_UNAVAILABLE" to (
                capability.availabilityReason ?: "Capability is ${capability.availability.name}."
            )
        }
        if (invocation.operation.isBlank()) {
            return "EMPTY_OPERATION" to "Operation must not be blank."
        }
        if (capability.permissionRequirements.any { !it.granted }) {
            return "PERMISSION_REQUIRED" to "One or more required permissions are not granted."
        }
        return null
    }

    private fun requiresApproval(
        capability: AndroidCapability,
        invocation: CapabilityInvocation
    ): Boolean =
        capability.access != CapabilityAccess.READ ||
            capability.risk >= RiskLevel.HIGH ||
            invocation.dataEgress.isNotEmpty()

    private fun fingerprint(invocation: CapabilityInvocation, generation: Long): String {
        val canonical = buildString {
            append(generation).append('|')
            append(invocation.capabilityId).append('|')
            append(invocation.operation).append('|')
            append(invocation.target.orEmpty()).append('|')
            invocation.input.toSortedMap().forEach { (key, value) ->
                append(key).append('=').append(value).append('|')
            }
            invocation.dataEgress.forEach { egress ->
                append(egress.destination).append(':')
                append(egress.dataCategories.sorted().joinToString(","))
                append(':').append(egress.isExternal).append('|')
            }
        }
        return MessageDigest.getInstance("SHA-256")
            .digest(canonical.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
    }
}
