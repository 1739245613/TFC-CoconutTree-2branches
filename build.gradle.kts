plugins {
    id("net.neoforged.moddev") version "2.0.107"
}

val minecraftVersion = "1.21.1"
val neoForgeVersion = "21.1.197"
val parchmentVersion = "2024.11.17"
val parchmentMinecraftVersion = "1.21.1"

val modId = "tfc_coconut_patch"
val modVersion = System.getenv("VERSION") ?: "0.1.0"
val modJavaVersion = "21"

group = "com.g1739.tfccoconutpatch"
version = modVersion

base {
    archivesName.set("TFC-CoconutTree-neoforge-$minecraftVersion")
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(modJavaVersion))
}

repositories {
    mavenCentral()
    mavenLocal()
    exclusiveContent {
        forRepository { maven("https://www.cursemaven.com") }
        filter {
            includeGroup("curse.maven")
        }
    }
}

neoForge {
    version = neoForgeVersion

    parchment {
        minecraftVersion.set(parchmentMinecraftVersion)
        mappingsVersion.set(parchmentVersion)
    }

    runs {
        configureEach {
            jvmArguments.addAll("-XX:+IgnoreUnrecognizedVMOptions", "-XX:+AllowEnhancedClassRedefinition", "-ea")
        }
        register("client") {
            client()
            gameDirectory = file("run/client")
        }
        register("server") {
            server()
            gameDirectory = file("run/server")
            programArgument("--nogui")
        }
    }

    mods {
        create(modId) {
            sourceSet(sourceSets.main.get())
        }
    }
}

dependencies {
    compileOnly("curse.maven:terrafirmacraft-302973:7452541")
    runtimeOnly("curse.maven:terrafirmacraft-302973:7452541")

    runtimeOnly("curse.maven:firmalife-453394:7790886")
}

tasks.processResources {
    from(rootDir) {
        include("LICENSE", "DISCLAIMER.md")
        into("META-INF")
    }
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
}

tasks.jar {
    manifest {
        attributes(
            "Implementation-Version" to project.version,
            "Bundle-License" to "All Rights Reserved",
            "Bundle-Disclaimer" to "See META-INF/DISCLAIMER.md"
        )
    }
}
