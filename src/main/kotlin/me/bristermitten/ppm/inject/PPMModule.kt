package me.bristermitten.ppm.inject

import com.google.inject.Provides
import dev.misfitlabs.kotlinguice4.KotlinModule
import dev.misfitlabs.kotlinguice4.multibindings.KotlinMultibinder
import me.bristermitten.mittenlib.files.json.ExtraTypeAdapter
import me.bristermitten.ppm.PPM
import me.bristermitten.ppm.entity.PackageId
import me.bristermitten.ppm.entity.meta.LocalMetadataExtractor
import me.bristermitten.ppm.entity.meta.PluginYMLMetadataExtractor
import me.bristermitten.ppm.entity.spigot.SpigotPackageIdAdapter
import me.bristermitten.ppm.repository.AbstractPackageRepository
import me.bristermitten.ppm.repository.GithubReleasesApi
import me.bristermitten.ppm.repository.SpigetApi
import me.bristermitten.ppm.service.*
import org.bukkit.plugin.Plugin
import java.nio.file.Path

class PPMModule : KotlinModule() {


	override fun configure() {
		KotlinMultibinder.newSetBinder<ExtraTypeAdapter<*>>(kotlinBinder)
			.addBinding().toInstance(SpigotPackageIdAdapter)

		bind<PackageManager>().to<PluginPackageManager>()
		bind<PackageDownloader<PackageId>>().to<DefaultPackageDownloader<PackageId>>()

		bind<LocalMetadataExtractor<PackageId>>().to<PluginYMLMetadataExtractor<PackageId>>()
		bind<AbstractPackageRepository<PackageId>>().to<AggregateRepository>()
	}

	@Provides
	fun provideSpigetApi(apiFactory: APIFactory): SpigetApi {
		return apiFactory.createSpigetApi()
	}

	@Provides
	fun provideGithubApi(apiFactory: APIFactory): GithubReleasesApi {
		return apiFactory.createGithubApi()
	}

	@Provides
	@PackageDirectory
	fun providePackageDir(plugin: Plugin): Path {
		return plugin.dataFolder.parentFile.toPath()
	}
}