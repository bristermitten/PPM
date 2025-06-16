package me.bristermitten.ppm.search

import com.google.inject.Inject
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import me.bristermitten.ppm.entity.Package
import me.bristermitten.ppm.entity.PackageId
import me.bristermitten.ppm.repository.AbstractPackageRepository

/**
 * Service for searching packages across multiple repositories.
 *
 * Each repository can implement its own searching in a uniform way.
 * For example, GitHub repos need to be able to search the artifacts, but also prioritize the repo name.
 * If a user searches for "Essentials", the "EssentialsX-blah" artifacts should be prioritized over
 * some SpigotMC results even though they don't match the name exactly.
 */
class SearchService @Inject constructor() {

	private val repositories = mutableListOf<AbstractPackageRepository<out PackageId>>()

	/**
	 * Adds a repository to the search service.
	 */
	fun addRepository(repository: AbstractPackageRepository<out PackageId>) {
		repositories.add(repository)
	}

	/**
	 * Adds multiple repositories to the search service.
	 */
	fun addRepositories(vararg repos: AbstractPackageRepository<out PackageId>): SearchService {
		repositories.addAll(repos)
		return this
	}

	/**
	 * Searches for packages across all repositories.
	 *
	 * @param query The search query.
	 * @return A sorted list of search results, with the most relevant results first.
	 */
	@Suppress("UNCHECKED_CAST")
	suspend fun search(query: String): List<SearchResult<Package<PackageId>>> = coroutineScope {
		// Search in parallel across all repositories
		val results = repositories.map { repo ->
			async {
				repo.searchByName(query)
			}
		}.awaitAll()
			.flatten()
			.sortedByDescending { it.score } as List<SearchResult<Package<PackageId>>>

		results
	}
}
