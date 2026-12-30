package dev.feiyu.faar

import java.security.MessageDigest
import java.util.Collections
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.locks.ReentrantLock
import java.util.concurrent.locks.ReentrantReadWriteLock
import kotlin.concurrent.read
import kotlin.concurrent.write
import kotlin.concurrent.withLock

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
 * One adapter may publish many related capabilities. discover() must be cheap
 * and side-effect free. inspect() re-checks live permission/session state.
 */
interface NativeCapabilityAdapter {
    val info: CapabilityAdapterInfo
    fun discover(): List<AndroidCapability>
    fun inspect(capabilityId: String): AndroidCapability?
    fun invoke(invocation: CapabilityInvocation): CapabilityInvocationResult
}

/** A receipt is bound to one exact invocation and can be consumed only once. */
class CapabilityApproval internal constructor(
    internal val fingerprint: String,
    internal val generation: Long,
    internal val expiresAtEpochMs: Long
) {
    private val consumed = AtomicBoolean(false)
    internal fun consume(): Boolean = consumed.compareAndSet(false, true)
}

/**
 * Shared capability runtime. It deliberately contains no one-off file/share/
 * notification implementations: grouped adapters provide those behind this
 * stable contract and can be added without changing the core.
 */
class NativeCapabilityBus(
    private val clock: () -> Long = { System.nanoTime() / 1_000_000L },
    private val wallClock: () -> Long = { System.currentTimeMillis() },
    private val approvalTtlMs: Long = 60_000L
) {
    init {
        require(approvalTtlMs in 1L..300_000L) {
            "Approval lifetime must be between 1 ms and 5 minutes."
        }
    }
    private val lock = ReentrantReadWriteLock()
    // Serializes registry mutations without holding the registry lock while
    // adapters call Android framework services.
    private val mutationLock = ReentrantLock()
    private val adapters = LinkedHashMap<String, NativeCapabilityAdapter>()
    private val executionLocks = LinkedHashMap<String, ReentrantLock>()
    private val owners = LinkedHashMap<String, String>()
    private val states = LinkedHashMap<String, CapabilityRuntimeState>()
    private var generation: Long = 0

    fun registerAdapter(adapter: NativeCapabilityAdapter) = mutationLock.withLock {
        require(adapter.info.trust == AdapterTrust.BUILT_IN) {
            "Third-party adapters are disabled until FAAR provides an isolated execution boundary."
        }
        require(adapter.info.id.isNotBlank()) { "Adapter id must not be blank" }
        lock.read {
            require(!adapters.containsKey(adapter.info.id)) {
                "Adapter already registered: ${adapter.info.id}"
            }
        }

        // Platform discovery and inspection happen outside the global registry lock.
        val discovered = adapter.discover()
        val ids = discovered.map { it.id }
        require(ids.none { it.isBlank() }) { "Capability id must not be blank" }
        require(ids.size == ids.toSet().size) {
            "Adapter ${adapter.info.id} returned duplicate capability ids"
        }
        val inspected = discovered.map { capability ->
            val live = adapter.inspect(capability.id) ?: capability.copy(
                availability = CapabilityAvailability.UNAVAILABLE,
                availabilityReason = "Adapter did not return live capability state."
            )
            require(live.id == capability.id) { "Adapter returned mismatched capability identity." }
            live
        }

        lock.write {
            require(!adapters.containsKey(adapter.info.id)) {
                "Adapter already registered: ${adapter.info.id}"
            }
            val conflicts = ids.filter { owners.containsKey(it) }
            require(conflicts.isEmpty()) {
                "Capabilities already owned by another adapter: ${conflicts.joinToString()}"
            }
            adapters[adapter.info.id] = adapter
            executionLocks[adapter.info.id] = ReentrantLock()
            inspected.forEach { live ->
                owners[live.id] = adapter.info.id
                states[live.id] = CapabilityRuntimeState(live, adapter.info, wallClock())
            }
            generation++
        }
    }

    fun unregisterAdapter(adapterId: String): Boolean = mutationLock.withLock {
        val executionLock = lock.read { executionLocks[adapterId] } ?: return@withLock false
        // Wait for an in-flight operation to finish, but never wait while holding
        // the registry lock. New invocations will fail their membership re-check.
        val acquired = try { executionLock.tryLock(2, TimeUnit.SECONDS) }
            catch (_: InterruptedException) {
                Thread.currentThread().interrupt()
                return@withLock false
            }
        if (!acquired) return@withLock false
        try {
            lock.write {
                if (adapters.remove(adapterId) == null) return@write false
                executionLocks.remove(adapterId)
                val removed = owners.filterValues { it == adapterId }.keys.toList()
                removed.forEach {
                    owners.remove(it)
                    states.remove(it)
                }
                generation++
                true
            }
        } finally {
            executionLock.unlock()
        }
    }

    /** Re-discover all adapters atomically without holding the registry lock during platform calls. */
    fun refresh(): List<CapabilityRuntimeState> {
        return mutationLock.withLock {
        val registrations = lock.read {
            adapters.toSortedMap().map { (id, adapter) ->
                Triple(id, adapter, executionLocks[id]
                    ?: throw IllegalStateException("Missing execution lock for adapter: $id"))
            }
        }

        // Keep each adapter's inspect/invoke calls serialized while building the next snapshot.
        fun <T> withAdapterLocks(index: Int, action: () -> T): T {
            if (index >= registrations.size) return action()
            val adapterLock = registrations[index].third
            val acquired = try { adapterLock.tryLock(2, TimeUnit.SECONDS) }
                catch (_: InterruptedException) {
                    Thread.currentThread().interrupt()
                    throw IllegalStateException("Capability refresh was interrupted; previous snapshot retained.")
                }
            check(acquired) {
                "Adapter ${registrations[index].first} is still executing; previous capability snapshot retained."
            }
            return try {
                withAdapterLocks(index + 1, action)
            } finally {
                adapterLock.unlock()
            }
        }

        withAdapterLocks(0) {
            val nextOwners = LinkedHashMap<String, String>()
            val nextStates = LinkedHashMap<String, CapabilityRuntimeState>()
            registrations.forEach { (adapterId, adapter, _) ->
                adapter.discover().forEach { capability ->
                    require(capability.id.isNotBlank()) { "Capability id must not be blank" }
                    require(!nextOwners.containsKey(capability.id)) {
                        "Duplicate capability id discovered: ${capability.id}"
                    }
                    val live = adapter.inspect(capability.id) ?: capability.copy(
                        availability = CapabilityAvailability.UNAVAILABLE,
                        availabilityReason = "Adapter no longer exposes this capability."
                    )
                    require(live.id == capability.id) { "Adapter returned mismatched capability identity." }
                    nextOwners[capability.id] = adapterId
                    nextStates[capability.id] = CapabilityRuntimeState(live, adapter.info, wallClock())
                }
            }
            lock.write {
                // All registry mutations are serialized by mutationLock, so this
                // complete candidate can be published as one generation.
                owners.clear()
                owners.putAll(nextOwners)
                states.clear()
                states.putAll(nextStates)
                generation++
                immutableStates(states.values)
            }
        }
        }
    }

    fun snapshot(): List<CapabilityRuntimeState> = lock.read {
        immutableStates(states.values)
    }

    fun generation(): Long = lock.read { generation }

    /**
     * Call only after the host UI has displayed the exact invocation and the
     * user has explicitly confirmed it.
     */
    fun approve(invocation: CapabilityInvocation): CapabilityApproval {
        val safeInvocation = immutableInvocation(invocation)
        val registration = lock.read {
            val owner = owners[safeInvocation.capabilityId]
                ?: throw IllegalArgumentException("Unknown capability: ${safeInvocation.capabilityId}")
            val adapter = adapters[owner]
                ?: throw IllegalStateException("Capability adapter is unavailable: $owner")
            val executionLock = executionLocks[owner]
                ?: throw IllegalStateException("Capability execution lock is unavailable: $owner")
            Triple(adapter, executionLock, generation)
        }
        val acquired = try { registration.second.tryLock(2, TimeUnit.SECONDS) }
            catch (_: InterruptedException) {
                Thread.currentThread().interrupt()
                throw IllegalStateException("Capability approval was interrupted while waiting for the adapter.")
            }
        check(acquired) { "Capability adapter is busy; approval was not started." }
        return try {
            val stillCurrent = lock.read {
                generation == registration.third &&
                    owners[safeInvocation.capabilityId] == registration.first.info.id &&
                    adapters[registration.first.info.id] === registration.first
            }
            check(stillCurrent) { "Capability registry changed; refresh and request approval again." }
            val live = registration.first.inspect(safeInvocation.capabilityId)
                ?: throw IllegalStateException("Adapter no longer exposes this capability.")
            require(live.id == safeInvocation.capabilityId) {
                "Adapter returned mismatched capability identity."
            }
            val error = validationError(live, safeInvocation)
            require(error == null) { error?.second ?: "Invalid invocation" }
            val currentGeneration = lock.read {
                check(generation == registration.third &&
                    owners[safeInvocation.capabilityId] == registration.first.info.id) {
                    "Capability registry changed during approval."
                }
                generation
            }
            CapabilityApproval(
                fingerprint(safeInvocation, currentGeneration),
                currentGeneration,
                Math.addExact(clock(), approvalTtlMs)
            )
        } finally {
            registration.second.unlock()
        }
    }

    fun invoke(
        invocation: CapabilityInvocation,
        approval: CapabilityApproval? = null
    ): CapabilityInvocationResult {
        val safeInvocation = immutableInvocation(invocation)
        val registration = lock.read {
            val owner = owners[safeInvocation.capabilityId]
                ?: return@read null
            val adapter = adapters[owner] ?: return@read null
            val executionLock = executionLocks[owner] ?: return@read null
            Triple(adapter, executionLock, generation)
        } ?: return CapabilityInvocationResult(
            ExecutionStatus.FAILED, "Capability is not registered.", errorCode = "CAPABILITY_NOT_FOUND"
        )

        val acquired = try { registration.second.tryLock(2, TimeUnit.SECONDS) }
            catch (_: InterruptedException) {
                Thread.currentThread().interrupt()
                return CapabilityInvocationResult(
                    ExecutionStatus.NOT_STARTED,
                    "Capability invocation was interrupted while waiting for the adapter.",
                    errorCode = "ADAPTER_WAIT_INTERRUPTED"
                )
            }
        if (!acquired) return CapabilityInvocationResult(
            ExecutionStatus.NOT_STARTED,
            "Capability adapter is busy; no operation was dispatched.",
            errorCode = "ADAPTER_BUSY"
        )
        return try {
            val current = lock.read {
                generation == registration.third &&
                    owners[safeInvocation.capabilityId] == registration.first.info.id &&
                    adapters[registration.first.info.id] === registration.first
            }
            if (!current) return CapabilityInvocationResult(
                ExecutionStatus.NOT_STARTED,
                "Capability registry changed before execution; refresh and request approval again.",
                errorCode = "STALE_CAPABILITY_STATE"
            )

            val live = try {
                registration.first.inspect(safeInvocation.capabilityId)
            } catch (error: SecurityException) {
                return CapabilityInvocationResult(
                    ExecutionStatus.FAILED,
                    "Android denied capability inspection: ${error.message ?: "permission restriction"}.",
                    errorCode = "PLATFORM_SECURITY_EXCEPTION"
                )
            } catch (error: Exception) {
                return CapabilityInvocationResult(
                    ExecutionStatus.FAILED,
                    error.message ?: "Capability inspection failed.",
                    errorCode = "CAPABILITY_INSPECTION_FAILED"
                )
            } ?: return CapabilityInvocationResult(
                ExecutionStatus.FAILED, "Adapter no longer exposes this capability.", errorCode = "CAPABILITY_GONE"
            )

            if (live.id != safeInvocation.capabilityId) {
                return CapabilityInvocationResult(
                    ExecutionStatus.FAILED,
                    "Adapter returned a mismatched capability identity; execution was blocked.",
                    errorCode = "CAPABILITY_IDENTITY_MISMATCH"
                )
            }

            val error = validationError(live, safeInvocation)
            if (error != null) {
                return CapabilityInvocationResult(
                    ExecutionStatus.NOT_STARTED, error.second, errorCode = error.first
                )
            }

            val currentGeneration = lock.read {
                if (generation != registration.third ||
                    owners[safeInvocation.capabilityId] != registration.first.info.id) null
                else generation
            } ?: return CapabilityInvocationResult(
                ExecutionStatus.NOT_STARTED,
                "Capability registry changed during inspection; operation was not dispatched.",
                errorCode = "STALE_CAPABILITY_STATE"
            )

            if (requiresApproval(live, safeInvocation)) {
                if (approval == null ||
                    approval.generation != currentGeneration ||
                    clock() >= approval.expiresAtEpochMs ||
                    approval.fingerprint != fingerprint(safeInvocation, currentGeneration) ||
                    !approval.consume()
                ) {
                    return CapabilityInvocationResult(
                        ExecutionStatus.NOT_STARTED,
                        "This exact operation requires a fresh user approval.",
                        errorCode = "APPROVAL_REQUIRED"
                    )
                }
            }

            try {
                registration.first.invoke(safeInvocation)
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
        } finally {
            registration.second.unlock()
        }
    }

    private fun immutableInvocation(invocation: CapabilityInvocation): CapabilityInvocation =
        invocation.copy(
            input = Collections.unmodifiableMap(LinkedHashMap(invocation.input)),
            dataEgress = Collections.unmodifiableList(invocation.dataEgress.map { egress ->
                egress.copy(dataCategories = Collections.unmodifiableList(egress.dataCategories.toList()))
            })
        )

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
            capability.risk.ordinal >= RiskLevel.HIGH.ordinal ||
            invocation.dataEgress.isNotEmpty()

    private fun fingerprint(invocation: CapabilityInvocation, generation: Long): String {
        // Length-prefix every field so user-controlled delimiters cannot create
        // ambiguous encodings or make two different invocations share a receipt.
        val canonical = buildString {
            fun field(value: String) {
                append(value.length).append(':').append(value)
            }
            field(generation.toString())
            field(invocation.capabilityId)
            field(invocation.operation)
            field(invocation.target.orEmpty())
            val inputs = invocation.input.toSortedMap()
            field(inputs.size.toString())
            inputs.forEach { (key, value) ->
                field(key)
                field(value)
            }
            val egressItems = invocation.dataEgress.map { egress ->
                Triple(egress.destination, egress.dataCategories.sorted(), egress.isExternal)
            }.sortedBy { it.first + "|" + it.second.joinToString("|") + "|" + it.third }
            field(egressItems.size.toString())
            egressItems.forEach { (destination, categories, external) ->
                field(destination)
                field(categories.size.toString())
                categories.forEach(::field)
                field(external.toString())
            }
        }
        return MessageDigest.getInstance("SHA-256")
            .digest(canonical.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
    }
}


private fun immutableStates(
    values: Collection<CapabilityRuntimeState>
): List<CapabilityRuntimeState> = Collections.unmodifiableList(
    values.map { state ->
        state.copy(
            capability = state.capability.copy(
                permissionRequirements = Collections.unmodifiableList(
                    state.capability.permissionRequirements.map { it.copy() }
                )
            )
        )
    }
)
