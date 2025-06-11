package me.bristermitten.ppm.service

import me.bristermitten.ppm.entity.Package
import me.bristermitten.ppm.entity.PackageId
import java.io.File
import java.nio.file.Path

interface PackageDownloader<Id : PackageId>
{
    suspend fun download(toDownload: Package<Id>) : Path
}
