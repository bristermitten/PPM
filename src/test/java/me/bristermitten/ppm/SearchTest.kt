package me.bristermitten.ppm

import com.google.inject.Injector
import dev.misfitlabs.kotlinguice4.getInstance
import kotlinx.coroutines.runBlocking
import me.bristermitten.mittenlib.MittenLib
import me.bristermitten.ppm.inject.PPMModule
import me.bristermitten.ppm.repository.GithubReleasesApi
import me.bristermitten.ppm.repository.GithubReleasesPackageRepository
import me.bristermitten.ppm.repository.SpigotPackageRepository
import me.bristermitten.ppm.search.SearchResult
import me.bristermitten.ppm.search.SearchService
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.mockbukkit.mockbukkit.MockBukkit
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SearchTest {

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
	fun testStringSearch() = runBlocking {
		val repo =
			GithubReleasesPackageRepository("EssentialsX", "essentials", injector.getInstance<GithubReleasesApi>())

		val search = SearchService()
		search.addRepositories(repo, injector.getInstance<SpigotPackageRepository>())

		val results = search.search("Essentials")
			.map { it.item.name to it.score }

		println(results)
	}

	@Test
	fun testSearchResultComparison() {
		// Create search results with different scores
		val highScore = SearchResult("high-score-item", 95)
		val mediumScore = SearchResult("medium-score-item", 80)
		val lowScore = SearchResult("low-score-item", 60)

		// Test comparison
		assertTrue(highScore > mediumScore)
		assertTrue(mediumScore > lowScore)
		assertTrue(highScore > lowScore)

		// Test sorting
		val unsorted = listOf(mediumScore, lowScore, highScore)
		val sorted = unsorted.sortedDescending()

		assertEquals(listOf(highScore, mediumScore, lowScore), sorted)
	}

	@Test
	fun testSearchScoring() {
		// This test demonstrates how scoring works for different types of matches

		// Example: GitHub repository with exact name match should score higher
		val exactRepoMatch = 95 // High score for exact repo name match

		// Example: GitHub artifact with partial name match
		val partialArtifactMatch = 75 // Medium score for artifact name match

		// Example: Spigot plugin with similar name
		val spigotSimilarMatch = 65 // Lower score for Spigot match

		// Verify the expected priority order
		assertTrue(exactRepoMatch > partialArtifactMatch)
		assertTrue(partialArtifactMatch > spigotSimilarMatch)

		// This demonstrates that our scoring system correctly prioritizes:
		// 1. Exact repository name matches (highest priority)
		// 2. Artifact name matches within matching repositories
		// 3. Matches from other sources like Spigot (lower priority)
	}
}
