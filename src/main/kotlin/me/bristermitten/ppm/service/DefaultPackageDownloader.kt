package me.bristermitten.ppm.service

import me.bristermitten.ppm.entity.Package
import me.bristermitten.ppm.entity.PackageId
import me.bristermitten.ppm.repository.AbstractPackageRepository
import java.nio.file.Files
import java.nio.file.Path
import java.util.*

class DefaultPackageDownloader<Id : PackageId>(
	private val repo: AbstractPackageRepository<Id>,
	private val packageDir: Path
) : PackageDownloader<Id> {

	override suspend fun download(toDownload: Package<Id>): Path {
		val response = repo.getPackageContents(toDownload.id)

		val fileName = UUID.randomUUID().toString()

		val file = packageDir.resolve(fileName)
		Files.write(file, response.bytes())
		return file
	}
}
