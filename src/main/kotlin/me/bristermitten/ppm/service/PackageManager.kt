package me.bristermitten.ppm.service

import me.bristermitten.ppm.entity.Package
import me.bristermitten.ppm.entity.PackageId

interface PackageManager {
	suspend fun installPackage(toDownload: Package<PackageId>)
}
