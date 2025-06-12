package me.bristermitten.ppm.entity

import me.bristermitten.ppm.entity.meta.RemotePackageMetadata

interface Package<out Id : PackageId> {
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

	companion object {
		private data class DefaultPackageId(override val numericId: Long) : PackageId

		fun of(id: Long): PackageId {
			return DefaultPackageId(id)
		}
	}
}