package com.mergen.store

import com.mergen.store.data.AppPlatform
import com.mergen.store.data.AppRelease
import com.mergen.store.data.ReleaseAsset
import com.mergen.store.data.StoreApp
import com.mergen.store.data.StoreLogic
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class StoreLogicTest {

    @Test
    fun `compareVersions handles prefixes and prerelease tags`() {
        assertTrue(StoreLogic.compareVersions("v1.2.0", "1.1.9") > 0)
        assertTrue(StoreLogic.compareVersions("1.0.0", "1.0.0-alpha01") > 0)
        assertTrue(StoreLogic.compareVersions("2.0.0-beta.2", "2.0.0-beta.1") > 0)
        assertEquals(0, StoreLogic.compareVersions("v1.5.5", "1.5.5"))
    }

    @Test
    fun `hasUpdate detects newer tag`() {
        assertTrue(StoreLogic.hasUpdate("1.0.0", "v1.0.1"))
        assertFalse(StoreLogic.hasUpdate("1.2.0", "v1.2.0"))
        assertFalse(StoreLogic.hasUpdate("2.0.0", "v1.9.9"))
        assertFalse(StoreLogic.hasUpdate(null, "v1.0.0"))
    }

    @Test
    fun `selectBestApkAsset prioritizes device ABI then universal and ignores non-apks`() {
        val assets = listOf(
            ReleaseAsset("app-setup.exe", "https://ex.com/setup.exe", isApk = false),
            ReleaseAsset("app-armeabi-v7a.apk", "https://ex.com/v7.apk", isApk = true, abiHint = "armeabi-v7a"),
            ReleaseAsset("app-arm64-v8a.apk", "https://ex.com/v8.apk", isApk = true, abiHint = "arm64-v8a"),
            ReleaseAsset("app-universal.apk", "https://ex.com/uni.apk", isApk = true, abiHint = "universal")
        )

        val pickedArm64 = StoreLogic.selectBestApkAsset(assets, listOf("arm64-v8a", "armeabi-v7a"))
        assertNotNull(pickedArm64)
        assertEquals("app-arm64-v8a.apk", pickedArm64?.name)

        val pickedUniversal = StoreLogic.selectBestApkAsset(assets, listOf("x86_64"))
        assertEquals("app-universal.apk", pickedUniversal?.name)

        val noApk = StoreLogic.selectBestApkAsset(listOf(assets.first()), listOf("arm64-v8a"))
        assertNull(noApk)
    }

    @Test
    fun `extractScreenshotsFromMarkdown parses markdown and html images, resolves relative paths, filters badges`() {
        val md = """
            ![Stars](https://img.shields.io/github/stars/d0r4nn/MergenStore)
            ![Logo](./assets/logo.svg)
            ![Home Screen](./screenshots/home.png)
            <img src="docs/detail.jpg" width="300" />
            <img src="https://github.com/d0r4nn/MergenStore/blob/main/assets/player.webp" />
            ![Donate](https://ko-fi.com/cdn/kofi6.png)
            ![Home Screen Duplicate](./screenshots/home.png)
        """.trimIndent()

        val shots = StoreLogic.extractScreenshotsFromMarkdown(
            markdown = md,
            owner = "d0r4nn",
            repo = "MergenStore",
            branch = "main"
        )

        assertEquals(
            listOf(
                "https://raw.githubusercontent.com/d0r4nn/MergenStore/main/screenshots/home.png",
                "https://raw.githubusercontent.com/d0r4nn/MergenStore/main/docs/detail.jpg",
                "https://raw.githubusercontent.com/d0r4nn/MergenStore/main/assets/player.webp"
            ),
            shots
        )
    }

    @Test
    fun `hasApkRelease separates APK storefront apps from showcase-only repos`() {
        val apkApp = StoreApp(
            id = "d0r4nn/MergenStore",
            repoOwner = "d0r4nn",
            repoName = "MergenStore",
            name = "MergenStore",
            platform = AppPlatform.ANDROID,
            releases = listOf(
                AppRelease(
                    tagName = "v1.0.0",
                    assets = listOf(
                        ReleaseAsset("mergenstore.apk", "https://ex.com/m.apk", isApk = true)
                    )
                )
            )
        )
        val desktopRepo = StoreApp(
            id = "d0r4nn/semruk-player",
            repoOwner = "d0r4nn",
            repoName = "semruk-player",
            name = "Semruk Player",
            platform = AppPlatform.DESKTOP,
            releases = listOf(
                AppRelease(
                    tagName = "v1.5.5",
                    assets = listOf(
                        ReleaseAsset("setup.exe", "https://ex.com/setup.exe", isApk = false)
                    )
                )
            )
        )
        val prereleaseApk = StoreApp(
            id = "d0r4nn/beta-app",
            repoOwner = "d0r4nn",
            repoName = "beta-app",
            name = "Beta App",
            platform = AppPlatform.ANDROID,
            releases = listOf(
                AppRelease(
                    tagName = "v0.9.0-beta",
                    isPrerelease = true,
                    assets = listOf(
                        ReleaseAsset("beta.apk", "https://ex.com/beta.apk", isApk = true)
                    )
                )
            )
        )

        assertTrue(apkApp.hasApkRelease(includePrereleases = false))
        assertFalse(desktopRepo.hasApkRelease(includePrereleases = false))
        assertFalse(prereleaseApk.hasApkRelease(includePrereleases = false))
        assertTrue(prereleaseApk.hasApkRelease(includePrereleases = true))
    }
}
