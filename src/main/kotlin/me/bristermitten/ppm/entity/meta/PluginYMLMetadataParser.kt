package me.bristermitten.ppm.entity.meta

import org.bukkit.plugin.java.JavaPlugin
import org.yaml.snakeyaml.DumperOptions
import org.yaml.snakeyaml.LoaderOptions
import org.yaml.snakeyaml.Yaml
import org.yaml.snakeyaml.constructor.CustomClassLoaderConstructor
import org.yaml.snakeyaml.representer.Representer
import java.io.File
import java.nio.file.Path
import java.util.jar.JarFile

class PluginYMLMetadataParser(
	plugin: JavaPlugin
) {

	private val yaml = Yaml(
		CustomClassLoaderConstructor(LocalPackageMetadata::class.java, plugin.javaClass.classLoader, LoaderOptions()),
		Representer(DumperOptions()).apply {
			propertyUtils.isSkipMissingProperties = true
		})

	fun extractMetadata(pluginFile: Path): PluginYMLMetadata {
		val jar = JarFile(pluginFile.toFile())
		val pluginYML = jar.getJarEntry("plugin.yml")
			?: throw IllegalArgumentException("File $pluginFile does not contain plugin.yml")

		val yamlData = jar.getInputStream(pluginYML).reader().readText()
		return yaml.loadAs(yamlData, PluginYMLMetadata::class.java)
	}

}
