package me.bristermitten.ppm.repository

import me.bristermitten.ppm.entity.Package
import me.bristermitten.ppm.entity.PackageId
import me.bristermitten.ppm.search.SearchResult
import okhttp3.ResponseBody
import retrofit2.Call

/**
 * Defines a general repository for Packages.
 * This will usually be either:
 * 1. SpigotMC
 * 2. A GitHub Repository
 */
interface AbstractPackageRepository<Id : PackageId> {
	suspend fun getAll(): Set<Package<Id>>

	/**
	 * Performs an exact match search for a package by its ID.
	 *
	 * @param id The ID of the package to retrieve.
	 * @return A [Call] that returns the package if found, or null if not found.
	 */
	suspend fun getById(id: PackageId): Package<Id>?

	/**
	 * Searches the entire repository for packages by name.
	 * This is a fuzzy search, so it may return multiple results (the exact definition of "fuzzy" is up to the implementation).
	 *
	 * @param name The name to search for.
	 * @return A [Call] that returns a set of packages matching the name.
	 */
	suspend fun searchByName(name: String): Set<SearchResult<Package<Id>>>

	suspend fun getPackageContents(id: PackageId): ResponseBody?
}

interface PackageRepository<Id : PackageId> : AbstractPackageRepository<Id> {
	/**
	 * Performs an exact match search for a package by its ID, ensuring that the ID type matches.

	 *
	 * @param id The ID of the package to retrieve.
	 * @return A [Call] that returns the package if found, or null if not found.
	 */
	suspend fun getByIdExact(id: Id): Package<Id>?


}