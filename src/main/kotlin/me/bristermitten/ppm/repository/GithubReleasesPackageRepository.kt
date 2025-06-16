package me.bristermitten.ppm.repository

import com.google.gson.annotations.SerializedName
import me.bristermitten.ppm.entity.Package
import me.bristermitten.ppm.entity.PackageId
import me.bristermitten.ppm.entity.meta.RemotePackageMetadata
import me.bristermitten.ppm.entity.parseVersion
import me.bristermitten.ppm.search.SearchResult
import me.bristermitten.ppm.util.runNulling404
import me.xdrop.fuzzywuzzy.FuzzySearch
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
	private val api: GithubReleasesApi
) : PackageRepository<GithubPackageId> {

	override suspend fun getAll(): Set<Package<GithubPackageId>> =
		getPackagesFromRelease(api.getLatestRelease(owner, repo))

	override suspend fun getById(id: PackageId): Package<GithubPackageId>? {
		if (id !is GithubPackageId) {
			return null
		}
		@Suppress("UNCHECKED_CAST")
		return getByIdExact(id)
	}

	override suspend fun getByIdExact(id: GithubPackageId): Package<GithubPackageId>? = runNulling404 {
		getPackagesFromRelease(api.getRelease(owner, repo, id.releaseID)).firstOrNull()
	}

	/**
	 * When searching for name on github, we usually search the _assets_ rather than the releases.
	 * We prioritise matches in the repository name over matches in asset names.
	 */
	override suspend fun searchByName(name: String): Set<SearchResult<Package<GithubPackageId>>> {
		val allPackages = getAll()
		val results = mutableSetOf<SearchResult<Package<GithubPackageId>>>()

		// Check for repo name match - highest priority (score 80-100)
		val repoNameToCheck = "$owner/$repo"
		val repoScore = FuzzySearch.extractOne(
			name.lowercase(), listOf(
				repoNameToCheck.lowercase(),
				owner.lowercase(), repo.lowercase()
			)
		)
			.score

		// For each package, calculate a score based on both repo name and asset name
		allPackages.forEach { pkg ->
			// Calculate asset name score (0-70)
			val assetNameScore = FuzzySearch.ratio(name.lowercase(), pkg.name.lowercase())

			// Final score combines repo match and asset match, with repo match weighted more heavily
			val finalScore = if (repoScore > 80) {
				// If repo name is a good match, boost the score
				minOf(100, assetNameScore + ((repoScore - 80) * 2))
			} else {
				// Otherwise, just use the asset name score
				assetNameScore
			}

			// Only include results with a minimum score
			if (finalScore > 40) {
				results.add(SearchResult(pkg, finalScore))
			}
		}

		return results
	}


	private fun getPackagesFromRelease(release: GithubRelease): Set<Package<GithubPackageId>> {
		return release.assets
			.map {
				val id = GithubPackageId(release.id, it.id)
				GithubPackage(id, it.name, it.uploader?.login, it.name, release)
			}.toSet()
	}

	override suspend fun getPackageContents(id: PackageId): ResponseBody? {
		if (id !is GithubPackageId) {
			return null
		}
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
	suspend fun getReleases(@Path("owner") owner: String, @Path("repo") repo: String): List<GithubRelease>

	@GET("repos/{owner}/{repo}/releases/{id}")
	suspend fun getRelease(
		@Path("owner") owner: String,
		@Path("repo") repo: String,
		@Path("id") id: Long
	): GithubRelease

	@GET("repos/{owner}/{repo}/releases/latest")
	suspend fun getLatestRelease(@Path("owner") owner: String, @Path("repo") repo: String): GithubRelease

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
