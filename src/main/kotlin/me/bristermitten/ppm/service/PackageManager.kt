package me.bristermitten.ppm.service

import me.bristermitten.ppm.entity.Package
import me.bristermitten.ppm.entity.PackageId

interface PackageManager<Id : PackageId> {
	suspend fun installPackage(toDownload: Package<Id>)
}
