
package com.myvm.core.importer

enum class FirmwareFormat {
    ZIP,
    IMG,
    GZIP,
    XZ,
    PAYLOAD,
    UNKNOWN
}

object FirmwareFormatDetector {

    fun detect(
        fileName: String,
        header: ByteArray = byteArrayOf()
    ): FirmwareFormat {

        // ZIP signature
        if (
            header.size >= 4 &&
            header[0] == 0x50.toByte() &&
            header[1] == 0x4B.toByte()
        ) {
            return FirmwareFormat.ZIP
        }

        // GZIP signature
        if (
            header.size >= 2 &&
            header[0] == 0x1F.toByte() &&
            header[1] == 0x8B.toByte()
        ) {
            return FirmwareFormat.GZIP
        }

        // XZ signature
        val xzSignature = byteArrayOf(
            0xFD.toByte(),
            0x37,
            0x7A,
            0x58,
            0x5A,
            0x00
        )

        if (
            header.size >= xzSignature.size &&
            xzSignature.indices.all {
                header[it] == xzSignature[it]
            }
        ) {
            return FirmwareFormat.XZ
        }

        // File extension fallback
        return when (
            fileName.substringAfterLast("/", fileName)
                .lowercase()
        ) {
            "payload.bin" -> FirmwareFormat.PAYLOAD
            else -> when {
                fileName.endsWith(".zip", true) ->
                    FirmwareFormat.ZIP

                fileName.endsWith(".img", true) ->
                    FirmwareFormat.IMG

                fileName.endsWith(".gz", true) ->
                    FirmwareFormat.GZIP

                fileName.endsWith(".xz", true) ->
                    FirmwareFormat.XZ

                fileName.endsWith(".bin", true) &&
                    fileName.substringAfterLast("/")
                        .equals("payload.bin", true) ->
                    FirmwareFormat.PAYLOAD

                else -> FirmwareFormat.UNKNOWN
            }
        }
    }
}
