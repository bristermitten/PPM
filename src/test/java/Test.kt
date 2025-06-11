import com.google.inject.Guice
import com.google.inject.Injector
import dev.misfitlabs.kotlinguice4.getInstance
import kotlinx.coroutines.runBlocking
import me.bristermitten.ppm.inject.PPMModule
import me.bristermitten.ppm.repository.GithubReleasesApi
import me.bristermitten.ppm.repository.GithubReleasesPackageRepository
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

class BasicTest {

	val injector: Injector = Guice.createInjector(
		PPMModule()
	)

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
}
