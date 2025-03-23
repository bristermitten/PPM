plugins {
	kotlin("jvm") version "2.1.20"
	id("com.gradleup.shadow") version ("9.0.0-beta11")
	id("xyz.jpenilla.run-paper") version "2.3.1"
	id("de.eldoria.plugin-yml.bukkit") version "0.7.1"
}


repositories {
	mavenCentral()
	mavenLocal()
	maven(("https://hub.spigotmc.org/nexus/content/repositories/snapshots/"))
	maven("https://oss.sonatype.org/content/groups/public/")
	maven("https://repo.aikar.co/content/groups/aikar/")
}

dependencies {
	compileOnly("org.spigotmc:spigot-api:1.21.4-R0.1-SNAPSHOT")
	implementation("org.jetbrains.kotlin:kotlin-stdlib")


	implementation("com.squareup.retrofit2:retrofit:2.11.0") {
		exclude(group = "com.squareup.okhttp3", module = "okhttp")
		exclude(group = "com.squareup.okio", module = "okio")
	}
	implementation("com.squareup.okhttp3:okhttp:4.9.2")
	implementation("com.squareup.retrofit2:converter-gson:2.11.0")
	implementation("org.apache.commons:commons-text:1.10.0")


	compileOnly("org.yaml:snakeyaml:2.0")

	implementation("co.aikar:acf-paper:0.5.1-SNAPSHOT")

	testImplementation("org.junit.jupiter:junit-jupiter-api:5.7.0")
}

bukkit {

//	name: PluginPackageManager
	version = project.properties["pluginVersion"].toString()
	main = "me.bristermitten.ppm.PPM"
	authors = listOf("BristerMitten")
	description = "A package manager for Minecraft Plugins"

}


tasks.withType(xyz.jpenilla.runtask.task.AbstractRun::class) {
	javaLauncher = javaToolchains.launcherFor {
		vendor = JvmVendorSpec.JETBRAINS
		languageVersion = JavaLanguageVersion.of(21)
	}
	jvmArgs("-XX:+AllowEnhancedClassRedefinition")
}


tasks {
	runServer {
		version = "1.21.4"
	}

	shadowJar {
		duplicatesStrategy = DuplicatesStrategy.EXCLUDE
		minimize()
		relocate("co.aikar.commands", "me.bristermitten.ppm.acf")
		relocate("co.aikar.locales", "me.bristermitten.ppm.locales")
	}

}