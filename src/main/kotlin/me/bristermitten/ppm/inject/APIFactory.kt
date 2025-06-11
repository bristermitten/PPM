package me.bristermitten.ppm.inject

import com.google.gson.Gson
import com.google.inject.Inject
import com.google.inject.Provides
import me.bristermitten.ppm.repository.GithubReleasesApi
import me.bristermitten.ppm.repository.SpigetApi
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class APIFactory @Inject constructor(private val gson: Gson) {

	private val spigetRetrofit by lazy {
		val factory = GsonConverterFactory.create()

		Retrofit.Builder()
			.baseUrl("https://api.spiget.org/v2/")
			.addConverterFactory(factory)
			.build()
	}

	private val githubRetrofit by lazy {
		val factory = GsonConverterFactory.create(gson)


		Retrofit.Builder()
			.baseUrl("https://api.github.com/")
			.addConverterFactory(factory)
			.build()
	}

	fun createSpigetApi(): SpigetApi {
		return spigetRetrofit
			.create(SpigetApi::class.java)
	}

	fun createGithubApi(): GithubReleasesApi {
		return githubRetrofit
			.create(GithubReleasesApi::class.java)
	}
}
