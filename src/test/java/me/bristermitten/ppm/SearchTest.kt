package me.bristermitten.ppm

import me.xdrop.fuzzywuzzy.FuzzySearch
import kotlin.test.Test

class SearchTest {
	@Test
	fun testStringSearch() {
		val queries = listOf("pEssentials", "EssentialsX-2.21.0");

		println(FuzzySearch.extractAll("Essentials", queries))
	}
}