plugins {
    // This plugin applies the correct loom variant based on the Minecraft version
    id("dev.kikugie.loom-back-compat")
    id("me.modmuss50.mod-publish-plugin")
}

// DO NOT set group = ...!
version = "${property("mod.version")}+${sc.current.version}"
base.archivesName = property("mod.id") as String

val requiredJava: JavaVersion = when {
    sc.current.parsed >= "26.1" -> JavaVersion.VERSION_25
    sc.current.parsed >= "1.20.5" -> JavaVersion.VERSION_21
    else -> JavaVersion.VERSION_17
}

// Mixins whose target exists only in some versions, and whether this version drops them. A dropped mixin's file is
// commented out and left out of the build, and processResources removes it from scaleme.mixins.json.
val versionedMixins: Map<String, Boolean> = buildMap {
    for (name in listOf("ArmedEntityRenderStateMixin", "ArmorStandRendererMixin", "EntityRenderStateMixin")) put(name, sc.current.parsed < "1.21.2")
    put("ProjectionMixin", sc.current.parsed < "26.1")
    put("CachedPerspectiveProjectionMatrixBufferMixin", sc.current.parsed < "1.21.10" || sc.current.parsed >= "26.1")
    for (name in listOf("GuiGraphicsExtractorMixin", "PreviewHudMixin", "WindowMixin")) put(name, sc.current.parsed < "1.21.10")
    put("ItemActivationMixin", sc.current.parsed < "26.3")
    // Name tag style hooks, one class per drawing path
    put("SubmitNodeCollectionMixin", sc.current.parsed < "26.2")
    put("NameTagFeatureRendererMixin", sc.current.parsed < "1.21.10" || sc.current.parsed >= "26.3")
    put("NameTagStorageMixin", sc.current.parsed < "1.21.10" || sc.current.parsed >= "26.2")
}
val excludedMixins = versionedMixins.filterValues { it }.keys
versionedMixins.forEach { (name, dropped) -> sc.files.disable(dropped, "com/github/kdgaming0/scaleme/mixin/$name.java") }

// This can be used for publishing on Modrinth and Curseforge
val compatibleVersions: List<String> = sc.properties.rawOrNull("mod", "mc_releases")
    ?.asList().orEmpty().map { it.toString() }

val testmod: SourceSet = sourceSets.create("testmod") {
    compileClasspath += sourceSets.main.get().compileClasspath + sourceSets.main.get().output
    runtimeClasspath += sourceSets.main.get().runtimeClasspath + sourceSets.main.get().output
}
val testInstanceDir = "runs/test/${sc.current.version}"

repositories {
    mavenCentral()

    /**
     * Restricts dependency search of the given [groups] to the [maven URL][url],
     * improving setup speed.
     */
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
    strictMaven("https://maven.azureaaron.net/releases", "AzureAaron Maven", "net.azureaaron")
}

val testCarpet: Configuration = if (sc.current.parsed >= "26.1") {
    configurations.getByName(testmod.runtimeOnlyConfigurationName)
} else {
    loom.createRemapConfigurations(testmod)
    configurations.getByName("modTestmodRuntimeOnly")
}

