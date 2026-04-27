plugins {
    java
    idea
    id("net.minecraftforge.gradle") version "[6.0,6.2)"
    id("org.parchmentmc.librarian.forgegradle") version "1.+"
}

val minecraftVersion = "1.20.1"
val forgeVersion = "47.1.3"
val parchmentVersion = "2023.09.03-1.20.1"
val tfcCurseVersion = "5872631"
val firmalifeCurseVersion = "5456804"

val tfcSourceDir = file("../TerraFirmaCraft-3.2.21-1.20")
val firmalifeSourceDir = file("../firmalife-2.1.27-1.20")

val tfcLocalJars = fileTree(tfcSourceDir.resolve("build/libs")) {
    include("*.jar")
    exclude("*-sources.jar", "*-javadoc.jar")
}
val firmalifeLocalJars = fileTree(firmalifeSourceDir.resolve("build/libs")) {
    include("*.jar")
    exclude("*-sources.jar", "*-javadoc.jar")
}

val modId = "tfc_coconut_patch"
val modVersion = System.getenv("VERSION") ?: "0.1.0-1.20.1"

group = "com.g1739.tfccoconutpatch"
version = modVersion

base {
    archivesName.set("TFC-CoconutTree-Forge-$minecraftVersion")
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(17))
}

idea {
    module {
        excludeDirs.add(file("run"))
    }
}

repositories {
    mavenCentral()
    mavenLocal()
    maven(url = "https://www.cursemaven.com") {
        content {
            includeGroup("curse.maven")
        }
    }
}

dependencies {
    minecraft("net.minecraftforge", "forge", "$minecraftVersion-$forgeVersion")

    if (tfcLocalJars.files.isNotEmpty()) {
        implementation(files(tfcLocalJars))
    } else {
        implementation(fg.deobf("curse.maven:tfc-302973:$tfcCurseVersion"))
    }

    if (firmalifeLocalJars.files.isNotEmpty()) {
        runtimeOnly(files(firmalifeLocalJars))
    } else {
        runtimeOnly(fg.deobf("curse.maven:firmalife-453394:$firmalifeCurseVersion"))
    }
}

minecraft {
    mappings("parchment", parchmentVersion)

    runs {
        all {
            property("forge.logging.console.level", "debug")
            jvmArgs("-ea", "-Xmx4G", "-Xms2G")
            jvmArg("-XX:+AllowEnhancedClassRedefinition")

            mods.create(modId) {
                source(sourceSets.main.get())
            }
        }

        register("client") {
            workingDirectory(project.file("run/client"))
        }

        register("server") {
            workingDirectory(project.file("run/server"))
            arg("--nogui")
        }
    }
}

tasks.processResources {
    from(rootDir) {
        include("LICENSE", "DISCLAIMER.md")
        into("META-INF")
    }
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release.set(17)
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
