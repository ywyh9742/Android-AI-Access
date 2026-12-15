package dev.feiyu.faar

/**
 * Process-wide entry point for FAAR's built-in native capability adapters.
 * Future adapter bundles are registered here without changing the bus contract.
 */
object NativeCapabilityRuntime {
    @Volatile
    private var instance: NativeCapabilityBus? = null

    @Synchronized
    fun initialize(): NativeCapabilityBus {
        instance?.let { return it }
        return NativeCapabilityBus().also { bus ->
            bus.registerAdapter(AndroidInteractionAdapter())
            instance = bus
        }
    }

    fun bus(): NativeCapabilityBus =
        instance ?: throw IllegalStateException("NativeCapabilityRuntime has not been initialized.")

    fun refresh(): List<CapabilityRuntimeState> = bus().refresh()
}
