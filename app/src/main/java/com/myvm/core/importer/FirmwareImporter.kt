
package com.myvm.core.importer

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import java.io.IOException
import java.util.zip.ZipInputStream

data class FirmwareImportResult(
    val sourceName: String,
    val analysis: FirmwareAnalysis?,
    val entryNames: List<String>,
    val success: Boolean,
    val message: String
)

object FirmwareImporter {

    fun importFirmware(
        context: Context,
        uri: Uri
    ): FirmwareImportResult {

        val resolver = context.contentResolver
        val sourceName = getFileName(context, uri)

        return try {
            val header = readHeader(context, uri)

            val format = FirmwareFormatDetector.detect(
                sourceName,
                header
            )

            val entryNames = when (format) {
                FirmwareFormat.ZIP -> readZipEntries(context, uri)

                FirmwareFormat.IMG,
                FirmwareFormat.PAYLOAD,
                FirmwareFormat.GZIP,
                FirmwareFormat.XZ -> listOf(sourceName)

                else -> emptyList()
            }

            val analysis = FirmwareAnalyzer.analyze(
                sourceName = sourceName,
                header = header,
                entryNames = entryNames
            )

            FirmwareImportResult(
                sourceName = sourceName,
                analysis = analysis,
                entryNames = entryNames,
                success = true,
                message = "นำเข้าไฟล์และตรวจสอบเบื้องต้นแล้ว"
            )

        } catch (e: Exception) {
            FirmwareImportResult(
                sourceName = sourceName,
                analysis = null,
                entryNames = emptyList(),
                success = false,
                message = e.message ?: "ไม่สามารถอ่านไฟล์ได้"
            )
        }
    }

    private fun getFileName(
        context: Context,
        uri: Uri
    ): String {

        var name = "unknown_firmware"

        context.contentResolver.query(
            uri,
            arrayOf(OpenableColumns.DISPLAY_NAME),
            null,
            null,
            null
        )?.use { cursor ->

            if (cursor.moveToFirst()) {
                val index = cursor.getColumnIndex(
                    OpenableColumns.DISPLAY_NAME
                )

                if (index >= 0) {
                    name = cursor.getString(index)
                        ?: name
                }
            }
        }

        return name
    }

    private fun readHeader(
        context: Context,
        uri: Uri
    ): ByteArray {

        val buffer = ByteArray(16)

        context.contentResolver.openInputStream(uri)?.use {
            val count = it.read(buffer)

            if (count <= 0) {
                return byteArrayOf()
            }

            return buffer.copyOf(count)
        }

        throw IOException("เปิดไฟล์ไม่ได้")
    }

    private fun readZipEntries(
        context: Context,
        uri: Uri
    ): List<String> {

        val entries = mutableListOf<String>()

        context.contentResolver.openInputStream(uri)?.use { input ->

            ZipInputStream(input).use { zip ->

                var entry = zip.nextEntry

                while (entry != null) {

                    if (!entry.isDirectory) {
                        entries.add(entry.name)
                    }

                    zip.closeEntry()
                    entry = zip.nextEntry
                }
            }

        } ?: throw IOException("เปิด ZIP ไม่ได้")

        return entries
    }
}
