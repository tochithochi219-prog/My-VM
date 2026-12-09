
package com.myvm.core.importer

import android.app.Activity
import android.content.Intent
import android.net.Uri

class FirmwarePicker(
    private val activity: Activity
) {

    fun open() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "*/*"

            putExtra(
                Intent.EXTRA_MIME_TYPES,
                arrayOf(
                    "application/zip",
                    "application/octet-stream",
                    "application/x-gzip",
                    "application/x-xz",
                    "application/x-android-disk-image"
                )
            )

            addFlags(
                Intent.FLAG_GRANT_READ_URI_PERMISSION or
                Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION
            )
        }

        activity.startActivityForResult(
            intent,
            REQUEST_CODE
        )
    }

    fun handleResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?,
        onResult: (FirmwareImportResult) -> Unit
    ): Boolean {

        if (requestCode != REQUEST_CODE) {
            return false
        }

        if (resultCode != Activity.RESULT_OK) {
            return true
        }

        val uri: Uri = data?.data ?: return true

        try {
            activity.contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        } catch (_: SecurityException) {
            // บางแอปเลือกไฟล์อาจไม่อนุญาตให้เก็บสิทธิ์ถาวร
        }

        val result = FirmwareImporter.importFirmware(
            activity,
            uri
        )

        onResult(result)

        return true
    }

    companion object {
        const val REQUEST_CODE = 7101
    }
}
