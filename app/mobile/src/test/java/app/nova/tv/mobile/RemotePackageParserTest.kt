package app.nova.tv.mobile

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RemotePackageParserTest {
    @Test
    fun parsesPackageNamesAndApkPaths() {
        val result = RemotePackageParser.parsePackageList(
            """
            package:/data/app/~~abc/com.example.player-abc/base.apk=com.example.player
            package:/data/app/com.example.music/base.apk=com.example.music
            package:com.invalid
            """.trimIndent()
        )
        assertEquals(2, result.size)
        assertEquals("/data/app/~~abc/com.example.player-abc/base.apk", result["com.example.player"])
        assertEquals("/data/app/com.example.music/base.apk", result["com.example.music"])
    }

    @Test
    fun extractsVersionTargetSdkAndInstallDates() {
        val paths = mapOf("com.example.player" to "/data/app/player/base.apk")
        val dump = """
            Packages:
              Package [com.example.player] (deadbeef):
                codePath=/data/app/player
                versionCode=42 minSdk=26 targetSdk=35
                versionName=2.4.1
                firstInstallTime=2026-01-02 10:11:12
                lastUpdateTime=2026-11-03 14:15:16
        """.trimIndent()

        val item = RemotePackageParser.parseDumpsys(dump, paths).single()
        assertEquals("com.example.player", item.packageName)
        assertEquals("2.4.1", item.versionName)
        assertEquals(42L, item.versionCode)
        assertEquals(35, item.targetSdk)
        assertEquals("2026-01-02 10:11:12", item.firstInstallTime)
        assertEquals("2026-11-03 14:15:16", item.lastUpdateTime)
        assertEquals("/data/app/player/base.apk", item.apkPath)
    }

    @Test
    fun ignoresUntrustedPackageNames() {
        val result = RemotePackageParser.parsePackageList(
            "package:/data/app/a.apk=com.example.good\npackage:/data/app/b.apk=;reboot"
        )
        assertEquals(setOf("com.example.good"), result.keys)
        assertNull(result[";reboot"])
    }
}