dependencies {
    minecraft("com.mojang:minecraft:${sc.current.version}")
    // Applies Mojang Mappings
    loomx.applyMojangMappings()
    modImplementation("net.fabricmc:fabric-loader:${property("deps.fabric_loader")}")
    modImplementation("net.fabricmc.fabric-api:fabric-api:${property("deps.fabric_api")}")
    // Minecraft ships jspecify from 1.21.11
    if (sc.current.parsed < "1.21.11") compileOnly("org.jspecify:jspecify:1.0.0")

    // UI Lib is only declared where the live menu exists (1.21.10+). 1.21.11+ is on DAQEM's maven; the
    // 1.21.9/1.21.10 build only exists on Modrinth, so it is resolved from there instead.
    findProperty("deps.uilib_version")?.let {
        if (sc.current.version == "1.21.10") {
            modImplementation("maven.modrinth:ui-lib:$it")
        } else {
            // UI Lib's POM names an Architectury artifact that isn't on any configured repository;
            // the runtime copy comes from Modrinth below.
            modImplementation("com.daqem.uilib:uilib-fabric:$it") {
                exclude(group = "dev.architectury")
            }
        }
    }

    // Older UI Lib builds require Architectury at runtime
    findProperty("deps.architectury_version")?.let {
        modRuntimeOnly("maven.modrinth:architectury-api:$it")
    }

    modImplementation("maven.modrinth:midnightlib:${property("deps.midnightlib_version")}")
    include("maven.modrinth:midnightlib:${property("deps.midnightlib_version")}")

    // Only versions that can join Hypixel declare hm-api
    findProperty("deps.hm_api_version")?.let {
        modImplementation("net.azureaaron:hm-api:$it")
        include("net.azureaaron:hm-api:$it")
    }

    modRuntimeOnly("maven.modrinth:resourcepackcached:${property("deps.rpc_version")}")
    modRuntimeOnly("me.djtheredstoner:DevAuth-fabric:${property("deps.devauth_version")}")
    modRuntimeOnly("maven.modrinth:modmenu:${property("deps.modmenu_version")}")

    // Carpet's /player gives the test instance real-looking players and NPCs
    testCarpet("maven.modrinth:carpet:${property("deps.carpet_version")}")
}

loom {
    fabricModJsonPath = rootProject.file("src/main/resources/fabric.mod.json") // Useful for interface injection

    decompilerOptions.named("vineflower") {
        options.put("mark-corresponding-synthetics", "1") // Adds names to lambdas - useful for mixins
    }

    runConfigs.all {
        ideConfigGenerated(true)
        vmArgs("-Dmixin.debug.export=true") // Exports transformed classes for debugging
        runDir = if (name == "testWorld" || name == "profileWorld") "../../$testInstanceDir" else "../../run" // Shares the run directory between versions
    }

    mods {
        register("scaleme") { sourceSet(sourceSets.main.get()) }
        register("scaleme-testmod") { sourceSet(testmod) }
    }

    runs {
        register("testWorld") {
            client()
            source(testmod)
            configName = "Test World"
            findProperty("smoke")?.let { vmArg("-Dscaleme.test.smoke=true") }
            findProperty("group")?.let { vmArg("-Dscaleme.test.group=$it") }
            findProperty("scene")?.let { vmArg("-Dscaleme.test.scene=$it") }
            // A large window, so the test panel and chat don't overlap. -Pwindow=1280x720 picks another size.
            val (width, height) = (findProperty("window")?.toString() ?: "1920x1080").split("x")
            programArgs("--width", width, "--height", height)
        }
        // The test world on a fixed route, for the IDE's profiler. See "Profiling" in CLAUDE.md.
        register("profileWorld") {
            client()
            source(testmod)
            configName = "Profile World"
            vmArg("-Dscaleme.test.profile=true")
        }
    }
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
        fun MutableMap<String, String>.register(key: String, property: String) {
            val value: String = sc.properties[property]
            inputs.property(key, value)
            set(key, value)
        }

        val props = buildMap {
            register("name", "mod.name")
            register("version", "mod.version")
            register("minecraft", "mod.mc_compat")
            register("fabricloader", "deps.fabric_loader")
            register("midnightlib", "deps.midnightlib_version")
            register("fabric_api", "deps.fabric_api")
        }

        // The live menu needs UI Lib, so the loader names it when it's missing. Older versions don't use it. Loom reads
        // the source file as JSON, so the entry is added after the MidnightLib one here instead of through a placeholder.
        val uilib = findProperty("deps.uilib_version")?.toString().orEmpty()
        inputs.property("uilib", uilib)
        filesMatching("fabric.mod.json") {
            expand(props)
            if (uilib.isNotEmpty()) filter { line ->
                if (line.trim().startsWith("\"midnightlib\":")) "$line,\n    \"uilib\": \">=$uilib\"" else line
            }
        }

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

    jar {
        from(rootProject.file("LICENSE")) {
            rename { fileName -> "${fileName}_${project.property("mod.id")}" }
        }
    }

    named("build") { dependsOn(testmod.classesTaskName) }

    // Starts each session from default settings, and skips the first-launch screens in a new instance.
    matching { it.name == "runTestWorld" || it.name == "runProfileWorld" }.configureEach {
        doFirst {
            val instance = rootProject.file(testInstanceDir)
            instance.resolve("config/scaleme.json").delete()
            instance.resolve("config/scaleme/settings.json").delete()
            // -PlegacyConfig=<file> starts from a 3.x config instead, to test carrying it over.
            findProperty("legacyConfig")?.let { rootProject.file(it.toString()).copyTo(instance.resolve("config/scaleme.json")) }
            instance.resolve("options.txt").takeUnless(File::exists)?.run {
                parentFile.mkdirs()
                writeText("onboardAccessibility:false\nskipMultiplayerWarning:true\npauseOnLostFocus:false\ntutorialStep:none\n")
            }
        }
    }

    // Reads the newest IntelliJ profiler snapshot of a Profile World run and reports each phase.
    register<JavaExec>("profileReport") {
        group = "verification"
        dependsOn(testmod.classesTaskName)
        classpath = files(testmod.output.classesDirs)
        mainClass = "com.github.kdgaming0.scaleme.testmod.ProfileReport"
        javaLauncher = project.extensions.getByType<JavaToolchainService>().launcherFor(java.toolchain)
        args(
            rootProject.file("$testInstanceDir/profiles").path,
            (findProperty("snapshot") ?: "${System.getProperty("user.home")}/IdeaSnapshots").toString(),
            "Profile_World___${project.name.replace('.', '_')}__"
        )
    }

    // Builds the version into a shared folder in `build/libs/${mod version}/`
    register<Copy>("buildAndCollect") {
        group = "build"

        // loomx.mod(Sources)Jar returns the jar task for the applied loom variant
        from(loomx.modJar.map { it.archiveFile }, loomx.modSourcesJar.map { it.archiveFile })
        into(rootProject.layout.buildDirectory.file("libs/${project.property("mod.version")}"))
        dependsOn("build")
    }
}

