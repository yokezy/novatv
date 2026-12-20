package app.nova.tv.mobile

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RemotePackageRoleParserTest {
    @Test
    fun detectsLauncherInputMethodAccessibilityAndAdminRoles() {
        val result = RemotePackageRoleParser.parse(
            defaultInputMethod = "com.example.keyboard/.ImeService",
            enabledAccessibilityServices = "com.example.reader/.ReaderService:com.example.voice/.VoiceService",
            devicePolicyDump = "Active admin: ComponentInfo{com.example.admin/.AdminReceiver}",
            homeActivities = "com.example.home/.HomeActivity",
            leanbackActivities = "com.example.tvhome/com.example.tvhome.MainActivity",
            permissionControllerActivity = "com.android.permissioncontroller/.PermissionActivity"
        )

        assertTrue(PackageSpecialRole.INPUT_METHOD in result.getValue("com.example.keyboard"))
        assertTrue(PackageSpecialRole.ACCESSIBILITY in result.getValue("com.example.reader"))
        assertTrue(PackageSpecialRole.ACCESSIBILITY in result.getValue("com.example.voice"))
        assertTrue(PackageSpecialRole.DEVICE_ADMIN in result.getValue("com.example.admin"))
        assertTrue(PackageSpecialRole.HOME_SCREEN in result.getValue("com.example.home"))
        assertTrue(PackageSpecialRole.HOME_SCREEN in result.getValue("com.example.tvhome"))
        assertTrue(PackageSpecialRole.PERMISSION_CONTROLLER in result.getValue("com.android.permissioncontroller"))
    }

    @Test
    fun ignoresMalformedAndUntrustedComponents() {
        val result = RemotePackageRoleParser.parse(
            defaultInputMethod = ";reboot/.Ime",
            enabledAccessibilityServices = "not-a-package",
            devicePolicyDump = "",
            homeActivities = "com.example.good/.Home",
            leanbackActivities = "",
            permissionControllerActivity = ""
        )
        assertEquals(setOf("com.example.good"), result.keys)
    }
}
