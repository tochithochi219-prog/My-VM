
package com.myvm.core.importer

enum class PartitionType {
    SYSTEM,
    GSI,
    SYSTEM_EXT,
    VENDOR,
    PRODUCT,
    ODM,
    BOOT,
    INIT_BOOT,
    VENDOR_BOOT,
    RECOVERY,
    VB_META,
    SUPER,
    DTBO,
    MODEM,
    CACHE,
    USERDATA,
    OTHER
}

data class PartitionInfo(
    val fileName: String,
    val type: PartitionType,
    val slot: String? = null,
    val isSparse: Boolean = false
)

object PartitionDetector {

    fun detect(fileName: String): PartitionInfo {

        val name = fileName.substringAfterLast("/")
            .lowercase()
            .removeSuffix(".lz4")
            .removeSuffix(".gz")
            .removeSuffix(".xz")

        val base = name.removeSuffix(".img")

        val slot = when {
            base.endsWith("_a") -> "a"
            base.endsWith("_b") -> "b"
            else -> null
        }

        val partitionName = base
            .removeSuffix("_a")
            .removeSuffix("_b")

        val type = when {
            partitionName == "system" ->
                PartitionType.SYSTEM

            partitionName == "super" ->
                PartitionType.SUPER

            partitionName.contains("gsi") &&
                name.endsWith(".img") ->
                PartitionType.GSI

            partitionName == "system_ext" ->
                PartitionType.SYSTEM_EXT

            partitionName == "vendor" ->
                PartitionType.VENDOR

            partitionName == "product" ->
                PartitionType.PRODUCT

            partitionName == "odm" ->
                PartitionType.ODM

            partitionName == "boot" ->
                PartitionType.BOOT

            partitionName == "init_boot" ->
                PartitionType.INIT_BOOT

            partitionName == "vendor_boot" ->
                PartitionType.VENDOR_BOOT

            partitionName == "recovery" ->
                PartitionType.RECOVERY

            partitionName == "vbmeta" ->
                PartitionType.VB_META

            partitionName == "dtbo" ->
                PartitionType.DTBO

            partitionName == "modem" ->
                PartitionType.MODEM

            partitionName == "cache" ->
                PartitionType.CACHE

            partitionName == "userdata" ||
                partitionName == "data" ->
                PartitionType.USERDATA

            else -> PartitionType.OTHER
        }

        return PartitionInfo(
            fileName = fileName,
            type = type,
            slot = slot
        )
    }

    fun detectAll(fileNames: List<String>): List<PartitionInfo> {
        return fileNames.map { detect(it) }
    }

    fun hasSystemPartition(
        partitions: List<PartitionInfo>
    ): Boolean {
        return partitions.any {
            it.type == PartitionType.SYSTEM ||
            it.type == PartitionType.GSI ||
            it.type == PartitionType.SUPER
        }
    }

    fun hasBootPartition(
        partitions: List<PartitionInfo>
    ): Boolean {
        return partitions.any {
            it.type == PartitionType.BOOT
        }
    }
}