if (sc.current.version in compatibleVersions) {
    val changelogFile = rootProject.file("CHANGELOG.md")
    val releaseSectionRegex = Regex("""(?ms)^##\s+Update\s+\d+\.\d+\.\d+.*?(?=^##\s+|\z)""")

    val publishChangelog = changelogFile.takeIf(File::exists)
        ?.readText()
        ?.let { releaseSectionRegex.find(it)?.value?.trim() }
        ?.takeIf(String::isNotBlank)
        ?: "No changelog provided."

    publishMods {
        file.set(loomx.modJar.flatMap { it.archiveFile })
        additionalFiles.from(loomx.modSourcesJar.flatMap { it.archiveFile })

        displayName.set("${property("mod.name")} v${property("mod.version")} for mc${sc.current.version}")
        version.set("v${property("mod.version")}-mc${sc.current.version}")
        changelog.set(publishChangelog)
        val modVersion = property("mod.version").toString()
        type.set(when {
            "alpha" in modVersion -> ALPHA
            "beta" in modVersion -> BETA
            else -> STABLE
        })
        modLoaders.add("fabric")

        dryRun.set(listOf("MODRINTH_TOKEN", "CURSEFORGE_TOKEN").any { providers.environmentVariable(it).orNull == null })

        val modrinthId = providers.gradleProperty("publish.modrinth").orNull
        if (!modrinthId.isNullOrEmpty()) {
            modrinth {
                projectId.set(modrinthId)
                accessToken.set(providers.environmentVariable("MODRINTH_TOKEN"))
                minecraftVersions.addAll(compatibleVersions)
                requires { slug = "P7dR8mSH" } // Fabric API
                if (hasProperty("deps.uilib_version")) requires { slug = "AOEDs9Al" } // UI Lib
                optional { slug = "mOgUt4GM" } // ModMenu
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
                requires { slug = "fabric-api" } // Fabric API
                if (hasProperty("deps.uilib_version")) requires { slug = "ui" } // UI Lib
                optional { slug = "modmenu" } // ModMenu
                embeds   { slug = "midnightlib" } // MidnightLib
            }
        }
    }
}