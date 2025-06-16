package me.bristermitten.ppm.search

/**
 * Represents a search result with a score indicating its relevance to the search query.
 * @param T The type of the item in the search result.
 * @property item The actual item in the search result.
 * @property score The score of the search result, higher is better (0-100).
 */
data class SearchResult<T>(
	val item: T,
	/**
	 * Score of the search result, higher is better (0-100)
	 */
	val score: Int,
) : Comparable<SearchResult<T>> {
	/**
	 * Compares this search result with another based on their scores.
	 * Higher scores are considered "greater than" lower scores.
	 */
	override fun compareTo(other: SearchResult<T>): Int {
		return this.score.compareTo(other.score)
	}
}
