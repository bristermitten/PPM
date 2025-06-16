package me.bristermitten.ppm.entity.meta

import com.google.inject.Inject
import me.bristermitten.ppm.entity.Package
import me.bristermitten.ppm.entity.PackageId
import me.bristermitten.ppm.entity.parseVersion
import me.bristermitten.ppm.repository.AbstractPackageRepository
import me.bristermitten.ppm.service.PackageManager
import me.xdrop.fuzzywuzzy.FuzzySearch
import java.nio.file.Path

class PluginYMLMetadataExtractor<Id : PackageId> @Inject constructor(
	private val pluginYMLMetadataParser: PluginYMLMetadataParser,
	private val packageRepository: AbstractPackageRepository<Id>
) : LocalMetadataExtractor<Id> {
	override suspend fun extractMetadata(
		pluginFile: Path,
		packageManager: PackageManager
	): LocalPackageMetadata<Id> {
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
		packageManager: PackageManager
	): Set<Package<Id>> {
		return dependencies.mapNotNull { dependency ->
			val searchResults = packageRepository.searchByName(dependency)

			// Extract the packages from the search results
			val packages = searchResults.map { it.item }

			// Use FuzzySearch on the package names
			val search = FuzzySearch.extractOne(dependency, packages) { it.name }
			val matchingDependency = search.referent

			if (matchingDependency == null) {
				println("Warning: Plugin $source references a dependency that couldn't be found - $dependency")
				return@mapNotNull null
			}

			packageManager.installPackage(matchingDependency)
			println("Downloaded dependency ${matchingDependency.name}")

			matchingDependency
		}.toSet()
	}
}
