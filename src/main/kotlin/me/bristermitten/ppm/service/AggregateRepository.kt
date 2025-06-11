package me.bristermitten.ppm.service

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
import okhttp3.ResponseBody

/**
 * Aggregates a set of package repositories into a single repository.
 */
class AggregateRepository
	(
	private val managers: List<AbstractPackageRepository<out PackageId>>
) :
	AbstractPackageRepository<PackageId>, PackageManager {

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

	override suspend fun searchByName(name: String): Set<Package<PackageId>> {

		return managers
			.asFlow()
			.map { it.searchByName(name) }
			.map { it.toSet() }
			.reduce { acc, set -> acc + set }
			.toSet()
	}


	override suspend fun getPackageContents(id: PackageId): ResponseBody {
		TODO()
	}

	override suspend fun installPackage(toDownload: Package<PackageId>) {
//		managers.forEach { it.installPackage(toDownload) }
	}


}