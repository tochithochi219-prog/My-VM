
package com.myvm.core.importer

data class FirmwareAnalysis(
    val sourceName: String,
    val format: FirmwareFormat,
    val partitions: List<PartitionInfo>,
    val hasAndroidSystem: Boolean,
    val hasBootImage: Boolean,
    val detectedSlots: Set<String>,
    val warnings: List<String>
)

object FirmwareAnalyzer {

    fun analyze(
        sourceName: String,
        header: ByteArray = byteArrayOf(),
        entryNames: List<String> = emptyList()
    ): FirmwareAnalysis {

        val format = FirmwareFormatDetector.detect(
            sourceName,
            header
        )

        val partitions = PartitionDetector.detectAll(entryNames)

        val hasSystem = PartitionDetector.hasSystemPartition(partitions)
        val hasBoot = PartitionDetector.hasBootPartition(partitions)

        val slots = partitions
            .mapNotNull { it.slot }
            .toSet()

        val warnings = mutableListOf<String>()

        if (entryNames.isEmpty()) {
            warnings.add(
                "ยังไม่มีรายชื่อไฟล์ภายใน Firmware ให้ตรวจสอบ"
            )
        }

        if (!hasSystem) {
            warnings.add(
                "ไม่พบ system.img หรือ super.img จากรายชื่อไฟล์"
            )
        }

        if (hasSystem && !hasBoot) {
            warnings.add(
                "พบ System แต่ไม่พบ Boot จึงยังยืนยันการบูตไม่ได้"
            )
        }

        if (hasSystem && entryNames.size == 1) {
            warnings.add(
                "พบข้อมูล System เพียงรายการเดียว อาจต้องใช้พาร์ทิชันอื่นเพิ่มเติม"
            )
        }

        if (format == FirmwareFormat.UNKNOWN) {
            warnings.add(
                "ยังไม่สามารถระบุรูปแบบ Firmware ได้"
            )
        }

        if (format == FirmwareFormat.ZIP && entryNames.isEmpty()) {
            warnings.add(
                "ตรวจพบ ZIP แต่ยังไม่ได้อ่านรายชื่อไฟล์ภายใน ZIP"
            )
        }

        return FirmwareAnalysis(
            sourceName = sourceName,
            format = format,
            partitions = partitions,
            hasAndroidSystem = hasSystem,
            hasBootImage = hasBoot,
            detectedSlots = slots,
            warnings = warnings
        )
    }
}
