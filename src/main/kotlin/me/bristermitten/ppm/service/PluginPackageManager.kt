package me.bristermitten.ppm.service

import com.google.common.net.MediaType
import com.google.inject.Inject
import me.bristermitten.ppm.entity.Package
import me.bristermitten.ppm.entity.PackageId
import me.bristermitten.ppm.entity.meta.LocalMetadataExtractor
import org.bukkit.Bukkit
import java.nio.file.Files
import java.nio.file.Path
import java.util.zip.ZipFile
import kotlin.io.path.copyTo
import kotlin.io.path.deleteIfExists

class PluginPackageManager @Inject constructor(
	private val packageDownloader: PackageDownloader<PackageId>,
	private val metadataExtractor: LocalMetadataExtractor<PackageId>
) : PackageManager {
	override suspend fun installPackage(toDownload: Package<PackageId>) {
		val downloadedPackage = packageDownloader.download(toDownload)

		val contentType = Files.probeContentType(downloadedPackage)

		if (isZipFile(downloadedPackage)) {
			installPackageFromArchive(toDownload, downloadedPackage)
			return
		}
		val metadata = metadataExtractor.extractMetadata(downloadedPackage, this)

		val renamedFile = downloadedPackage.parent.resolve("${metadata.name}-${metadata.version.versionString}.jar")
		downloadedPackage.copyTo(renamedFile, true)
		downloadedPackage.deleteIfExists()


		val pm = Bukkit.getPluginManager()

		val plugin = pm.getPlugin(metadata.name) ?: pm.loadPlugin(renamedFile.toFile()) ?: return
		plugin.onLoad()
		pm.enablePlugin(plugin)
	}

	fun isZipFile(path: Path): Boolean {
		return Files.probeContentType(path) == MediaType.ZIP.toString() || path.fileName.toString().endsWith(".zip")
	}

	fun installPackageFromArchive(packageInfo: Package<PackageId>, archivePath: Path) {
		// unzip the archive into a temporary directory
		val tempDir = Files.createTempDirectory("ppm-${packageInfo.name}")
		ZipFile(archivePath.toFile()).use { zip ->
			zip.entries().asSequence().forEach { entry ->
				val entryPath = tempDir.resolve(entry.name)
				if (entry.isDirectory) {
					Files.createDirectories(entryPath)
				} else {
					Files.createDirectories(entryPath.parent)
					zip.getInputStream(entry).use { input ->
						Files.newOutputStream(entryPath).use { output ->
							input.copyTo(output)
						}
					}
				}
			}
		}

		println(tempDir)

	}
}
