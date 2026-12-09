
package com.myvm.core

import android.app.Activity
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import com.myvm.core.importer.FirmwareImportResult
import com.myvm.core.importer.FirmwarePicker

class MainActivity : Activity() {

    private lateinit var picker: FirmwarePicker
    private lateinit var resultText: TextView
    private lateinit var deviceText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        picker = FirmwarePicker(this)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 40, 32, 32)
        }

        val title = TextView(this).apply {
            text = "MyVM"
            textSize = 30f
            gravity = Gravity.CENTER
        }

        val subtitle = TextView(this).apply {
            text = "Android Firmware Engine"
            textSize = 15f
            gravity = Gravity.CENTER
        }

        val importButton = Button(this).apply {
            text = "IMPORT FIRMWARE"
            textSize = 16f
            setOnClickListener {
                picker.open()
            }
        }

        resultText = TextView(this).apply {
            text = "ยังไม่มี Firmware ที่นำเข้า"
            textSize = 14f
        }

        deviceText = TextView(this).apply {
            textSize = 13f
        }

        val report = DeviceProbe().inspect()

        deviceText.text = buildString {
            appendLine("DEVICE INFORMATION")
            appendLine("Android: ${report.androidRelease} (SDK ${report.sdkInt})")
            appendLine("ABIs: ${report.abiList.joinToString()}")
            appendLine("KVM exists: ${report.kvmDevicePresent}")
            appendLine("KVM accessible: ${report.kvmDeviceAccessible}")
            appendLine("AVF: Not verified")
            appendLine()
            appendLine("CPU INFO")
            appendLine(report.cpuInfo)
            appendLine()
            appendLine("NOTES")
            report.notes.forEach {
                appendLine("• $it")
            }
        }

        layout.addView(title)
        layout.addView(subtitle)
        layout.addView(importButton)
        layout.addView(resultText)
        layout.addView(deviceText)

        setContentView(
            ScrollView(this).apply {
                addView(layout)
            }
        )
    }

    @Deprecated("Deprecated in Android API")
    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: android.content.Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        picker.handleResult(
            requestCode,
            resultCode,
            data
        ) { result ->
            showImportResult(result)
        }
    }

    private fun showImportResult(result: FirmwareImportResult) {

        resultText.text = buildString {

            appendLine("FIRMWARE IMPORT RESULT")
            appendLine()
            appendLine("File: ${result.sourceName}")
            appendLine("Status: ${result.message}")
            appendLine("Success: ${result.success}")
            appendLine()

            val analysis = result.analysis

            if (analysis != null) {

                appendLine("FORMAT: ${analysis.format}")
                appendLine("Android system found: ${analysis.hasAndroidSystem}")
                appendLine("Boot image found: ${analysis.hasBootImage}")
                appendLine("Slots: ${analysis.detectedSlots}")
                appendLine()

                appendLine("PARTITIONS")

                analysis.partitions.forEach {
                    appendLine("${it.fileName} -> ${it.type}")
                }

                appendLine()
                appendLine("FIRMWARE WARNINGS")

                analysis.warnings.forEach {
                    appendLine("• $it")
                }
            }

            val image = result.imageAnalysis

            if (image != null) {

                appendLine()
                appendLine("======================")
                appendLine("ANDROID IMAGE ANALYSIS")
                appendLine("======================")

                appendLine("Image: ${image.fileName}")

                appendLine(
                    "Image size: ${
                        if (image.fileSize >= 0) {
                            "%.2f MB".format(
                                image.fileSize / (1024.0 * 1024.0)
                            )
                        } else {
                            "Unknown"
                        }
                    }"
                )

                appendLine("Image format: ${image.format}")
                appendLine("Android Sparse: ${image.isSparse}")
                appendLine("EXT4 Magic: ${image.hasExt4Magic}")

                appendLine()
                appendLine("IMAGE WARNINGS")

                if (image.warnings.isEmpty()) {
                    appendLine("No basic header warnings")
                } else {
                    image.warnings.forEach {
                        appendLine("• $it")
                    }
                }
            }
        }
    }
}
