import me.bristermitten.ppm.inject.RepositoryFactory
import me.bristermitten.ppm.repository.GithubReleasesPackageRepository
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

class BasicTest {

	@Test
	fun test() {
		val repo = GithubReleasesPackageRepository("EssentialsX", "essentials", RepositoryFactory().createGithubRepo())

		val packages = repo.getAll.execute().body()!!

		assertEquals(9, packages.size)

		val firstPackage = packages.first()
		val packageByID = repo.getById(firstPackage.id).execute().body()!!
		assertEquals(firstPackage, packageByID)

		val byName = (repo.searchByName("EssentialsX").execute().body())

		assertEquals(9, byName?.size)
	}
}
