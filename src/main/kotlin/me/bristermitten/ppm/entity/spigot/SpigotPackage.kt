package me.bristermitten.ppm.entity.spigot

import com.google.gson.annotations.JsonAdapter
import com.google.gson.annotations.SerializedName
import com.google.gson.stream.JsonReader
import com.google.gson.stream.JsonWriter
import me.bristermitten.mittenlib.files.json.ExtraTypeAdapter
import me.bristermitten.ppm.entity.Package
import me.bristermitten.ppm.entity.PackageId
import me.bristermitten.ppm.entity.SpigotResourceVersion
import me.bristermitten.ppm.entity.meta.Rating
import me.bristermitten.ppm.entity.meta.RemotePackageMetadata
import java.lang.reflect.Type

data class SpigotPackage(
	override val id: SpigotPackageId = SpigotPackageId(-1),
	override val name: String = "",
	@SerializedName("author")
	private val spigotAuthor: SpigotAuthor = SpigotAuthor(),
	@SerializedName("tag")
	override val description: String = "",
	@SerializedName("category")
	val spigotCategory: SpigotCategory = SpigotCategory(),
	val rating: Rating = Rating(),
	val versions: List<SpigotResourceVersion> = emptyList()
) : Package<SpigotPackageId> {

	@Transient
	override val author: String = spigotAuthor.id.toString()

	@Transient
	override val category: String = spigotCategory.id.toString()

	override val metadata: RemotePackageMetadata = RemotePackageMetadata(rating, versions)

	data class SpigotAuthor(val id: Long = -1)

	data class SpigotCategory(val id: Long = -1)

	override fun isValid(): Boolean {
		return id.numericId != -1L && spigotAuthor.id != -1L && spigotCategory.id != -1L
	}

}


@JsonAdapter(SpigotPackageIdAdapter::class)
data class SpigotPackageId(
	override val numericId: Long = -1
) : PackageId

object SpigotPackageIdAdapter : ExtraTypeAdapter<SpigotPackageId>() {
	override fun type(): Type? {
		return SpigotPackageId::class.java
	}

	override fun write(
		out: JsonWriter,
		value: SpigotPackageId?
	) {
		if (value == null) {
			out.nullValue()
			return
		}
		out.value(value.numericId)
	}

	override fun read(reader: JsonReader): SpigotPackageId? {
		if (reader.peek() == com.google.gson.stream.JsonToken.NULL) {
			reader.nextNull()
			return null
		}
		val numericId = reader.nextLong()
		return SpigotPackageId(numericId)
	}

}
