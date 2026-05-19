// composeApp: 桌面端 Compose Multiplatform 模块
//
// 关键约定:
// 1. 资源 (strings.xml 等) 放在 commonMain/composeResources/ — CMP 1.10 资源生成器
//    扫描该路径生成 Res 类. 桌面端通过 source set 继承能见到.
// 2. CMP 1.10 起, compose.runtime / .foundation / .material / .ui / .components.* 系列
//    访问器全部 @Deprecated(level = ERROR). 必须改用直接 Maven 坐标 (走 version catalog).
// 3. compose.resources 块的字段 (publicResClass / packageOfResClass / generateResClass)
//    是普通 var, 直接 = 赋值, 没有 .set() 方法.
import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import org.jetbrains.compose.resources.ResourcesExtension.ResourceClassGeneration
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.gradle.api.tasks.Copy
import org.gradle.api.tasks.Exec
import org.gradle.api.tasks.testing.Test
import java.nio.file.Files

val appVersion = rootProject.layout.projectDirectory.file("VERSION").asFile.readText().trim()

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.kotlinSerialization)
}

kotlin {
    // Kotlin 2.3 推荐 target 级别 compilerOptions DSL
    jvm("desktop") {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
        }
    }

    sourceSets {
        // 资源 + Compose 基础库放在 commonMain — CMP 1.10 扫描这里生成 Res 类
        val commonMain by getting {
            dependencies {
                implementation(libs.compose.runtime)
                implementation(libs.compose.foundation)
                implementation(libs.compose.material)
                // material-icons-extended 1.7.3 — CMP 主库虽然到 1.10, 这个 artifact
                // 1.7 之后停发, 但里面只是 ImageVector 数据, 跟 1.10 运行时兼容
                implementation(libs.material.icons.extended)
                implementation(libs.compose.ui)

                // CMP 1.10 资源系统 — strings.xml 通过 Res.string.* 访问
                implementation(libs.compose.components.resources)
                // CMP 1.10 推荐的 @Preview: androidx.compose.ui.tooling.preview.Preview,
                // 旧的 org.jetbrains.compose.ui.tooling.preview.Preview 已废弃.
                implementation(libs.compose.preview)

                implementation(libs.kotlinx.coroutines.core)
                implementation(libs.kotlinx.serialization.json)
            }
        }

        // 桌面专属: AWT / Swing / 日志 / Compose Desktop 入口
        val desktopMain by getting {
            dependencies {
                // compose.desktop.currentOs 仍未废弃, 它会动态选 macOS / Linux / Windows
                // 对应的 OS-specific artifact, 没法用纯 Maven 坐标替代
                implementation(compose.desktop.currentOs)
                implementation(libs.kotlinx.coroutines.swing)
                implementation(libs.slf4j.api)
                implementation(libs.logback.classic)
                implementation(libs.sqlite.jdbc)
                implementation(libs.pdfbox)
            }
        }

        val desktopTest by getting {
            dependencies {
                implementation(libs.junit.jupiter)
                runtimeOnly(libs.junit.platform.launcher)
            }
        }
    }
}

// CMP 1.10 资源插件: 字段是普通 var, 直接 = 赋值
compose.resources {
    publicResClass = false
    packageOfResClass = "com.diskzen.resources"
    generateResClass = ResourceClassGeneration.Auto
}

tasks.withType<Test>().configureEach {
    useJUnitPlatform()
}

val releaseDir = rootProject.layout.projectDirectory.dir("release")
val releaseDmg = releaseDir.file("DiskZen-$appVersion.dmg")
val releaseDmgStage = layout.buildDirectory.dir("release-dmg-stage")

val prepareReleaseDmgStage by tasks.registering(Copy::class) {
    doNotTrackState("DMG staging includes a symlink to /Applications")
    dependsOn("createDistributable")
    from(rootProject.layout.buildDirectory.dir("subprojects/composeApp/compose/binaries/main/app"))
    into(releaseDmgStage)
    doFirst {
        delete(releaseDmgStage)
    }
    doLast {
        val applicationsLink = releaseDmgStage.get().file("Applications").asFile.toPath()
        if (!Files.exists(applicationsLink)) {
            Files.createSymbolicLink(applicationsLink, file("/Applications").toPath())
        }
    }
}

val packageReleaseDmgToRelease by tasks.registering(Exec::class) {
    dependsOn(prepareReleaseDmgStage)
    doFirst {
        mkdir(releaseDir)
        delete(releaseDmg)
    }
    commandLine(
        "hdiutil",
        "create",
        "-volname", "DiskZen",
        "-srcfolder", releaseDmgStage.get().asFile.absolutePath,
        "-ov",
        "-format", "UDZO",
        releaseDmg.asFile.absolutePath,
    )
}

tasks.matching { it.name == "packageDmg" }.configureEach {
    finalizedBy(packageReleaseDmgToRelease)
}

compose.desktop {
    application {
        mainClass = "com.diskzen.AppKt"

        // JVM 内存治理 — 不让 heap 自由涨到系统 RAM 25% (默认值, 32GB Mac 上 = 8GB).
        // -Xmx512m 把 max heap 封死, 强制 G1 在递归扫描的瞬时分配高峰期更快 GC.
        // -XX:MaxGCPauseMillis=80 给 G1 一个 pause time goal, 避免长 stop-the-world.
        jvmArgs += listOf(
            "-Xmx512m",
            "-XX:+UseG1GC",
            "-XX:MaxGCPauseMillis=80",
        )

        nativeDistributions {
            targetFormats(TargetFormat.Dmg)
            modules("java.management", "java.naming", "java.sql")
            packageName = "DiskZen"
            packageVersion = appVersion
            description = "See what's eating your disk."
            copyright = "© 2026 DiskZen. All rights reserved."

            macOS {
                bundleID = "com.diskzen.app"
                dockName = "DiskZen"
                // App 图标 — 见 scripts/build-icon.sh, 把用户提供的 PNG 转成 .icns 后放这里
                val icnsFile = project.file("icon.icns")
                if (icnsFile.exists()) {
                    iconFile.set(icnsFile)
                }
            }
        }
    }
}
