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
            bus.registerAdapter(AndroidInteractionAdapter())
            bus.registerAdapter(AndroidDeviceAdapter(context.applicationContext))\n            bus.registerAdapter(BluetoothCapabilityAdapter(context.applicationContext))
            VoiceOutputEngine.initialize(context.applicationContext)
            instance = bus
        }
    }

    fun bus(): NativeCapabilityBus =
        instance ?: throw IllegalStateException("NativeCapabilityRuntime has not been initialized.")

    fun refresh(): List<CapabilityRuntimeState> = bus().refresh()
}
