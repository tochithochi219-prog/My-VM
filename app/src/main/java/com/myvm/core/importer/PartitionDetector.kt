
package com.myvm.core.importer

enum class PartitionType {
    SYSTEM, SYSTEM_EXT, VENDOR, PRODUCT, ODM, BOOT, INIT_BOOT,
    VENDOR_BOOT, RECOVERY, VB_META, SUPER, DTBO, MODEM, CACHE,
    USERDATA, OTHER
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

        val partitionName = base.removeSuffix("_a").removeSuffix("_b")

        val type = when (partitionName) {
            "system" -> PartitionType.SYSTEM
            "system_ext" -> PartitionType.SYSTEM_EXT
            "vendor" -> PartitionType.VENDOR
            "product" -> PartitionType.PRODUCT
            "odm" -> PartitionType.ODM
            "boot" -> PartitionType.BOOT
            "init_boot" -> PartitionType.INIT_BOOT
            "vendor_boot" -> PartitionType.VENDOR_BOOT
            "recovery" -> PartitionType.RECOVERY
            "vbmeta" -> PartitionType.VB_META
            "super" -> PartitionType.SUPER
            "dtbo" -> PartitionType.DTBO
            "modem" -> PartitionType.MODEM
            "cache" -> PartitionType.CACHE
            "userdata", "data" -> PartitionType.USERDATA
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

    fun hasSystemPartition(partitions: List<PartitionInfo>): Boolean {
        return partitions.any {
            it.type == PartitionType.SYSTEM ||
            it.type == PartitionType.SUPER
        }
    }

    fun hasBootPartition(partitions: List<PartitionInfo>): Boolean {
        return partitions.any {
            it.type == PartitionType.BOOT
        }
    }
}
