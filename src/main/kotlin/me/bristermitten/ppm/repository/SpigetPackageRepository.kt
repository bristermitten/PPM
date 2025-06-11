package me.bristermitten.ppm.repository

import com.google.inject.Inject
import me.bristermitten.ppm.entity.Package
import me.bristermitten.ppm.entity.PackageId
import me.bristermitten.ppm.entity.spigot.SpigotPackage
import me.bristermitten.ppm.entity.spigot.SpigotPackageId
import okhttp3.ResponseBody
import retrofit2.http.GET
import retrofit2.http.Path

class SpigotPackageRepository @Inject constructor(private val api: SpigetApi) : PackageRepository<SpigotPackageId> {
	override suspend fun getAll(): Set<SpigotPackage> = api.getAll()

	override suspend fun getById(id: PackageId): Package<SpigotPackageId>? {
		if (id !is SpigotPackageId) {
			throw IllegalArgumentException("Expected SpigotPackageId, got ${id::class.java.simpleName}")
		}
		return api.getById(id)
	}


	override suspend fun searchByName(name: String): Set<SpigotPackage> = api.searchByName(name)

	override suspend fun getPackageContents(id: SpigotPackageId): ResponseBody = api.getPackageContents(id)

	override suspend fun getByIdExact(id: SpigotPackageId): Package<SpigotPackageId>? {
		return api.getById(id)
	}
}

interface SpigetApi {
	@GET("resources?size=10000?fields=id,tag,author,description,category")
	suspend fun getAll(): Set<SpigotPackage>

	@GET("resources/{resource}")
	suspend fun getById(@Path("resource") id: PackageId): SpigotPackage?

	@GET("search/resources/{query}?field=name")
	suspend fun searchByName(@Path("query") name: String): Set<SpigotPackage>

	@GET("resources/{resource}/download")
	suspend fun getPackageContents(@Path("resource") id: SpigotPackageId): ResponseBody
}
