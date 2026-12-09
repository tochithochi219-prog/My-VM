
package com.myvm.core.analyzer

import java.io.File
import java.io.InputStream
import java.io.RandomAccessFile

enum class ImageFormat {
    ANDROID_SPARSE,
    EXT4,
    RAW,
    UNKNOWN
}

data class ImageAnalysisResult(
    val fileName: String,
    val fileSize: Long,
    val format: ImageFormat,
    val isSparse: Boolean,
    val hasExt4Magic: Boolean,
    val warnings: List<String>
)

object ImageAnalyzer {

    private const val SPARSE_MAGIC = 0xED26FF3A.toInt()
    private const val EXT4_MAGIC = 0xEF53

    fun analyze(file: File): ImageAnalysisResult {
        require(file.isFile) {
            "ไม่พบไฟล์ Image"
        }

        return file.inputStream().use { input ->
            analyze(
                fileName = file.name,
                fileSize = file.length(),
                input = input
            )
        }
    }

    fun analyze(
        fileName: String,
        fileSize: Long,
        input: InputStream
    ): ImageAnalysisResult {

        val warnings = mutableListOf<String>()

        val header = ByteArray(4096)
        var total = 0

        while (total < header.size) {
            val count = input.read(
                header,
                total,
                header.size - total
            )

            if (count <= 0) break
            total += count
        }

        val isSparse =
            total >= 4 &&
            littleEndianInt(header, 0) == SPARSE_MAGIC

        val hasExt4Magic =
            total >= 1082 &&
            littleEndianShort(header, 1080) == EXT4_MAGIC

        val format = when {
            isSparse -> ImageFormat.ANDROID_SPARSE
            hasExt4Magic -> ImageFormat.EXT4
            total > 0 -> ImageFormat.RAW
            else -> ImageFormat.UNKNOWN
        }

        if (isSparse) {
            warnings.add(
                "พบ Android Sparse Image ต้องแปลง Sparse เป็น Raw ก่อนตรวจ EXT4 ภายใน"
            )
        }

        if (!hasExt4Magic && !isSparse) {
            warnings.add(
                "ไม่พบ EXT4 magic ในตำแหน่งมาตรฐาน อาจเป็น filesystem อื่นหรือ image ที่มี offset ต่างออกไป"
            )
        }

        if (fileSize <= 0) {
            warnings.add("ไฟล์มีขนาดว่างเปล่า")
        }

        return ImageAnalysisResult(
            fileName = fileName,
            fileSize = fileSize,
            format = format,
            isSparse = isSparse,
            hasExt4Magic = hasExt4Magic,
            warnings = warnings
        )
    }

    private fun littleEndianInt(
        data: ByteArray,
        offset: Int
    ): Int {
        return (data[offset].toInt() and 0xFF) or
            ((data[offset + 1].toInt() and 0xFF) shl 8) or
            ((data[offset + 2].toInt() and 0xFF) shl 16) or
            ((data[offset + 3].toInt() and 0xFF) shl 24)
    }

    private fun littleEndianShort(
        data: ByteArray,
        offset: Int
    ): Int {
        return (data[offset].toInt() and 0xFF) or
            ((data[offset + 1].toInt() and 0xFF) shl 8)
    }
}
