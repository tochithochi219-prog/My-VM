package com.myvm.core

import android.os.Build
import java.io.File

/**
 * Read-only host capability probe. It does not change device settings,
 * unlock the bootloader, root the phone, or access guest data.
 */
class DeviceProbe {
    fun inspect(): HostReport {
        val kvm = File("/dev/kvm")
        val cpu = runCatching {
            File("/proc/cpuinfo").readText().take(5000)
        }.getOrElse { "Unable to read /proc/cpuinfo: ${it.javaClass.simpleName}" }

        val notes = mutableListOf<String>()
        notes += "This is a capability check only; it does not start a virtual machine."
        notes += "A present /dev/kvm node does not by itself prove an app can use KVM."
        notes += "Android AVF APIs are restricted system APIs and may not be callable by an ordinary Play-installed app."

        if (!kvm.exists()) {
            notes += "No /dev/kvm device node is visible to this app."
        } else if (!kvm.canRead() || !kvm.canWrite()) {
            notes += "/dev/kvm exists but is not readable/writable by this app."
        } else {
            notes += "/dev/kvm appears accessible; native backend testing is still required."
        }

        // Third-party apps cannot reliably discover AVF through public SDK APIs.
        // Keep this explicitly unknown instead of guessing.
        val avfPresent = false

        return HostReport(
            androidRelease = Build.VERSION.RELEASE ?: "unknown",
            sdkInt = Build.VERSION.SDK_INT,
            abiList = Build.SUPPORTED_ABIS.toList(),
            cpuInfo = cpu,
            kvmDevicePresent = kvm.exists(),
            kvmDeviceAccessible = kvm.exists() && kvm.canRead() && kvm.canWrite(),
            avfFrameworkPresent = avfPresent,
            notes = notes
        )
    }
}
