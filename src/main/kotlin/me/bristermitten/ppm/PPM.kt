package me.bristermitten.ppm

import co.aikar.commands.InvalidCommandArgument
import co.aikar.commands.MessageKeys
import co.aikar.commands.PaperCommandManager
import dev.misfitlabs.kotlinguice4.getInstance
import me.bristermitten.mittenlib.MittenLib
import me.bristermitten.ppm.command.PPMCommand
import me.bristermitten.ppm.entity.PackageId
import me.bristermitten.ppm.entity.meta.PluginYMLMetadataExtractor
import me.bristermitten.ppm.entity.meta.PluginYMLMetadataParser
import me.bristermitten.ppm.inject.PPMModule
import me.bristermitten.ppm.repository.GithubReleasesApi
import me.bristermitten.ppm.repository.GithubReleasesPackageRepository
import me.bristermitten.ppm.repository.SpigotPackageRepository
import me.bristermitten.ppm.service.AggregateRepository
import me.bristermitten.ppm.service.DefaultPackageDownloader
import me.bristermitten.ppm.service.PluginPackageManager
import org.bukkit.plugin.java.JavaPlugin

class PPM : JavaPlugin() {
	override fun onEnable() {

		val injector = MittenLib.withDefaults(this)
			.addModule(PPMModule())
			.build()


		val pluginsDirectory = dataFolder.parentFile


		val spigetRepo = injector.getInstance<SpigotPackageRepository>()
		val githubRepo =
			GithubReleasesPackageRepository("EssentialsX", "Essentials", injector.getInstance<GithubReleasesApi>())
		val aggregateRepository = injector.getInstance<AggregateRepository>()

		val parser = PluginYMLMetadataParser(this)
		val downloader = DefaultPackageDownloader(aggregateRepository, pluginsDirectory.toPath())
		val metadataExtractor = PluginYMLMetadataExtractor(parser, aggregateRepository)


		aggregateRepository.addRepository(spigetRepo)
		aggregateRepository.addRepository(githubRepo)

		val manager = PaperCommandManager(this)
		manager.enableUnstableAPI("help")


		val command = PPMCommand(aggregateRepository)
		manager.commandContexts.registerContext(
			PackageId::class.java,
			{ c ->
				val number: String = c.popFirstArg()
				val asLong = number.toLongOrNull()
				if (asLong == null) {
					throw InvalidCommandArgument(MessageKeys.MUST_BE_A_NUMBER, *arrayOf<String?>("{num}", number))
				}
				PackageId.of(asLong)
			})
		manager.registerCommand(command)

	}
}
