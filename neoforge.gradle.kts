// Build script for the NeoForge projects (`26.x-neoforge`). The Fabric projects use build.gradle.kts; the two mirror
// each other where they can, so change both.
plugins {
    id("net.neoforged.moddev")
    id("me.modmuss50.mod-publish-plugin")
}

// The Minecraft version's section of stonecutter.properties.toml ("26.3" for "26.3-neoforge") holds both loaders' values.
val minecraft = sc.current.project.removeSuffix("-neoforge")
sc.properties.tags(minecraft)
fun prop(name: String): String = sc.properties[name]
fun propOrNull(name: String): String? = sc.properties.getOrNull(name)

version = "${prop("mod.version")}+${sc.current.version}-neoforge"
base.archivesName = prop("mod.id")

val requiredJava = JavaVersion.VERSION_25

// Mixins that exist only in some versions, from the [mixins] table in stonecutter.properties.toml
val versionedMixins: Map<String, Boolean> = sc.properties.raw("mixins").asMap()
    .map { (name, keptIn) -> name to !sc.eval(sc.current.version, keptIn.toString()) }.toMap()
val excludedMixins = versionedMixins.filterValues { it }.keys
versionedMixins.forEach { (name, dropped) -> sc.files.disable(dropped, "com/github/kdgaming0/scaleme/mixin/$name.java") }
// The Fabric side of the loader layer
sc.files.disable(true, "com/github/kdgaming0/scaleme/platform/fabric/")
sc.files.disable(true, "com/github/kdgaming0/scaleme/testmod/platform/fabric/")

val compatibleVersions: List<String> = sc.properties.rawOrNull("mod", "mc_releases")
    ?.asList().orEmpty().map { it.toString() }

val testmod: SourceSet = sourceSets.create("testmod") {
    compileClasspath += sourceSets.main.get().compileClasspath + sourceSets.main.get().output
    runtimeClasspath += sourceSets.main.get().runtimeClasspath + sourceSets.main.get().output
}
val testInstanceDir = "runs/test/${sc.current.project}"

repositories {
    mavenCentral()

    fun strictMaven(url: String, alias: String, vararg groups: String) = exclusiveContent {
        forRepository {
            maven(url) {
                name = alias
            }
        }
        filter {
            groups.forEach(::includeGroup)
        }
    }

    strictMaven("https://api.modrinth.com/maven", "Modrinth", "maven.modrinth")
    strictMaven("https://maven.daqem.com/releases", "DAQEM Studios Maven", "com.daqem.uilib")
    strictMaven("https://pkgs.dev.azure.com/djtheredstoner/DevAuth/_packaging/public/maven/v1", "DevAuth", "me.djtheredstoner")
    strictMaven("https://repo.hypixel.net/repository/Hypixel/", "Hypixel", "net.hypixel")
}

neoForge {
    version = prop("deps.neoforge")

    mods {
        register("scaleme") { sourceSet(sourceSets.main.get()) }
        register("scaleme_testmod") { sourceSet(testmod) }
    }

    runs {
        configureEach {
            jvmArgument("-Dmixin.debug.export=true")
        }
        register("client") {
            client()
            gameDirectory = rootProject.file("run/neoforge")
            loadedMods = listOf(mods["scaleme"])
        }
        register("testWorld") {
            client()
            sourceSet = testmod
            gameDirectory = rootProject.file(testInstanceDir)
            loadedMods = listOf(mods["scaleme"], mods["scaleme_testmod"])
            findProperty("smoke")?.let { systemProperty("scaleme.test.smoke", "true") }
            providers.gradleProperty("group").orNull?.let { systemProperty("scaleme.test.group", it.toString()) }
            findProperty("scene")?.let { systemProperty("scaleme.test.scene", it.toString()) }
            val (width, height) = (findProperty("window")?.toString() ?: "1920x1080").split("x")
            programArguments.addAll("--width", width, "--height", height)
        }
        register("profileWorld") {
            client()
            sourceSet = testmod
            gameDirectory = rootProject.file(testInstanceDir)
            loadedMods = listOf(mods["scaleme"], mods["scaleme_testmod"])
            systemProperty("scaleme.test.profile", "true")
        }
    }
}
neoForge.addModdingDependenciesTo(testmod)

dependencies {
    implementation("com.daqem.uilib:uilib-neoforge:${prop("deps.uilib_version")}") {
        exclude(group = "dev.architectury")
    }

    implementation("maven.modrinth:midnightlib:${prop("deps.midnightlib_neoforge")}")
    jarJar("maven.modrinth:midnightlib:${prop("deps.midnightlib_neoforge")}")

    // Hypixel's own Mod API library; Minecraft already ships the Netty it needs
    implementation("net.hypixel:mod-api:${prop("deps.hypixel_mod_api")}") { isTransitive = false }
    jarJar("net.hypixel:mod-api:${prop("deps.hypixel_mod_api")}") { isTransitive = false }

    runtimeOnly("me.djtheredstoner:DevAuth-neoforge:${prop("deps.devauth_version")}")
}

java {
    withSourcesJar()
    targetCompatibility = requiredJava
    sourceCompatibility = requiredJava

    toolchain {
        vendor = JvmVendorSpec.ADOPTIUM
        languageVersion = JavaLanguageVersion.of(requiredJava.majorVersion)
    }
}

