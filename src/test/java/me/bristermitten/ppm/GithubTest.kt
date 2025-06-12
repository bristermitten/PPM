package me.bristermitten.ppm

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.runBlocking
import me.bristermitten.ppm.repository.GithubRelease
import me.bristermitten.ppm.repository.GithubReleasesApi
import me.bristermitten.ppm.repository.GithubReleasesPackageRepository
import mockwebserver3.Dispatcher
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import mockwebserver3.RecordedRequest
import mockwebserver3.junit5.internal.MockWebServerExtension
import okhttp3.ExperimentalOkHttpApi
import okio.Buffer
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.extension.ExtendWith
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.create
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull


@ExtendWith(MockWebServerExtension::class)
@ExperimentalOkHttpApi
class GithubTest(private val mockWebServer: MockWebServer) {

	private val essentialsXReleasesJson =
		javaClass.classLoader.getResource("http-responses/essentialsx-releases.json")!!.readText()

	private val essentialsXLatestReleaseJson =
		javaClass.classLoader.getResource("http-responses/essentialsx-latest-release.json")!!.readText()

	private val essentialsXLatestReleaseContents =
		javaClass.classLoader.getResource("http-responses/essentialsx-latest-release-asset.jar")!!.readBytes()

	@BeforeEach
	fun setup() {
		mockWebServer.dispatcher = object : Dispatcher() {
			override fun dispatch(request: RecordedRequest): MockResponse {
				@Suppress("KotlinConstantConditions")
				when (val path = request.path ?: "/") {
					"/repos/EssentialsX/essentials/releases" -> {
						return MockResponse.Builder().body(essentialsXReleasesJson).build()
					}

					"/repos/EssentialsX/essentials/releases/latest" -> {
						return MockResponse.Builder().body(essentialsXLatestReleaseJson).build()
					}

					path if path.matches(Regex("/repos/EssentialsX/essentials/releases/assets/\\d+")) -> {
						if (request.headers["Accept"] == "application/octet-stream") {
							return MockResponse.Builder()
								.body(Buffer().write(essentialsXLatestReleaseContents))
								.addHeader("Content-Type", "application/zip")
								.build()
						}
						return MockResponse.Builder().body("").code(200).build();
					}

					path if path.matches(Regex("/repos/EssentialsX/essentials/releases/\\d+")) -> {
						val releaseId = path.split("/").last()
						@Suppress("UNCHECKED_CAST") val releases: List<GithubRelease> = Gson().fromJson(
							essentialsXReleasesJson,
							TypeToken.getParameterized(List::class.java, GithubRelease::class.java)
						) as List<GithubRelease>

						val release = releases.find { it.id == releaseId.toLong() }!!

						return MockResponse.Builder().body(Gson().toJson(release)).build()
					}


					else -> return MockResponse.Builder().body("").code(200).build();
				}
			}

		}
		mockWebServer.start()
	}

	@AfterEach
	fun teardown() {
		mockWebServer.shutdown()
	}

	@Test
	fun test() = runBlocking {
		val retrofit =
			Retrofit.Builder().addConverterFactory(GsonConverterFactory.create()).baseUrl(mockWebServer.url("")).build()


		val api = retrofit.create<GithubReleasesApi>()


		val packageRepo = GithubReleasesPackageRepository("EssentialsX", "essentials", api)
		val packages = packageRepo.getAll()
		assertEquals(9, packages.size)


		val body = packageRepo.getPackageContents(packages.first().id)
		assertNotNull(body)
		assertEquals("application/zip", body.contentType()?.toString())

	}
}