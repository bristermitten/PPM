package me.bristermitten.ppm.repository

import com.google.inject.Inject
import me.bristermitten.ppm.entity.Package
import me.bristermitten.ppm.entity.PackageId
import me.bristermitten.ppm.entity.spigot.SpigotPackage
import me.bristermitten.ppm.entity.spigot.SpigotPackageId
import me.bristermitten.ppm.util.runNulling404
import okhttp3.ResponseBody
import retrofit2.http.GET
import retrofit2.http.Path

class SpigotPackageRepository @Inject constructor(private val api: SpigetApi) : PackageRepository<SpigotPackageId> {
	override suspend fun getAll(): Set<SpigotPackage> = api.getAll()

	override suspend fun getById(id: PackageId): Package<SpigotPackageId>? = runNulling404 {
		if (id is SpigotPackageId) {
			return@runNulling404 getByIdExact(id)
		}
		return@runNulling404 api.getById(id.numericId)
	}


	override suspend fun searchByName(name: String): Set<SpigotPackage> = api.searchByName(name)

	override suspend fun getPackageContents(id: PackageId): ResponseBody = api.getPackageContents(id.numericId)

	override suspend fun getByIdExact(id: SpigotPackageId): Package<SpigotPackageId>? = runNulling404 {
		api.getById(id.numericId)
	}
}

interface SpigetApi {
	@GET("resources?size=10000?fields=id,tag,author,description,category")
	suspend fun getAll(): Set<SpigotPackage>

	@GET("resources/{resource}")
	suspend fun getById(@Path("resource") id: Long): SpigotPackage

	@GET("search/resources/{query}?field=name")
	suspend fun searchByName(@Path("query") name: String): Set<SpigotPackage>

	@GET("resources/{resource}/download")
	suspend fun getPackageContents(@Path("resource") id: Long): ResponseBody
}
