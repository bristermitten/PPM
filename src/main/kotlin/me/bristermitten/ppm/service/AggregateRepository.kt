package me.bristermitten.ppm.service

import me.bristermitten.ppm.entity.Package
import me.bristermitten.ppm.entity.PackageId
import me.bristermitten.ppm.repository.AbstractPackageRepository
import me.bristermitten.ppm.util.map
import me.bristermitten.ppm.util.sequenceCalls
import okhttp3.ResponseBody
import retrofit2.Call

/**
 * Aggregates a set of package repositories into a single repository.
 */
class AggregateRepository
	(private val managers: List<AbstractPackageRepository<out PackageId>>) :
	AbstractPackageRepository<PackageId> {

	@Suppress("UNCHECKED_CAST")
	override val getAll: Call<out Set<Package<PackageId>>>
		get() = sequenceCalls(managers.map { it.getAll })
			.map { it.flatten().toSet() as Set<Package<PackageId>> }

	override fun getById(id: PackageId): Call<out Package<PackageId>?> {
		return sequenceCalls(managers.map { it.getById(id) })
			.map { responses ->
				responses.firstOrNull { it != null } as Package<PackageId>?
			}
	}

	override fun searchByName(name: String): Call<out Set<Package<PackageId>>> {
		return sequenceCalls(managers.map { it.searchByName(name) })
			.map { responses ->
				@Suppress("UNCHECKED_CAST")
				responses.flatten().toSet() as Set<Package<PackageId>>
			}
	}

	override suspend fun getPackageContents(id: PackageId): ResponseBody {
		TODO()
	}


}