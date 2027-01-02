package dev.feiyu.faar

/**
 * Process-wide entry point for FAAR's built-in native capability adapters.
 * Future adapter bundles are registered here without changing the bus contract.
 */
data class CapabilityRefreshStatus(
    val lastAttemptAtEpochMs: Long = 0L,
    val lastSuccessAtEpochMs: Long = 0L,
    val generation: Long = 0L,
    val lastError: String? = null
)

object NativeCapabilityRuntime {
    @Volatile
    private var instance: NativeCapabilityBus? = null

    @Volatile
    private var refreshStatus = CapabilityRefreshStatus()

    @Synchronized
    fun initialize(context: android.content.Context): NativeCapabilityBus {
        instance?.let { return it }
        return NativeCapabilityBus().also { bus ->
            bus.registerAdapter(AndroidInteractionAdapter(context.applicationContext))
            bus.registerAdapter(AndroidDeviceAdapter(context.applicationContext))
            bus.registerAdapter(VoiceOutputAdapter(context.applicationContext))
            bus.registerAdapter(BluetoothCapabilityAdapter(context.applicationContext))
            instance = bus
        }
    }

    fun isInitialized(): Boolean = instance != null

    fun bus(): NativeCapabilityBus =
        instance ?: throw IllegalStateException("NativeCapabilityRuntime has not been initialized.")

    /** Shared deterministic task orchestrator layered above the stable bus contract. */
    fun taskEngine(): CapabilityTaskEngine = CapabilityTaskEngine(bus())

    /** Dependency-aware planner; it still delegates every invocation to the task engine and bus gates. */
    fun planEngine(): CapabilityPlanEngine = CapabilityPlanEngine(taskEngine())

    /**
     * Refresh the live registry without making a transient adapter/platform failure fatal to the host Activity.
     * NativeCapabilityBus builds a complete replacement snapshot before publishing it. If discovery fails,
     * its previous snapshot remains valid; the next lifecycle/manual refresh can retry.
     */
    @Synchronized
    fun refresh(): List<CapabilityRuntimeState> {
        val bus = instance ?: throw IllegalStateException("NativeCapabilityRuntime has not been initialized.")
        val attemptedAt = System.currentTimeMillis()
        return try {
            val states = bus.refresh()
            refreshStatus = CapabilityRefreshStatus(
                lastAttemptAtEpochMs = attemptedAt,
                lastSuccessAtEpochMs = System.currentTimeMillis(),
                generation = bus.generation(),
                lastError = null
            )
            states
        } catch (error: Exception) {
            refreshStatus = CapabilityRefreshStatus(
                lastAttemptAtEpochMs = attemptedAt,
                lastSuccessAtEpochMs = refreshStatus.lastSuccessAtEpochMs,
                generation = bus.generation(),
                lastError = (error.message ?: error.javaClass.simpleName).take(240)
            )
            bus.snapshot()
        }
    }

    fun refreshStatus(): CapabilityRefreshStatus = refreshStatus
}
