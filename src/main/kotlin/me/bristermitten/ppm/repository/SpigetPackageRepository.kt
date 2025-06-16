package me.bristermitten.ppm.repository

import com.google.inject.Inject
import me.bristermitten.ppm.entity.Package
import me.bristermitten.ppm.entity.PackageId
import me.bristermitten.ppm.entity.spigot.SpigotPackage
import me.bristermitten.ppm.entity.spigot.SpigotPackageId
import me.bristermitten.ppm.search.SearchResult
import me.bristermitten.ppm.util.runNulling404
import me.xdrop.fuzzywuzzy.FuzzySearch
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


	@Suppress("UNCHECKED_CAST")
	override suspend fun searchByName(name: String): Set<SearchResult<Package<SpigotPackageId>>> {
		val packages = api.searchByName(name)
		return packages.map { pkg ->
			// Calculate score based on name similarity
			val nameScore = FuzzySearch.ratio(name.lowercase(), pkg.name.lowercase())

			// Spiget packages generally have lower priority than GitHub packages with repo name matches
			// so we cap the score at 80 to ensure GitHub repos with name matches are prioritized
			val cappedScore = minOf(80, nameScore)

			// Cast SpigotPackage to Package<SpigotPackageId>
			SearchResult(pkg as Package<SpigotPackageId>, cappedScore)
		}.toSet()
	}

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
