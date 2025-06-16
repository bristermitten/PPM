package me.bristermitten.ppm.command

import co.aikar.commands.BaseCommand
import co.aikar.commands.annotation.CommandAlias
import co.aikar.commands.annotation.Default
import co.aikar.commands.annotation.Description
import co.aikar.commands.annotation.Subcommand
import kotlinx.coroutines.runBlocking
import me.bristermitten.ppm.entity.PackageId
import me.bristermitten.ppm.service.AggregateRepository
import me.bristermitten.ppm.util.distanceTo
import org.bukkit.ChatColor
import org.bukkit.command.CommandSender

@CommandAlias("ppm")
class PPMCommand(
	private val repository: AggregateRepository
) : BaseCommand() {
	@Default
	fun default() {
		@Suppress("DEPRECATION")
		showCommandHelp()
	}

	@Subcommand("search|s")
	@Description("Search for plugins by name")
	fun search(sender: CommandSender, packageName: String) = runBlocking {
		val found = repository.searchByName(packageName)
		if (found.isEmpty()) {
			sender.sendMessage("${ChatColor.RED}No packages found with name $packageName")
			return@runBlocking
		}

		// Sort by score (descending) and then display
		found.sortedByDescending { it.score }.forEach { result ->
			val pkg = result.item
			sender.sendMessage("${ChatColor.GREEN}${pkg.id}. ${pkg.name} - ${pkg.description} (Score: ${result.score})")
		}
	}

	@Subcommand("searchinstall|si")
	@Description("Search for plugins by name, and install the first matching one")
	fun install(sender: CommandSender, packageName: String) = runBlocking {
		val found = repository.searchByName(packageName)
		// Get the highest scored result
		val first = found.maxByOrNull { it.score }
		if (first == null) {
			sender.sendMessage("${ChatColor.RED}No package found with name $packageName")
			return@runBlocking
		}

		val pkg = first.item
		sender.sendMessage("${ChatColor.GREEN}Installing ${pkg.name}...")
		runBlocking {
			repository.installPackage(pkg)
			sender.sendMessage("${ChatColor.GREEN}Done!")
		}
	}

	@Subcommand("install|i")
	@Description("Install a package by its numerical id")
	fun install(sender: CommandSender, packageId: PackageId) = runBlocking {
		sender.sendMessage("${ChatColor.YELLOW}Installing package with ID $packageId...")
		val found = repository.getById(packageId)
		if (found == null) {
			sender.sendMessage("${ChatColor.RED}No package found with ID $packageId")
			return@runBlocking
		}

		sender.sendMessage("${ChatColor.GREEN}Installing ${found.name}...")
		runBlocking {
			repository.installPackage(found)
			sender.sendMessage("${ChatColor.GREEN}Done!")
		}
	}
}
