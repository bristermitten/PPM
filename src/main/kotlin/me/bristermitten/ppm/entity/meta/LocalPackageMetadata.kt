package me.bristermitten.ppm.entity.meta

import me.bristermitten.ppm.entity.Package
import me.bristermitten.ppm.entity.PackageId
import me.bristermitten.ppm.entity.Version

data class LocalPackageMetadata<Id : PackageId>(
        val dependencies: Set<Package<Id>>,
        val softDependencies: Set<Package<Id>>,
        val version: Version,
        val name: String
)


data class PluginYMLMetadata(
        var depend: Set<String> = emptySet(),
        var softDepend: Set<String> = emptySet(),
        var version: String = "",
        var name: String = ""
)
