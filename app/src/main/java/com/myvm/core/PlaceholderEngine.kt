package com.myvm.core

/**
 * Safe placeholder until a supported virtualization backend is confirmed.
 * Never reports a successful VM boot when no VM has actually started.
 */
class PlaceholderEngine : VmEngine {
    override fun inspectHost(): HostReport = DeviceProbe().inspect()

    override fun start(config: VmConfig): EngineResult =
        EngineResult.Failed("No virtualization backend has been configured for this device.")

    override fun stop(): EngineResult =
        EngineResult.Failed("No VM is currently managed by a backend.")
}
