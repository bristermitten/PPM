package me.bristermitten.ppm.inject

import me.bristermitten.ppm.repository.GithubReleasesApi
import me.bristermitten.ppm.repository.GithubReleasesPackageRepository
import me.bristermitten.ppm.repository.SpigetPackageRepository
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class RepositoryFactory
{

    private val spigetRetrofit by lazy {
        val factory = GsonConverterFactory.create()

        Retrofit.Builder()
                .baseUrl("https://api.spiget.org/v2/")
                .addConverterFactory(factory)
                .build()
    }

    private val githubRetrofit by lazy {
        val factory = GsonConverterFactory.create()

        Retrofit.Builder()
                .baseUrl("https://api.github.com/")
                .addConverterFactory(factory)
                .build()
    }

    fun createSpigetRepo(): SpigetPackageRepository
    {
        return spigetRetrofit
            .create(SpigetPackageRepository::class.java)
    }

    fun createGithubRepo(): GithubReleasesApi
    {
        return githubRetrofit
            .create(GithubReleasesApi::class.java)
    }
}
