package me.bristermitten.ppm

import com.google.inject.Injector
import dev.misfitlabs.kotlinguice4.getInstance
import kotlinx.coroutines.runBlocking
import me.bristermitten.mittenlib.MittenLib
import me.bristermitten.ppm.entity.PackageId
import me.bristermitten.ppm.inject.PPMModule
import me.bristermitten.ppm.repository.GithubReleasesApi
import me.bristermitten.ppm.repository.GithubReleasesPackageRepository
import me.bristermitten.ppm.repository.SpigotPackageRepository
import me.bristermitten.ppm.service.AggregateRepository
import org.bukkit.event.server.PluginEnableEvent
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach

import org.mockbukkit.mockbukkit.MockBukkit
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

class BasicTest {

	private lateinit var injector: Injector

	@BeforeEach
	fun setup() {
		MockBukkit.mock()
		val plugin = MockBukkit.createMockPlugin()

		injector = MittenLib.withDefaults(plugin)
			.addModule(PPMModule())
			.build()
	}

	@AfterEach
	fun tearDown() {
		MockBukkit.unmock()
	}

	@Test
	fun test() = runBlocking {
		val repo =
			GithubReleasesPackageRepository("EssentialsX", "essentials", injector.getInstance<GithubReleasesApi>())

		val packages = repo.getAll()

		assertEquals(9, packages.size)

		val firstPackage = packages.first()
		val packageByID = repo.getById(firstPackage.id)
		assertEquals(firstPackage, packageByID)

		val byName = repo.searchByName("EssentialsX")

		assertEquals(9, byName.size)
	}

	@Test
	fun testMultipleRepos() = runBlocking {
		val spigetRepo = injector.getInstance<SpigotPackageRepository>()
		val githubRepo =
			GithubReleasesPackageRepository("EssentialsX", "Essentials", injector.getInstance<GithubReleasesApi>())

		val aggregateRepository =
			injector.getInstance<AggregateRepository>()
				.addRepositories(spigetRepo, githubRepo)

		val byId = aggregateRepository.getById(PackageId.of(1421))
		assertNotNull(byId)

		aggregateRepository.installPackage(byId)

		@Suppress("removal", "DEPRECATION") // i dont care!
		MockBukkit.getMock()!!.pluginManager.assertEventFired(PluginEnableEvent::class.java) {
			it.plugin.name == "Message" // this is probably an unsustainable test
		}
	}
}
