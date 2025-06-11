package me.bristermitten.ppm.inject

import com.google.inject.Provides
import dev.misfitlabs.kotlinguice4.KotlinModule
import dev.misfitlabs.kotlinguice4.multibindings.KotlinMultibinder
import me.bristermitten.mittenlib.files.json.ExtraTypeAdapter
import me.bristermitten.ppm.entity.spigot.SpigotPackageIdAdapter
import me.bristermitten.ppm.repository.GithubReleasesApi
import me.bristermitten.ppm.repository.SpigetApi

class PPMModule : KotlinModule() {


	override fun configure() {
		KotlinMultibinder.newSetBinder<ExtraTypeAdapter<*>>(kotlinBinder)
			.addBinding().toInstance(SpigotPackageIdAdapter)
	}

	@Provides
	fun provideSpigetApi(apiFactory: APIFactory): SpigetApi {
		return apiFactory.createSpigetApi()
	}

	@Provides
	fun provideGithubApi(apiFactory: APIFactory): GithubReleasesApi {
		return apiFactory.createGithubApi()
	}
}