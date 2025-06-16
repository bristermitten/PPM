package me.bristermitten.ppm.service

import com.google.inject.Inject
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.asFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.reduce
import me.bristermitten.ppm.entity.Package
import me.bristermitten.ppm.entity.PackageId
import me.bristermitten.ppm.repository.AbstractPackageRepository
import me.bristermitten.ppm.search.SearchResult
import me.bristermitten.ppm.search.SearchService
import okhttp3.ResponseBody

/**
 * Aggregates a set of package repositories into a single repository.
 */
class AggregateRepository
@Inject constructor(
	private val packageManager: PackageManager,
	private val searchService: SearchService
) :
	AbstractPackageRepository<PackageId>, PackageManager {
	private val managers = mutableSetOf<AbstractPackageRepository<out PackageId>>()

	override suspend fun getAll(): Set<Package<PackageId>> = coroutineScope {
		managers.map {
			async {
				it.getAll()
			}
		}.awaitAll()
			.flatten()
			.toSet()
	}

	override suspend fun getById(id: PackageId): Package<PackageId>? {
		return managers
			.asFlow()
			.map { it.getById(id) }
			.firstOrNull { it != null }
	}

	@Suppress("UNCHECKED_CAST")
	override suspend fun searchByName(name: String): Set<SearchResult<Package<PackageId>>> {
		// Use the search service to search across all repositories
		// The repositories are already added to the search service when they're added to this repository
		return searchService.search(name).toSet()
	}


	override suspend fun getPackageContents(id: PackageId): ResponseBody {
		return managers
			.asFlow()
			.map { it.getPackageContents(id) }
			.firstOrNull()
			?: throw IllegalArgumentException("No package found with ID $id")
	}

	override suspend fun installPackage(toDownload: Package<PackageId>) {
		packageManager.installPackage(toDownload)
	}

	fun addRepository(repository: AbstractPackageRepository<out PackageId>) {
		managers.add(repository)
		searchService.addRepository(repository)
	}

	fun addRepositories(vararg repositories: AbstractPackageRepository<out PackageId>): AggregateRepository {
		managers.addAll(repositories)
		searchService.addRepositories(*repositories)
		return this
	}

}
