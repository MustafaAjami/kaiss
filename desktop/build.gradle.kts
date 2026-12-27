import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
    kotlin("jvm") version "2.2.21"
    id("org.jetbrains.kotlin.plugin.compose") version "2.2.21"
    id("org.jetbrains.compose") version "1.9.3"
}

group = "com.qais.poet"
version = "2.1.0"

kotlin {
    jvmToolchain(21)
}

val syncSharedSources = tasks.register<Sync>("syncSharedSources") {
    from("../app/src/main/java") {
        exclude(
            "com/qais/poet/MainActivity.kt",
            "com/qais/poet/data/DiwanRepository.kt",
            "com/qais/poet/ui/QaisViewModel.kt",
            "com/qais/poet/util/PoemReciter.kt",
            "com/qais/poet/util/PoetryCardExporter.kt"
        )
    }
    into(layout.buildDirectory.dir("generated/shared-src"))
}

sourceSets {
    main {
        kotlin {
            srcDir(syncSharedSources)
        }
        resources {
            srcDir("assets")
        }
    }
}

dependencies {
    implementation(compose.desktop.currentOs)
    implementation(compose.material3)
    implementation(compose.materialIconsExtended)
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-swing:1.10.2")
    implementation("org.json:json:20240303")
}

compose.desktop {
    application {
        mainClass = "com.qais.poet.MainKt"
        nativeDistributions {
            targetFormats(TargetFormat.Exe)
            packageName = "Kaiss"
            packageVersion = "2.1.0"
            description = "قيس الشاعر — توليد الشعر العربي العفيف بلا إنترنت"
            vendor = "Mustafa Ajami"
            modules("java.desktop", "java.prefs", "java.logging")
            windows {
                iconFile.set(project.file("assets/app.ico"))
            }
        }
    }
}
