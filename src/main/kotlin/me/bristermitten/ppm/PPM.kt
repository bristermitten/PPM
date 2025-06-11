package me.bristermitten.ppm

import co.aikar.commands.PaperCommandManager
import me.bristermitten.ppm.command.PPMCommand
import me.bristermitten.ppm.entity.meta.PluginYMLMetadataExtractor
import me.bristermitten.ppm.entity.meta.PluginYMLMetadataParser
import me.bristermitten.ppm.inject.RepositoryFactory
import me.bristermitten.ppm.repository.GithubReleasesPackageRepository
import me.bristermitten.ppm.service.AggregateRepository
import me.bristermitten.ppm.service.DefaultPackageDownloader
import me.bristermitten.ppm.service.PluginPackageManager
import org.bukkit.plugin.java.JavaPlugin

class PPM : JavaPlugin() {
	override fun onEnable() {
		val pluginsDirectory = dataFolder.parentFile


		val spigetRepo = RepositoryFactory().createSpigetRepo()
		val githubRepo =
			GithubReleasesPackageRepository("EssentialsX", "Essentials", RepositoryFactory().createGithubRepo())
		val aggregateRepository = AggregateRepository(
			listOf(spigetRepo, githubRepo)
		)

		val parser = PluginYMLMetadataParser(this)
		val downloader = DefaultPackageDownloader(aggregateRepository, pluginsDirectory.toPath())
		val metadataExtractor = PluginYMLMetadataExtractor(parser, aggregateRepository)
		val packageManager = PluginPackageManager(downloader, metadataExtractor)


		val manager = PaperCommandManager(this)
		manager.enableUnstableAPI("help")


		val command = PPMCommand(aggregateRepository)
		manager.registerCommand(command)

	}
}
