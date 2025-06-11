package me.bristermitten.ppm.entity.meta

import me.bristermitten.ppm.entity.Package
import me.bristermitten.ppm.entity.PackageId
import me.bristermitten.ppm.entity.parseVersion
import me.bristermitten.ppm.repository.AbstractPackageRepository
import me.bristermitten.ppm.service.PackageManager
import me.bristermitten.ppm.util.distanceTo
import java.nio.file.Path

class PluginYMLMetadataExtractor<Id : PackageId>(
	private val pluginYMLMetadataParser: PluginYMLMetadataParser,
	private val packageRepository: AbstractPackageRepository<Id>
) : LocalMetadataExtractor<Id> {
	override suspend fun extractMetadata(pluginFile: Path, packageManager: PackageManager<Id>): LocalPackageMetadata<Id> {
		val meta = pluginYMLMetadataParser.extractMetadata(pluginFile)

		val dependencies = downloadDependencies(meta.name, meta.depend, packageManager)
		val softDependencies = downloadDependencies(meta.name, meta.softDepend, packageManager)

		val version = meta.version
		val versionData = parseVersion(version)

		return LocalPackageMetadata(dependencies, softDependencies, versionData, meta.name)
	}


	private suspend fun downloadDependencies(
		source: String,
		dependencies: Set<String>,
		packageManager: PackageManager<Id>
	): Set<Package<Id>> {
		return dependencies.mapNotNull {
			val byName = packageRepository.searchByName(it).execute().body()

			val matchingDependency = byName?.minBy { dependency ->
				dependency.name.distanceTo(it)
			}

			if (matchingDependency == null) {
				println("Warning: Plugin $source references a dependency that couldn't be found - $it")
				return@mapNotNull null
			}


			packageManager.installPackage(matchingDependency)
			println("Downloaded dependency ${matchingDependency.name}")

			matchingDependency
		}.toSet()
	}
}
