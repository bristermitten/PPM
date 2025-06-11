package me.bristermitten.ppm.repository

import com.google.gson.annotations.SerializedName
import me.bristermitten.ppm.entity.Package
import me.bristermitten.ppm.entity.PackageId
import me.bristermitten.ppm.entity.meta.RemotePackageMetadata
import me.bristermitten.ppm.entity.parseVersion
import me.bristermitten.ppm.inject.RepositoryFactory
import me.bristermitten.ppm.util.constCall
import me.bristermitten.ppm.util.map
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.Path


/**
 * With GitHub, we treat 1 GitHub repo as a single package repository.
 * Each _asset_ in a release is treated as a package, and different releases are different versions of the same package.
 *
 * Therefore [getAll] will return all the assets from the latest release.
 */
class GithubReleasesPackageRepository(
	private val owner: String,
	private val repo: String,
	private val api: GithubReleasesApi = RepositoryFactory().createGithubRepo()
) : PackageRepository<GithubPackageId> {

	override val getAll: Call<out Set<Package<GithubPackageId>>>
		get() = api.getLatestRelease(owner, repo).map {
			getPackagesFromRelease(it)
		}

	override fun getById(id: PackageId): Call<out Package<GithubPackageId>?> {
		if (id !is GithubPackageId) {
			return constCall(null)
		}
		@Suppress("UNCHECKED_CAST")
		return getByIdExact(id) as Call<out Package<GithubPackageId>?>
	}

	override fun getByIdExact(id: GithubPackageId): Call<Package<GithubPackageId>?> {
		return api.getRelease(owner, repo, id.releaseID).map {
			getPackagesFromRelease(it).firstOrNull()
		}
	}

	/**
	 * When searching for name on github, we usually search the _assets_ rather than the releases.
	 */
	override fun searchByName(name: String): Call<out Set<Package<GithubPackageId>>> {
		return getAll.map {
			it.filter { asset -> asset.name.contains(name) }
				.toSet()
		}
	}


	private fun getPackagesFromRelease(release: GithubRelease): Set<Package<GithubPackageId>> {
		return release.assets
			.map {
				val id = GithubPackageId(release.id, it.id)
				GithubPackage(id, it.name, it.uploader?.login, it.name, release)
			}.toSet()
	}

	override suspend fun getPackageContents(id: GithubPackageId): ResponseBody {
		return api.getAssetContents(owner, repo, id.assetID)
	}
}

data class GithubPackage(
	/**
	 * The ID of the _asset_, not the release
	 */
	override val id: GithubPackageId,
	override val name: String,
	override val author: String?,
	override val description: String,
	val release: GithubRelease,
) : Package<GithubPackageId> {
	override val category: String? = null
	override val metadata: RemotePackageMetadata = RemotePackageMetadata(null, listOf(parseVersion(release.version)))
	override fun isValid(): Boolean {
		return true
	}
}

data class GithubPackageId(
	val releaseID: Long,
	val assetID: Long
) : PackageId {
	override val numericId: Long
		get() = assetID
}

interface GithubReleasesApi {
	@GET("repos/{owner}/{repo}/releases")
	fun getReleases(@Path("owner") owner: String, @Path("repo") repo: String): Call<List<GithubRelease>>

	@GET("repos/{owner}/{repo}/releases/{id}")
	fun getRelease(@Path("owner") owner: String, @Path("repo") repo: String, @Path("id") id: Long): Call<GithubRelease>

	@GET("repos/{owner}/{repo}/releases/latest")
	fun getLatestRelease(@Path("owner") owner: String, @Path("repo") repo: String): Call<GithubRelease>

	@GET("repos/{owner}/{repo}/releases/assets/{assetId}")
	fun getAsset(
		@Path("owner") owner: String,
		@Path("repo") repo: String,
		@Path("assetId") assetId: Long
	): Call<GithubAsset>

	@GET("repos/{owner}/{repo}/releases/assets/{assetId}")
	@Headers("Accept: application/octet-stream")
	suspend fun getAssetContents(
		@Path("owner") owner: String,
		@Path("repo") repo: String,
		@Path("assetId") assetId: Long
	): ResponseBody
}

data class GithubRelease(
	@SerializedName("tag_name") val version: String,
	val assets: List<GithubAsset>,
	val id: Long,
	val author: GitHubAuthor?,
	val name: String
)

data class GitHubAuthor(
	val login: String
)

data class GithubAsset(
	val id: Long,
	val name: String,
	val browser_download_url: String,
	val uploader: GitHubAuthor?
)