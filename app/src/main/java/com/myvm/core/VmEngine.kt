package com.myvm.core

/**
 * Public contract for the future VM backend.
 *
 * This first milestone deliberately does not pretend to boot a guest OS.
 * A real backend will be selected only after the target phone's capabilities
 * and required privileges have been verified.
 */
interface VmEngine {
    fun inspectHost(): HostReport
    fun start(config: VmConfig): EngineResult
    fun stop(): EngineResult
}

data class VmConfig(
    val memoryMiB: Int,
    val diskMiB: Int,
    val architecture: String = "arm64"
)

data class HostReport(
    val androidRelease: String,
    val sdkInt: Int,
    val abiList: List<String>,
    val cpuInfo: String,
    val kvmDevicePresent: Boolean,
    val kvmDeviceAccessible: Boolean,
    val avfFrameworkPresent: Boolean,
    val notes: List<String>
)

sealed class EngineResult {
    data object NotImplemented : EngineResult()
    data class Failed(val reason: String) : EngineResult()
}
