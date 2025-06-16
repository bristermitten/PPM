plugins {
	kotlin("jvm") version "2.1.21"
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
	maven("https://repo.bristermitten.me/public/")
	maven("https://repo.papermc.io/repository/maven-public")
}

dependencies {
	compileOnly("org.spigotmc:spigot-api:1.21.4-R0.1-SNAPSHOT")
	implementation("org.jetbrains.kotlin:kotlin-stdlib")
	implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.9.0")

	//mittenlib
	implementation("me.bristermitten:mittenlib-core:4.2.3-SNAPSHOT")
	implementation("me.bristermitten:mittenlib-commands:4.2.3-SNAPSHOT")
	implementation("dev.misfitlabs.kotlinguice4:kotlin-guice:3.0.0") {
		exclude(group = "com.google.inject", module = "guice")
	}


	implementation("com.squareup.retrofit2:retrofit:3.0.0")
	implementation("com.squareup.retrofit2:converter-gson:3.0.0")
	implementation(platform("com.squareup.okhttp3:okhttp-bom:4.12.0"))
	implementation("com.squareup.okhttp3:okhttp")
	implementation("org.apache.commons:commons-text:1.10.0")
	implementation("me.xdrop:fuzzywuzzy:1.4.0")

	implementation("ch.qos.logback:logback-classic:1.5.18")


	compileOnly("org.yaml:snakeyaml:2.0")

	implementation("co.aikar:acf-paper:0.5.1-SNAPSHOT")

	testImplementation("com.squareup.retrofit2:retrofit-mock:3.0.0")
	testImplementation("com.squareup.okhttp3:mockwebserver:5.0.0-alpha.14")
	testImplementation("com.squareup.okhttp3:mockwebserver3-junit5:5.0.0-alpha.14")

	testImplementation(kotlin("test"))
	testImplementation(kotlin("test-junit5"))
	testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-debug:1.4.0")
	testImplementation("org.mockbukkit.mockbukkit:mockbukkit-v1.21:4.0.0")
}

bukkit {

//	name: PluginPackageManager
	version = project.properties["pluginVersion"].toString()
	main = "me.bristermitten.ppm.PPM"
	authors = listOf("BristerMitten")
	description = "A package manager for Minecraft Plugins"
	apiVersion = "1.21"
}


tasks.withType(xyz.jpenilla.runtask.task.AbstractRun::class) {
	javaLauncher = javaToolchains.launcherFor {
		vendor = JvmVendorSpec.JETBRAINS
		languageVersion = JavaLanguageVersion.of(21)
	}
	jvmArgs("-XX:+AllowEnhancedClassRedefinition -ea")
	systemProperties["kotlinx.coroutines.debug"] = "on"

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

	test {
		useJUnitPlatform()
	}
}
kotlin.compilerOptions.freeCompilerArgs.add("-Xwhen-guards")