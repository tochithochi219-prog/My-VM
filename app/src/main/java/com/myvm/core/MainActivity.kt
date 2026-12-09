package com.myvm.core

import android.app.Activity
import android.os.Bundle
import android.widget.TextView

/**
 * Temporary engineering probe screen, not the final product UI.
 * It exposes the host report so we can choose a realistic VM backend.
 */
class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val report = DeviceProbe().inspect()
        val text = buildString {
            appendLine("MyVM Core Probe 0.1.0")
            appendLine()
            appendLine("Android: ${report.androidRelease} (SDK ${report.sdkInt})")
            appendLine("ABIs: ${report.abiList.joinToString()}")
            appendLine("/dev/kvm exists: ${report.kvmDevicePresent}")
            appendLine("/dev/kvm accessible: ${report.kvmDeviceAccessible}")
            appendLine("AVF: not verified by public app API")
            appendLine()
            appendLine("CPU INFO")
            appendLine(report.cpuInfo)
            appendLine()
            appendLine("NOTES")
            report.notes.forEach { appendLine("• $it") }
            appendLine()
            appendLine("VM boot: NOT IMPLEMENTED — waiting for capability results.")
        }
        setContentView(TextView(this).apply {
            this.text = text
            textSize = 13f
            setPadding(32, 48, 32, 32)
        })
    }
}
