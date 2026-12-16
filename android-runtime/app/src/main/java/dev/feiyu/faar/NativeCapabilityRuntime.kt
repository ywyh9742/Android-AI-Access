package dev.feiyu.faar

/**
 * Process-wide entry point for FAAR's built-in native capability adapters.
 * Future adapter bundles are registered here without changing the bus contract.
 */
object NativeCapabilityRuntime {
    @Volatile
    private var instance: NativeCapabilityBus? = null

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

    fun bus(): NativeCapabilityBus =
        instance ?: throw IllegalStateException("NativeCapabilityRuntime has not been initialized.")

    /** Shared deterministic task orchestrator layered above the stable bus contract. */
    fun taskEngine(): CapabilityTaskEngine = CapabilityTaskEngine(bus())

    /** Dependency-aware planner; it still delegates every invocation to the task engine and bus gates. */
    fun planEngine(): CapabilityPlanEngine = CapabilityPlanEngine(taskEngine())

    fun refresh(): List<CapabilityRuntimeState> = bus().refresh()
}