tasks {
    processResources {
        exclude("fabric.mod.json", "scaleme.fabric.mixins.json")

        // "~26.3" on Fabric; NeoForge takes a Maven range, so allow every 26.3.x
        val minor = minecraft.substringAfterLast('.').toInt()
        val props = mapOf(
            "name" to prop("mod.name"),
            "version" to prop("mod.version"),
            "minecraft" to "[$minecraft,${minecraft.substringBeforeLast('.')}.${minor + 1})",
            "neoforge" to prop("deps.neoforge"),
            "midnightlib" to prop("deps.midnightlib_neoforge").substringBefore('+'),
            "uilib" to prop("deps.uilib_version"),
        )
        inputs.properties(props)
        filesMatching("META-INF/neoforge.mods.toml") { expand(props) }

        // Same as build.gradle.kts
        val mixinLevel = "JAVA_${requiredJava.majorVersion}"
        inputs.property("mixin_level", mixinLevel)
        inputs.property("excluded_mixins", excludedMixins.joinToString(","))
        doLast {
            destinationDir.listFiles { file -> file.name.endsWith(".mixins.json") }?.forEach { file ->
                @Suppress("UNCHECKED_CAST")
                val json = groovy.json.JsonSlurper().parse(file) as MutableMap<String, Any?>
                for (side in listOf("mixins", "client", "server")) (json[side] as? MutableList<*>)?.removeAll(excludedMixins)
                json["compatibilityLevel"] = mixinLevel
                file.writeText(groovy.json.JsonOutput.prettyPrint(groovy.json.JsonOutput.toJson(json)))
            }
        }
    }

    named<ProcessResources>("processTestmodResources") { exclude("fabric.mod.json") }

    jar {
        from(rootProject.file("LICENSE")) {
            rename { fileName -> "${fileName}_${prop("mod.id")}" }
        }
    }

    named("build") { dependsOn(testmod.classesTaskName) }

    // Same as build.gradle.kts: each session starts from default settings, without the first-launch screens.
    matching { it.name == "runTestWorld" || it.name == "runProfileWorld" }.configureEach {
        doFirst {
            val instance = rootProject.file(testInstanceDir)
            instance.resolve("config/scaleme.json").delete()
            instance.resolve("config/scaleme/settings.json").delete()
            findProperty("legacyConfig")?.let { rootProject.file(it.toString()).copyTo(instance.resolve("config/scaleme.json")) }
            instance.resolve("options.txt").takeUnless(File::exists)?.run {
                parentFile.mkdirs()
                writeText("onboardAccessibility:false\nskipMultiplayerWarning:true\npauseOnLostFocus:false\ntutorialStep:none\n")
            }
        }
    }

    register<Copy>("buildAndCollect") {
        group = "build"
        from(jar.map { it.archiveFile }, named<Jar>("sourcesJar").map { it.archiveFile })
        into(rootProject.layout.buildDirectory.file("libs/${prop("mod.version")}"))
        dependsOn("build")
    }
}

if (sc.current.version in compatibleVersions) {
    val changelogFile = rootProject.file("CHANGELOG.md")
    val releaseSectionRegex = Regex("""(?ms)^#{1,2}\s+(?:Update\s+)?\d[^\n]*.*?(?=^#{1,2}\s+(?:Update\s+)?\d|\z)""")

    val publishChangelog = changelogFile.takeIf(File::exists)
        ?.readText()
        ?.let { releaseSectionRegex.find(it)?.value?.trim() }
        ?.takeIf(String::isNotBlank)
        ?: "No changelog provided."

    publishMods {
        file.set(tasks.jar.flatMap { it.archiveFile })
        additionalFiles.from(tasks.named<Jar>("sourcesJar").flatMap { it.archiveFile })

        displayName.set("${prop("mod.name")} v${prop("mod.version")} for mc${sc.current.version} (NeoForge)")
        version.set("v${prop("mod.version")}-mc${sc.current.version}-neoforge")
        changelog.set(publishChangelog)
        val modVersion = prop("mod.version")
        type.set(when {
            "alpha" in modVersion -> ALPHA
            "beta" in modVersion -> BETA
            else -> STABLE
        })
        modLoaders.add("neoforge")

        dryRun.set(listOf("MODRINTH_TOKEN", "CURSEFORGE_TOKEN").any { providers.environmentVariable(it).orNull == null })

        val modrinthId = providers.gradleProperty("publish.modrinth").orNull
        if (!modrinthId.isNullOrEmpty()) {
            modrinth {
                projectId.set(modrinthId)
                accessToken.set(providers.environmentVariable("MODRINTH_TOKEN"))
                minecraftVersions.addAll(compatibleVersions)
                requires { slug = "AOEDs9Al" } // UI Lib
                embeds   { slug = "codAaoxh" } // MidnightLib
            }
        }

        val curseforgeId = providers.gradleProperty("publish.curseforge").orNull
        if (!curseforgeId.isNullOrEmpty()) {
            curseforge {
                projectId.set(curseforgeId)
                accessToken.set(providers.environmentVariable("CURSEFORGE_TOKEN"))
                minecraftVersions.addAll(compatibleVersions)
                client.set(true)
                requires { slug = "ui" } // UI Lib
                embeds   { slug = "midnightlib" } // MidnightLib
            }
        }
    }
}
