package me.bristermitten.ppm.command

import co.aikar.commands.BaseCommand
import co.aikar.commands.annotation.CommandAlias
import co.aikar.commands.annotation.Default
import co.aikar.commands.annotation.Description
import co.aikar.commands.annotation.Subcommand
import me.bristermitten.ppm.service.AggregateRepository
import me.bristermitten.ppm.util.distanceTo
import org.bukkit.ChatColor
import org.bukkit.command.CommandSender

@CommandAlias("ppm")
class PPMCommand(
	private val packageManager: AggregateRepository
) : BaseCommand() {
	@Default
	fun default() {
		@Suppress("DEPRECATION")
		showCommandHelp()
	}

	@Subcommand("search|s")
	@Description("Search for plugins by name")
	fun search(sender: CommandSender, packageName: String) {
		val found = packageManager.searchByName(packageName).execute().body()
		if (found == null) {
			sender.sendMessage("${ChatColor.RED}No packages found with name $packageName")
			return
		}

		found.sortedBy {
			it.name.distanceTo(packageName)
		}.forEach {
			sender.sendMessage("${ChatColor.GREEN}${it.id}. ${it.name} - ${it.description}")
		}
	}

	@Subcommand("searchinstall|si")
	@Description("Search for plugins by name, and install the first matching one")
	fun install(sender: CommandSender, packageName: String) {
//		val found = packageManager.searchByName(packageName).execute().body()
//		val first = found?.minByOrNull {
//			it.name.distanceTo(packageName)
//		}
//		if (first == null) {
//			sender.sendMessage("${ChatColor.RED}No package found with name $packageName")
//			return
//		}
//
//		sender.sendMessage("${ChatColor.GREEN}Installing $packageName...")
//		packageManager.installPackage(first)
//		sender.sendMessage("${ChatColor.GREEN}Done!")
	}

	@Subcommand("install|i")
	@Description("Install a package by its numerical id")
	fun install(sender: CommandSender, packageId: Long) {
//		val found = packageManager.getById(packageId).execute().body()
//		if (found == null) {
//			sender.sendMessage("${ChatColor.RED}No package found with ID $packageId")
//			return
//		}
//
//		sender.sendMessage("${ChatColor.GREEN}Installing ${found.name}...")
//		packageManager.installPackage(found)
//		sender.sendMessage("${ChatColor.GREEN}Done!")
	}
}
