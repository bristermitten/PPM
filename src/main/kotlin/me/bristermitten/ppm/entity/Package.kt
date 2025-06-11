package me.bristermitten.ppm.entity

import me.bristermitten.ppm.entity.meta.RemotePackageMetadata

interface Package<Id : PackageId> {
	val id: Id
	val name: String
	val author: String?
	val description: String
	val category: String?

	val metadata: RemotePackageMetadata

	fun isValid(): Boolean
}

interface PackageId {
	val numericId: Long
}