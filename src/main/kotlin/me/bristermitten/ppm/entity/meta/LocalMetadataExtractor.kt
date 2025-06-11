package me.bristermitten.ppm.entity.meta

import me.bristermitten.ppm.entity.PackageId
import me.bristermitten.ppm.service.PackageManager
import java.nio.file.Path

interface LocalMetadataExtractor<Id : PackageId> {
	suspend fun extractMetadata(pluginFile: Path, packageManager: PackageManager<Id>): LocalPackageMetadata<Id>
}
