package app.nova.tv.television

import app.nova.tv.core.model.selectRecentPackage

import android.app.Activity
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.BitmapFactory
import android.app.ActivityManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.StatFs
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.compose.foundation.Image
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val Ink = NovaDesign.Canvas
private val Steel = NovaDesign.Surface
private val Accent = NovaDesign.Primary
private val Subtle = NovaDesign.Secondary
private val PanelBorder = NovaDesign.Divider

private data class TvFacts(
    val brand: String,
    val model: String,
    val android: String,
    val api: Int,
    val platform: String,
    val abis: String,
    val packages: Int,
    val total: Long,
    val free: Long,
    val hardware: String,
    val resolution: String,
    val ramTotal: Long,
    val ramAvailable: Long
)

private data class HomeProfile(
    val id: String,
    val name: String,
    val avatar: String,
    val favorites: Set<String>,
    val compactCards: Boolean = false,
    val hiddenApps: Set<String> = emptySet(),
    val age: Int? = null,
    val gender: String = "",
    val avatarUri: String = "",
    val isChild: Boolean = false,
    val recentPackages: List<String> = emptyList()
)

private data class HomeApp(
    val packageName: String,
    val label: String,
    val icon: Bitmap,
    val isSystem: Boolean,
    val launchActivity: String,
    val launchCategory: String,
    val firstInstalledAt: Long = 0L
)

private enum class AppLibraryFilter(val title: String) {
    ALL("Все"),
    FAVORITES("Избранное"),
    USER("Пользовательские"),
    SYSTEM("Системные"),
    HIDDEN("Скрытые")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { NovaHome(this) }
    }
}

private fun collectFacts(context: Context): TvFacts {
    val stat = StatFs(File(context.filesDir.absolutePath).absolutePath)
    @Suppress("DEPRECATION")
    val count = context.packageManager.getInstalledPackages(0).size
    return TvFacts(
        Build.MANUFACTURER.orEmpty().replaceFirstChar { it.uppercase() },
        Build.MODEL.orEmpty(),
        Build.VERSION.RELEASE.orEmpty(),
        Build.VERSION.SDK_INT,
        detectTvPlatform(context),
        Build.SUPPORTED_ABIS.joinToString(" · ").ifBlank { "не определено" },
        count,
        stat.totalBytes,
        stat.availableBytes,
        Build.HARDWARE.orEmpty().ifBlank { "не определено" },
        "${context.resources.displayMetrics.widthPixels} × ${context.resources.displayMetrics.heightPixels}",
        (context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager).let { manager -> ActivityManager.MemoryInfo().also(manager::getMemoryInfo).totalMem },
        (context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager).let { manager -> ActivityManager.MemoryInfo().also(manager::getMemoryInfo).availMem }
    )
}


private fun detectTvPlatform(context: Context): String {
    val vendorIdentity = listOf(
        Build.MANUFACTURER,
        Build.BRAND,
        Build.MODEL,
        Build.PRODUCT,
        Build.DEVICE,
        Build.FINGERPRINT
    ).joinToString(" ").lowercase()
    // Some Sber 2000-family sets expose an OEM-style SDX model code rather than
    // a readable Sber/Salute manufacturer string in Android build properties.
    val sberModelCode = Build.MODEL.orEmpty().uppercase().matches(Regex("^SDX-\\d{2}[A-Z].*"))

    return when {
        "sber" in vendorIdentity || "salut" in vendorIdentity || sberModelCode ->
            "Салют ТВ / Sber (совместимость от моделей 2000-й серии)"
        context.packageManager.hasSystemFeature(PackageManager.FEATURE_LEANBACK) ->
            "Android TV / Google TV"
        else -> "Android"
    }
}

private fun deviceFeatureSummary(context: Context): String {
    val pm = context.packageManager
    fun supported(feature: String): String = if (pm.hasSystemFeature(feature)) "да" else "нет"
    return listOf(
        "Leanback: ${supported(PackageManager.FEATURE_LEANBACK)}",
        "сенсорный экран: ${supported(PackageManager.FEATURE_TOUCHSCREEN)}",
        "Wi-Fi: ${supported(PackageManager.FEATURE_WIFI)}",
        "Bluetooth: ${supported(PackageManager.FEATURE_BLUETOOTH)}",
        "Ethernet: ${supported(PackageManager.FEATURE_ETHERNET)}"
    ).joinToString(" · ")
}

private fun homeRoleSummary(context: Context): String {
    val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
    return runCatching {
        @Suppress("DEPRECATION")
        val candidates = context.packageManager.queryIntentActivities(intent, PackageManager.MATCH_DEFAULT_ONLY)
        val names = candidates.map { it.activityInfo.packageName }.distinct().take(4)
        when {
            names.isEmpty() -> "Система не раскрывает обработчики HOME"
            else -> "Обработчики HOME: ${names.joinToString(" · ")}"
        }
    }.getOrElse { "Проверка HOME недоступна на этой прошивке" }
}

private fun formatBytes(value: Long): String =
    String.format(java.util.Locale.US, "%.1f ГБ", value / (1024.0 * 1024.0 * 1024.0))

private fun loadProfiles(context: Context): List<HomeProfile> {
    val prefs = context.getSharedPreferences("nova_home", Context.MODE_PRIVATE)
    val raw = prefs.getString("profiles_v1", null)
    if (raw.isNullOrBlank()) {
        val initial = listOf(HomeProfile("default", "Основной", "N", emptySet()))
        saveProfiles(context, initial)
        prefs.edit().putString("active_profile", "default").apply()
        return initial
    }
    return runCatching {
        val array = JSONArray(raw)
        (0 until array.length()).map { index ->
            val item = array.getJSONObject(index)
            val favorites = item.optJSONArray("favorites") ?: JSONArray()
            HomeProfile(
                item.getString("id"),
                item.getString("name"),
                item.optString("avatar", item.getString("name").take(1).uppercase()),
                (0 until favorites.length()).map { favorites.getString(it) }.toSet(),
                item.optBoolean("compactCards", false),
                (item.optJSONArray("hiddenApps") ?: JSONArray()).let { hidden -> (0 until hidden.length()).map { hidden.getString(it) }.toSet() },
                item.optInt("age", -1).takeIf { it > 0 },
                item.optString("gender", ""),
                item.optString("avatarUri", ""),
                item.optBoolean("isChild", false),
                (item.optJSONArray("recentPackages") ?: JSONArray()).let { recent -> (0 until recent.length()).map { recent.getString(it) } }
            )
        }.ifEmpty { listOf(HomeProfile("default", "Основной", "N", emptySet())) }
    }.getOrElse { listOf(HomeProfile("default", "Основной", "N", emptySet())) }
}

private fun saveProfiles(context: Context, profiles: List<HomeProfile>) {
    val array = JSONArray()
    profiles.forEach { profile ->
        val favorites = JSONArray()
        profile.favorites.forEach(favorites::put)
        val hiddenApps = JSONArray()
        profile.hiddenApps.forEach(hiddenApps::put)
        array.put(
            JSONObject()
                .put("id", profile.id)
                .put("name", profile.name)
                .put("avatar", profile.avatar)
                .put("favorites", favorites)
                .put("compactCards", profile.compactCards)
                .put("hiddenApps", hiddenApps)
                .put("age", profile.age ?: 0)
                .put("gender", profile.gender)
                .put("avatarUri", profile.avatarUri)
                .put("isChild", profile.isChild)
                .put("recentPackages", JSONArray(profile.recentPackages.take(12)))
        )
    }
    context.getSharedPreferences("nova_home", Context.MODE_PRIVATE)
        .edit().putString("profiles_v1", array.toString()).apply()
}

private fun discoverApps(context: Context): List<HomeApp> {
    val pm = context.packageManager
    @Suppress("DEPRECATION")
    val installed = pm.getInstalledApplications(0)
    return installed.mapNotNull { info ->
        if (info.packageName == context.packageName) return@mapNotNull null
        val leanbackActivity = runCatching {
            pm.queryIntentActivities(
                Intent(Intent.ACTION_MAIN)
                    .addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER)
                    .setPackage(info.packageName),
                0
            ).firstOrNull()?.activityInfo
        }.getOrNull()
        val standardLaunch = pm.getLaunchIntentForPackage(info.packageName)
        // Prefer the TV-specific entry point whenever the app exposes one.
        val launchActivity = leanbackActivity?.name ?: standardLaunch?.component?.className
            ?: return@mapNotNull null
        val launchCategory = if (leanbackActivity != null) {
            Intent.CATEGORY_LEANBACK_LAUNCHER
        } else {
            Intent.CATEGORY_LAUNCHER
        }
        val label = runCatching { pm.getApplicationLabel(info).toString() }
            .getOrDefault(info.packageName)
        val icon = runCatching { pm.getActivityIcon(ComponentName(info.packageName, launchActivity)).toBitmap() }
            .recoverCatching { info.loadIcon(pm).toBitmap() }
            .getOrElse { Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888) }
        HomeApp(
            info.packageName,
            label,
            icon,
            info.flags and ApplicationInfo.FLAG_SYSTEM != 0,
            launchActivity,
            launchCategory,
            runCatching { pm.getPackageInfo(info.packageName, 0).firstInstallTime }.getOrDefault(0L)
        )
    }.distinctBy { it.packageName }.sortedBy { it.label.lowercase() }
}

private fun android.graphics.drawable.Drawable.toBitmap(): Bitmap {
    val width = intrinsicWidth.coerceIn(1, 512)
    val height = intrinsicHeight.coerceIn(1, 512)
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    setBounds(0, 0, width, height)
    draw(canvas)
    return bitmap
}

@Composable
private fun NovaHome(context: Context) {
    var facts by remember { mutableStateOf(TvFacts("NOVA", Build.MODEL.orEmpty(), Build.VERSION.RELEASE.orEmpty(), Build.VERSION.SDK_INT, "Определение…", Build.SUPPORTED_ABIS.joinToString(" · ").ifBlank { "не определено" }, 0, 0L, 0L, Build.HARDWARE.orEmpty(), "—", 0L, 0L)) }
    var profiles by remember { mutableStateOf(loadProfiles(context)) }
    val prefs = remember { context.getSharedPreferences("nova_home", Context.MODE_PRIVATE) }
    var activeId by remember { mutableStateOf(prefs.getString("active_profile", profiles.first().id) ?: profiles.first().id) }
    var selectedSection by remember { mutableIntStateOf(0) }
    var homeBackdrop by remember(activeId) { mutableIntStateOf(prefs.getInt("home_backdrop_$activeId", prefs.getInt("home_backdrop", 0)).coerceIn(0, 3)) }
    var showControlCenter by remember { mutableStateOf(false) }
    var showAvatarMenu by remember { mutableStateOf(false) }
    var showGlobalSearch by remember { mutableStateOf(false) }
    var globalSearch by remember { mutableStateOf("") }
    var showFavoritesWidget by remember(activeId) { mutableStateOf(prefs.getBoolean("widget_${activeId}_favorites", prefs.getBoolean("widget_favorites", true))) }
    var showRecentWidget by remember(activeId) { mutableStateOf(prefs.getBoolean("widget_${activeId}_recent", prefs.getBoolean("widget_recent", true))) }
    var showInstalledWidget by remember(activeId) { mutableStateOf(prefs.getBoolean("widget_${activeId}_installed", prefs.getBoolean("widget_installed", true))) }
    var showDeviceWidget by remember(activeId) { mutableStateOf(prefs.getBoolean("widget_${activeId}_device", prefs.getBoolean("widget_device", true))) }
    var showCreateProfile by remember { mutableStateOf(false) }
    var newProfileName by remember { mutableStateOf("") }
    var newProfileIsChild by remember { mutableStateOf(false) }
    var showProfileDelete by remember { mutableStateOf<HomeProfile?>(null) }
    var editingProfile by remember { mutableStateOf<HomeProfile?>(null) }
    var profileAgeInput by remember { mutableStateOf("") }
    var profileGenderInput by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("NOVA Home готова к работе.") }
    val chooseProfilePhoto = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        val target = editingProfile
        if (uri != null && target != null) {
            runCatching { context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) }
            val updated = target.copy(avatarUri = uri.toString())
            val nextProfiles = profiles.map { if (it.id == updated.id) updated else it }
            profiles = nextProfiles
            saveProfiles(context, nextProfiles)
            editingProfile = updated
            status = "Фотография профиля обновлена."
        }
    }
    var manageApp by remember { mutableStateOf<HomeApp?>(null) }
    var search by remember { mutableStateOf("") }
    var appLibraryFilter by remember { mutableStateOf(AppLibraryFilter.ALL) }
    var appSortDescending by remember { mutableStateOf(false) }
    var apps by remember { mutableStateOf(emptyList<HomeApp>()) }
    var initialLoadComplete by remember { mutableStateOf(false) }
    var networkSnapshot by remember { mutableStateOf<NetworkSnapshot?>(null) }
    var networkLoading by remember { mutableStateOf(false) }
    var pendingBackup by remember { mutableStateOf<BackupPreview?>(null) }
    var backupBusy by remember { mutableStateOf(false) }

    BackHandler(enabled = showAvatarMenu || selectedSection != 0) {
        if (showAvatarMenu) {
            showAvatarMenu = false
        } else {
            selectedSection = 0
            search = ""
            status = "Открыта главная страница NOVA Home."
        }
    }

    val activeProfile = profiles.firstOrNull { it.id == activeId } ?: profiles.first()
    val openApk = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                val installIntent = Intent(Intent.ACTION_VIEW).apply {
                    setDataAndType(uri, "application/vnd.android.package-archive")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                context.startActivity(installIntent)
                status = "Файл передан системному установщику Android. Подтвердите установку на экране телевизора."
            }.onFailure {
                status = "Не удалось открыть установщик: ${it.message ?: "ошибка Android"}"
            }
        }
    }

    LaunchedEffect(Unit) {
        try {
            val snapshot = withContext(Dispatchers.IO) {
                discoverApps(context) to collectFacts(context)
            }
            apps = snapshot.first
            facts = snapshot.second
        } finally {
            initialLoadComplete = true
        }
    }

    val refreshScope = rememberCoroutineScope()
    val exportBackup = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri: Uri? ->
        if (uri != null) refreshScope.launch {
            backupBusy = true
            val result = runCatching {
                withContext(Dispatchers.IO) {
                    val json = createSettingsBackup(context)
                    context.contentResolver.openOutputStream(uri)?.use { it.write(json.toByteArray(Charsets.UTF_8)) }
                        ?: error("Не удалось открыть файл для записи.")
                }
            }
            status = result.fold({ "Резервная копия NOVA сохранена." }, { "Не удалось создать копию: ${it.message ?: "ошибка"}" })
            backupBusy = false
        }
    }
    val importBackup = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) refreshScope.launch {
            backupBusy = true
            val result = runCatching {
                withContext(Dispatchers.IO) {
                    val content = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                        ?: error("Не удалось прочитать файл.")
                    validateSettingsBackup(content)
                }
            }
            result.onSuccess { pendingBackup = it }
                .onFailure { status = "Резервная копия отклонена: ${it.message ?: "ошибка проверки"}" }
            backupBusy = false
        }
    }
    val activityLifecycle = (context as? ComponentActivity)?.lifecycle
    DisposableEffect(activityLifecycle) {
        if (activityLifecycle == null) {
            onDispose { }
        } else {
            val observer = LifecycleEventObserver { _, event ->
                // The first ON_RESUME can arrive while the initial load is already
                // running. Skip it to avoid scanning every installed package twice.
                if (event == Lifecycle.Event.ON_RESUME && initialLoadComplete) {
                    refreshScope.launch {
                        val snapshot = withContext(Dispatchers.IO) {
                            discoverApps(context) to collectFacts(context)
                        }
                        apps = snapshot.first
                        facts = snapshot.second
                    }
                }
            }
            activityLifecycle.addObserver(observer)
            onDispose { activityLifecycle.removeObserver(observer) }
        }
    }

    fun persistProfiles(updated: List<HomeProfile>) {
        profiles = updated
        saveProfiles(context, updated)
    }

    fun switchProfile(profile: HomeProfile) {
        activeId = profile.id
        prefs.edit().putString("active_profile", profile.id).apply()
        status = "Активен профиль «${profile.name}». Избранное и настройки NOVA будут храниться отдельно."
    }

    fun launchAndRemember(app: HomeApp) {
        // Do not pollute per-profile recent history when the target activity
        // disappeared or the firmware refused to launch the app.
        val launched = launchApp(context, app) { status = "Не удалось открыть приложение: $it" }
        if (!launched) return
        val updated = activeProfile.copy(recentPackages = (listOf(app.packageName) + activeProfile.recentPackages.filterNot { it == app.packageName }).take(12))
        persistProfiles(profiles.map { if (it.id == updated.id) updated else it })
    }

    MaterialTheme(
        colorScheme = darkColorScheme(
            background = Ink,
            surface = Steel,
            primary = Accent,
            onPrimary = Ink,
            onBackground = NovaDesign.Primary,
            onSurface = NovaDesign.Primary
        ),
        shapes = Shapes(
            extraSmall = RoundedCornerShape(NovaDesign.RadiusSmall),
            small = RoundedCornerShape(NovaDesign.RadiusSmall),
            medium = RoundedCornerShape(NovaDesign.RadiusMedium),
            large = RoundedCornerShape(NovaDesign.RadiusLarge),
            extraLarge = RoundedCornerShape(NovaDesign.RadiusLarge)
        )
    ) {
        Column(
            Modifier.fillMaxSize().background(Ink)
                .onPreviewKeyEvent { event ->
                    if (event.type == KeyEventType.KeyDown && (event.key == Key.Menu || event.key == Key.F1)) {
                        showControlCenter = !showControlCenter
                        true
                    } else false
                }
                .padding(horizontal = NovaDesign.ScreenMargin, vertical = NovaDesign.ScreenTopBottom),
            verticalArrangement = Arrangement.spacedBy(NovaDesign.SectionGap)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(NovaDesign.HeaderGap)) {
                Column {
                    Text("NOVA", color = NovaDesign.Primary, fontSize = NovaDesign.LogoSize, fontWeight = FontWeight.Light, letterSpacing = 7.sp)
                    Text("HOME", color = Subtle, fontSize = NovaDesign.MetadataSize, letterSpacing = 3.4.sp)
                }
                Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(NovaDesign.NavigationGap), verticalAlignment = Alignment.CenterVertically) {
                    listOf("Главная", "Приложения", "Кино").forEachIndexed { index, label ->
                        TopNavigationItem(label, selectedSection == index) {
                            selectedSection = index
                        }
                    }
                }
                NovaTvFocusableSurface(
                    onClick = { showAvatarMenu = true },
                    modifier = Modifier.size(52.dp),
                    shape = CircleShape,
                    selected = showAvatarMenu
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        ProfileAvatar(activeProfile.avatar, 36, activeProfile.avatarUri)
                    }
                }
            }

            Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(18.dp)) {
                when (selectedSection) {
                    0 -> {
                        val lastOpenedPackage = selectRecentPackage(
                            recentPackages = activeProfile.recentPackages,
                            installedPackages = apps.mapTo(hashSetOf()) { it.packageName },
                            hiddenPackages = activeProfile.hiddenApps
                        )
                        val lastOpenedApp = lastOpenedPackage?.let { packageName ->
                            apps.firstOrNull { it.packageName == packageName }
                        }
                        HomeHero(
                            backdrop = homeBackdrop,
                            recentApp = lastOpenedApp,
                            onOpenApps = { selectedSection = 1 },
                            onOpenCinema = { selectedSection = 2 },
                            onResumeApp = { app -> launchAndRemember(app) }
                        )
                        val favorites = apps.filter { it.packageName in activeProfile.favorites && it.packageName !in activeProfile.hiddenApps }
                        if (showFavoritesWidget) {
                            HomeSectionHeading("Избранное", "${favorites.size} ПРИЛОЖЕНИЙ")
                            if (favorites.isEmpty()) {
                                EmptyPanel("Добавьте любимые приложения", "Нажмите на звёздочку в библиотеке — они появятся здесь.")
                            } else {
                                AppRail(favorites, activeProfile.favorites,
                                    onLaunch = { launchAndRemember(it) },
                                    onFavorite = { app -> toggleFavorite(activeProfile, app) { updated -> persistProfiles(profiles.map { if (it.id == updated.id) updated else it }) } })
                            }
                        }
                        val recentApps = activeProfile.recentPackages.mapNotNull { packageName -> apps.firstOrNull { it.packageName == packageName } }
                        if (showRecentWidget && recentApps.isNotEmpty()) {
                            HomeSectionHeading("Недавно открывали", "ВАША ИСТОРИЯ")
                            AppRail(recentApps, activeProfile.favorites,
                                onLaunch = { launchAndRemember(it) },
                                onFavorite = { app -> toggleFavorite(activeProfile, app) { updated -> persistProfiles(profiles.map { if (it.id == updated.id) updated else it }) } })
                        }
                        val recentlyInstalled = apps.filter { it.firstInstalledAt > 0L }.sortedByDescending { it.firstInstalledAt }.take(8)
                        if (showInstalledWidget && recentlyInstalled.isNotEmpty()) {
                            HomeSectionHeading("Недавно установлены", "НОВЫЕ ПРИЛОЖЕНИЯ")
                            AppRail(recentlyInstalled, activeProfile.favorites,
                                onLaunch = { launchAndRemember(it) },
                                onFavorite = { app -> toggleFavorite(activeProfile, app) { updated -> persistProfiles(profiles.map { if (it.id == updated.id) updated else it }) } })
                        }
                        if (showDeviceWidget) {
                            HomeSectionHeading("Устройство", "СОСТОЯНИЕ СИСТЕМЫ")
                            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                                MetricCard("ОПЕРАТИВНАЯ ПАМЯТЬ", formatBytes(facts.ramAvailable), "Свободно", Modifier.weight(1f))
                                MetricCard("ХРАНИЛИЩЕ", formatBytes(facts.free), "Свободно", Modifier.weight(1f))
                            }
                        }
                        if (apps.isNotEmpty()) {
                            HomeSectionHeading("Все приложения", "БИБЛИОТЕКА")
                            AppRail(
                                apps.filter { it.packageName !in activeProfile.hiddenApps }.take(12),
                                activeProfile.favorites,
                                onLaunch = { launchAndRemember(it) },
                                onFavorite = { app -> toggleFavorite(activeProfile, app) { updated -> persistProfiles(profiles.map { if (it.id == updated.id) updated else it }) } }
                            )
                        } else if (initialLoadComplete) {
                            EmptyPanel("Приложения не найдены", "На этом устройстве пока нет приложений с доступным запуском.")
                        }
                    }
                    1 -> {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Приложения", fontSize = NovaDesign.SectionTitleSize, fontWeight = FontWeight.Light, letterSpacing = (-1.4).sp, modifier = Modifier.weight(1f))
                            Button(onClick = { openApk.launch(arrayOf("application/vnd.android.package-archive")) }) { Text("Установить APK") }
                        }
                        OutlinedTextField(
                            value = search,
                            onValueChange = { search = it },
                            label = { Text("Найти приложение") },
                            placeholder = { Text("Название или имя пакета") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(9.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AppLibraryFilter.values().forEach { filter ->
                                val count = when (filter) {
                                    AppLibraryFilter.ALL -> apps.count { it.packageName !in activeProfile.hiddenApps }
                                    AppLibraryFilter.FAVORITES -> apps.count { it.packageName in activeProfile.favorites && it.packageName !in activeProfile.hiddenApps }
                                    AppLibraryFilter.USER -> apps.count { !it.isSystem && it.packageName !in activeProfile.hiddenApps }
                                    AppLibraryFilter.SYSTEM -> apps.count { it.isSystem && it.packageName !in activeProfile.hiddenApps }
                                    AppLibraryFilter.HIDDEN -> apps.count { it.packageName in activeProfile.hiddenApps }
                                }
                                FilterChip(
                                    selected = appLibraryFilter == filter,
                                    onClick = { appLibraryFilter = filter },
                                    label = { Text("${filter.title}  $count", maxLines = 1) }
                                )
                            }
                            Spacer(Modifier.weight(1f))
                            TextButton(onClick = { appSortDescending = !appSortDescending }) {
                                Text(if (appSortDescending) "Я — А" else "А — Я", color = Accent)
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                when (appLibraryFilter) {
                                    AppLibraryFilter.ALL -> "ВСЯ БИБЛИОТЕКА"
                                    AppLibraryFilter.FAVORITES -> "ВАШЕ ИЗБРАННОЕ"
                                    AppLibraryFilter.USER -> "ПОЛЬЗОВАТЕЛЬСКИЕ ПРИЛОЖЕНИЯ"
                                    AppLibraryFilter.SYSTEM -> "СИСТЕМНЫЕ ПРИЛОЖЕНИЯ"
                                    AppLibraryFilter.HIDDEN -> "СКРЫТЫЕ ПРИЛОЖЕНИЯ"
                                },
                                color = Subtle,
                                fontSize = NovaDesign.MetadataSize,
                                letterSpacing = 1.6.sp,
                                modifier = Modifier.weight(1f)
                            )
                            Text("${apps.size} доступно", color = Subtle, fontSize = NovaDesign.MetadataSize)
                        }
                        val matchingApps = apps.filter { app ->
                            val matchesSearch = app.label.contains(search, true) || app.packageName.contains(search, true)
                            val isHidden = app.packageName in activeProfile.hiddenApps
                            val matchesFilter = when (appLibraryFilter) {
                                AppLibraryFilter.ALL -> !isHidden
                                AppLibraryFilter.FAVORITES -> app.packageName in activeProfile.favorites && !isHidden
                                AppLibraryFilter.USER -> !app.isSystem && !isHidden
                                AppLibraryFilter.SYSTEM -> app.isSystem && !isHidden
                                AppLibraryFilter.HIDDEN -> isHidden
                            }
                            matchesSearch && matchesFilter
                        }
                        val visibleApps = if (appSortDescending) {
                            matchingApps.sortedByDescending { it.label.lowercase() }
                        } else {
                            matchingApps.sortedBy { it.label.lowercase() }
                        }
                        AppGrid(
                            visibleApps,
                            activeProfile.favorites,
                            activeProfile.compactCards,
                            onLaunch = { launchAndRemember(it) },
                            onFavorite = { app -> toggleFavorite(activeProfile, app) { updated -> persistProfiles(profiles.map { if (it.id == updated.id) updated else it }) } },
                            onManage = { manageApp = it },
                            hiddenApps = activeProfile.hiddenApps
                        )
                    }
                    2 -> {
                        CinemaScreen(context = context, onStatus = { status = it })
                    }
                    3 -> {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Профили", fontSize = NovaDesign.SectionTitleSize, fontWeight = FontWeight.Light, letterSpacing = (-1.4).sp, modifier = Modifier.weight(1f))
                            Button(onClick = { newProfileName = ""; showCreateProfile = true }) { Text("Добавить профиль") }
                        }
                        Text("Персональные пространства с собственным избранным, историей и настройками главного экрана.", color = Subtle, fontSize = NovaDesign.BodySize)
                        Surface(
                            onClick = {
                                val updated = activeProfile.copy(compactCards = !activeProfile.compactCards)
                                persistProfiles(profiles.map { if (it.id == updated.id) updated else it })
                                status = if (updated.compactCards) "Для профиля включены компактные карточки." else "Для профиля включены обычные карточки."
                            },
                            modifier = Modifier.fillMaxWidth().focusable(),
                            shape = RoundedCornerShape(NovaDesign.RadiusMedium),
                            color = NovaDesign.SurfaceRaised,
                            border = androidx.compose.foundation.BorderStroke(1.dp, PanelBorder)
                        ) {
                            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text("Плотность карточек", color = NovaDesign.Primary, fontSize = NovaDesign.BodySize, fontWeight = FontWeight.SemiBold)
                                    Text("Настройка сохраняется отдельно для каждого профиля", color = Subtle, fontSize = NovaDesign.MetadataSize)
                                }
                                Text(if (activeProfile.compactCards) "КОМПАКТНАЯ" else "ОБЫЧНАЯ", color = Accent, fontSize = NovaDesign.MetadataSize)
                            }
                        }
                        profiles.forEach { profile ->
                            NovaTvFocusableSurface(
                                onClick = { switchProfile(profile) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(NovaDesign.RadiusLarge),
                                selected = profile.id == activeId
                            ) {
                                Row(
                                    Modifier.padding(horizontal = 26.dp, vertical = 24.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(18.dp)
                                ) {
                                    ProfileAvatar(profile.avatar, 62, profile.avatarUri)
                                    Column(Modifier.weight(1f)) {
                                        Text(profile.name, color = if (profile.id == activeId) NovaDesign.FocusText else NovaDesign.Primary, fontSize = NovaDesign.HeadingSize, fontWeight = FontWeight.Medium)
                                        Text("${if (profile.isChild) "Детский профиль" else "Основной профиль"} · ${profile.favorites.size} избранных · ${profile.age?.let { "$it лет" } ?: "возраст не указан"}", color = if (profile.id == activeId) NovaDesign.FocusText.copy(alpha = 0.72f) else NovaDesign.Secondary, fontSize = NovaDesign.MetadataSize)
                                    }
                                    if (profile.id == activeId) Text("АКТИВНЫЙ", color = NovaDesign.FocusText, fontSize = NovaDesign.MetadataSize, letterSpacing = 1.4.sp)
                                    TextButton(onClick = { editingProfile = profile; profileAgeInput = profile.age?.toString() ?: ""; profileGenderInput = profile.gender }) { Text("Изменить") }
                                    if (profiles.size > 1) TextButton(onClick = { showProfileDelete = profile }) { Text("Удалить") }
                                }
                            }
                        }
                        EmptyPanel("Изоляция данных", "На обычной прошивке профили разделяют только данные NOVA. Для отдельных данных приложений потребуется поддержка пользователей на уровне будущей NOVA OS.")
                    }
                    else -> {
                        Text("Настройки", fontSize = NovaDesign.SectionTitleSize, fontWeight = FontWeight.Light, letterSpacing = (-1.4).sp)
                        Text("Управляйте NOVA и возможностями телевизора в одном месте.", color = Subtle, fontSize = NovaDesign.BodySize)
                        Text("ВИДЖЕТЫ ГЛАВНОГО ЭКРАНА", color = Subtle, fontSize = NovaDesign.MetadataSize, letterSpacing = 1.5.sp)
                        listOf(
                            Triple("Избранное", showFavoritesWidget, { value: Boolean -> showFavoritesWidget = value; prefs.edit().putBoolean("widget_${activeId}_favorites", value).apply() }),
                            Triple("Недавно открывали", showRecentWidget, { value: Boolean -> showRecentWidget = value; prefs.edit().putBoolean("widget_${activeId}_recent", value).apply() }),
                            Triple("Недавно установлены", showInstalledWidget, { value: Boolean -> showInstalledWidget = value; prefs.edit().putBoolean("widget_${activeId}_installed", value).apply() }),
                            Triple("Состояние устройства", showDeviceWidget, { value: Boolean -> showDeviceWidget = value; prefs.edit().putBoolean("widget_${activeId}_device", value).apply() })
                        ).forEach { (label, checked, change) ->
                            NovaTvFocusableSurface(
                                onClick = { change(!checked) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(NovaDesign.RadiusSmall),
                                selected = checked
                            ) {
                                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text(label, color = if (checked) NovaDesign.FocusText else NovaDesign.Primary, modifier = Modifier.weight(1f), fontSize = NovaDesign.BodySize)
                                    Text(if (checked) "ВКЛЮЧЕНО" else "ВЫКЛЮЧЕНО", color = if (checked) NovaDesign.FocusText else NovaDesign.Secondary, fontSize = NovaDesign.MetadataSize)
                                }
                            }
                        }
                        Text("ВНЕШНИЙ ВИД ГЛАВНОГО ЭКРАНА", color = Subtle, fontSize = NovaDesign.MetadataSize, letterSpacing = 1.5.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            listOf("Графит", "Рассвет", "Туман", "Ночь").forEachIndexed { index, title ->
                                Surface(
                                    onClick = {
                                        homeBackdrop = index
                                        prefs.edit().putInt("home_backdrop_$activeId", index).apply()
                                        status = "Оформление главного экрана изменено: $title."
                                    },
                                    modifier = Modifier.weight(1f).height(54.dp).focusable(),
                                    shape = RoundedCornerShape(NovaDesign.RadiusMedium),
                                    color = if (homeBackdrop == index) NovaDesign.SurfaceSoft else Steel,
                                    border = androidx.compose.foundation.BorderStroke(1.dp, if (homeBackdrop == index) Accent else PanelBorder)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(title, color = NovaDesign.Primary, fontSize = NovaDesign.CaptionSize, fontWeight = if (homeBackdrop == index) FontWeight.SemiBold else FontWeight.Normal)
                                    }
                                }
                            }
                        }
                        SettingPanel("ОБОЛОЧКА", "NOVA Home 0.32.0", "Единый центр управления, диагностики и персонализации")
                        MaintenanceCenter(
                            context = context,
                            totalStorageBytes = facts.total,
                            availableStorageBytes = facts.free,
                            totalRamBytes = facts.ramTotal,
                            availableRamBytes = facts.ramAvailable,
                            launchableAppCount = apps.size,
                            refreshing = networkLoading,
                            onRefresh = {
                                refreshScope.launch {
                                    networkLoading = true
                                    val refreshed = withContext(Dispatchers.IO) {
                                        collectFacts(context) to discoverApps(context)
                                    }
                                    facts = refreshed.first
                                    apps = refreshed.second
                                    networkLoading = false
                                    status = "Диагностика устройства обновлена."
                                }
                            },
                            onStatus = { status = it }
                        )
                        SettingPanel("АКТИВНЫЙ ПРОФИЛЬ", activeProfile.name, "Избранное хранится отдельно для каждого профиля")
                        SettingPanel("УСТРОЙСТВО", "NOVA", "${facts.brand} ${facts.model}")
                        SettingPanel("ПАСПОРТ УСТРОЙСТВА", "${facts.brand} ${facts.model}", "Android ${facts.android} · API ${facts.api} · ${facts.resolution} · ${facts.abis}")
                        Column(
                            Modifier.fillMaxWidth().background(NovaDesign.SurfaceRaised, RoundedCornerShape(NovaDesign.RadiusMedium)).border(1.dp, PanelBorder, RoundedCornerShape(NovaDesign.RadiusMedium)).padding(22.dp),
                            verticalArrangement = Arrangement.spacedBy(9.dp)
                        ) {
                            Text("ПРОВЕРКА СЕТИ", color = Subtle, fontSize = NovaDesign.MetadataSize, letterSpacing = 1.5.sp)
                            Text(networkSnapshot?.summary ?: "Проверка ещё не запускалась", color = NovaDesign.Primary, fontSize = NovaDesign.HeadingSize, fontWeight = FontWeight.Medium)
                            Text(
                                networkSnapshot?.let { "${it.transport} · ${if (it.metered) "лимитное подключение" else "без признака лимитного подключения"} · адреса: ${it.localAddresses.joinToString().ifBlank { "не предоставлены" }}" }
                                    ?: "NOVA проверит активное подключение средствами Android без отправки тестового трафика.",
                                color = Subtle, fontSize = NovaDesign.MetadataSize
                            )
                            Button(
                                onClick = {
                                    refreshScope.launch {
                                        networkLoading = true
                                        networkSnapshot = withContext(Dispatchers.IO) { inspectNetwork(context) }
                                        networkLoading = false
                                        status = networkSnapshot?.summary ?: "Проверка сети завершена."
                                    }
                                },
                                enabled = !networkLoading
                            ) { Text(if (networkLoading) "Проверяем…" else "Проверить подключение") }
                        }
                        val capabilityMatrix = app.nova.tv.core.model.NovaCapabilityMatrix.forStockAndroid(
                            speechRecognitionAvailable = false,
                            canInspectAppPermissions = true,
                            localNetworkAvailable = networkSnapshot?.connected == true
                        )
                        val readyCapabilities = capabilityMatrix.values.count { it.state == app.nova.tv.core.model.CapabilityState.AVAILABLE }
                        SettingPanel("ВОЗМОЖНОСТИ NOVA", "$readyCapabilities из 18 доступны", "Остальные зависят от прошивки, разрешений или будущей NOVA OS. Это оценка платформы, а не отметка о завершённой разработке.")
                        SettingPanel("СИСТЕМА", "Android ${facts.android} · API ${facts.api}", "Производитель: ${facts.brand} · платформа: ${facts.platform}")
                        SettingPanel("ЭКРАН", facts.resolution, "Текущее логическое разрешение экрана")
                        SettingPanel("ПРОЦЕССОР / ПЛАТФОРМА", facts.hardware, "Архитектуры устройства: ${facts.abis}")
                        SettingPanel("ОПЕРАТИВНАЯ ПАМЯТЬ", formatBytes(facts.ramAvailable) + " свободно", "${formatBytes(facts.ramTotal)} всего")
                        SettingPanel("ХРАНИЛИЩЕ", formatBytes(facts.free) + " доступно", "${formatBytes(facts.total)} общий объём раздела данных")
                        SettingPanel("ПЛАТФОРМА", facts.platform, "ABI устройства: ${facts.abis}. В APK включены armeabi-v7a, arm64-v8a, x86 и x86_64.")
                        SettingPanel("ВОЗМОЖНОСТИ ТЕЛЕВИЗОРА", "Проверка функций Android", deviceFeatureSummary(context))
                        SettingPanel("ГЛАВНЫЙ ЭКРАН ANDROID", "Проверка обработчиков HOME", homeRoleSummary(context))
                        Text("БЫСТРЫЙ ДОСТУП К НАСТРОЙКАМ УСТРОЙСТВА", color = Subtle, fontSize = NovaDesign.MetadataSize, letterSpacing = 1.5.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            SettingsShortcut("Wi-Fi", Settings.ACTION_WIFI_SETTINGS, Modifier.weight(1f), context) { status = it }
                            SettingsShortcut("Экран", Settings.ACTION_DISPLAY_SETTINGS, Modifier.weight(1f), context) { status = it }
                            SettingsShortcut("Звук", Settings.ACTION_SOUND_SETTINGS, Modifier.weight(1f), context) { status = it }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            SettingsShortcut("Память", Settings.ACTION_INTERNAL_STORAGE_SETTINGS, Modifier.weight(1f), context) { status = it }
                            SettingsShortcut("Приложения", Settings.ACTION_APPLICATION_SETTINGS, Modifier.weight(1f), context) { status = it }
                            SettingsShortcut("Все настройки", Settings.ACTION_SETTINGS, Modifier.weight(1f), context) { status = it }
                        }
                        SettingPanel("ПРИЛОЖЕНИЯ", "${apps.size} доступно для запуска", "Список формируется из приложений с доступной точкой запуска")
                        Column(
                            Modifier.fillMaxWidth().background(NovaDesign.SurfaceRaised, RoundedCornerShape(NovaDesign.RadiusMedium)).padding(22.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("НАЗНАЧИТЬ ГЛАВНЫМ ЭКРАНОМ", color = Accent, fontSize = NovaDesign.MetadataSize, letterSpacing = 1.5.sp)
                            Text("Если прошивка предоставляет стандартный выбор главного экрана, здесь можно открыть его и назначить NOVA. Доступность этого раздела зависит от модели и версии прошивки.", color = Subtle, fontSize = NovaDesign.CaptionSize)
                            SettingsShortcut("Выбрать главный экран", "android.settings.HOME_SETTINGS", Modifier.fillMaxWidth(), context) { status = it }
                            SettingsShortcut("Приложения по умолчанию", Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS, Modifier.fillMaxWidth(), context) { status = it }
                        }
                        Column(
                            Modifier.fillMaxWidth().background(NovaDesign.SurfaceRaised, RoundedCornerShape(NovaDesign.RadiusMedium)).border(1.dp, PanelBorder, RoundedCornerShape(NovaDesign.RadiusMedium)).padding(22.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("РЕЗЕРВНАЯ КОПИЯ НАСТРОЕК", color = Accent, fontSize = NovaDesign.MetadataSize, letterSpacing = 1.5.sp)
                            Text("Профили, избранное, скрытые приложения и параметры главного экрана.", color = Subtle, fontSize = NovaDesign.CaptionSize)
                            Text("Перед восстановлением NOVA проверяет версию формата и контрольную сумму SHA-256. Системные настройки Android и данные сторонних приложений не входят в копию.", color = Subtle, fontSize = NovaDesign.MetadataSize)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(onClick = { exportBackup.launch("NOVA-Home-settings.json") }, enabled = !backupBusy, modifier = Modifier.weight(1f)) { Text("Создать копию", fontSize = NovaDesign.MetadataSize) }
                                OutlinedButton(onClick = { importBackup.launch(arrayOf("application/json", "text/*")) }, enabled = !backupBusy, modifier = Modifier.weight(1f)) { Text("Восстановить", fontSize = NovaDesign.MetadataSize) }
                            }
                        }
                        Column(
                            Modifier.fillMaxWidth().background(NovaDesign.SurfaceRaised, RoundedCornerShape(NovaDesign.RadiusMedium)).padding(22.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("УСТАНОВКА APK", color = Accent, fontSize = NovaDesign.MetadataSize, letterSpacing = 1.5.sp)
                            Text("Выбор APK открывает штатный установщик Android. Установка требует подтверждения пользователя и, возможно, разрешения на установку из выбранного источника.", color = Subtle, fontSize = NovaDesign.CaptionSize)
                            Button(onClick = { openApk.launch(arrayOf("application/vnd.android.package-archive")) }) { Text("Выбрать APK") }
                        }
                    }
                }

                Spacer(Modifier.weight(1f, fill = false))
                Text(status, color = Subtle, fontSize = NovaDesign.MetadataSize, maxLines = 2)
            }
        }
    }

    pendingBackup?.let { backup ->
        AlertDialog(
            containerColor = NovaDesign.Surface,
            titleContentColor = NovaDesign.Primary,
            textContentColor = NovaDesign.Secondary,
            onDismissRequest = { pendingBackup = null },
            title = { Text("Восстановить настройки NOVA?") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Файл прошёл проверку целостности.")
                    Text("Параметров: ${backup.preferenceCount}", color = Subtle, fontSize = NovaDesign.CaptionSize)
                    Text("Дата создания: ${java.text.DateFormat.getDateTimeInstance().format(java.util.Date(backup.createdAtEpochMillis))}", color = Subtle, fontSize = NovaDesign.CaptionSize)
                    Text("Текущие настройки NOVA будут заменены содержимым копии. Системные настройки и приложения не затрагиваются.", color = Subtle, fontSize = NovaDesign.CaptionSize)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val result = runCatching { restoreSettingsBackup(context, backup) }
                    result.onSuccess {
                        pendingBackup = null
                        status = "Настройки восстановлены. Перезапускаем NOVA для применения."
                        (context as? Activity)?.recreate()
                    }.onFailure { status = "Восстановление не выполнено: ${it.message ?: "ошибка"}" }
                }) { Text("Восстановить") }
            },
            dismissButton = { TextButton(onClick = { pendingBackup = null }) { Text("Отмена") } }
        )
    }

    editingProfile?.let { profile ->
        AlertDialog(
            containerColor = NovaDesign.Surface,
            titleContentColor = NovaDesign.Primary,
            textContentColor = NovaDesign.Secondary,
            onDismissRequest = { editingProfile = null },
            title = { Text("Профиль «${profile.name}»") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    ProfileAvatar(profile.avatar, 76, profile.avatarUri)
                    OutlinedTextField(value = profileAgeInput, onValueChange = { profileAgeInput = it.filter(Char::isDigit).take(3) }, label = { Text("Возраст") }, singleLine = true)
                    OutlinedTextField(value = profileGenderInput, onValueChange = { profileGenderInput = it.take(24) }, label = { Text("Пол (по желанию)") }, singleLine = true)
                    TextButton(onClick = { chooseProfilePhoto.launch(arrayOf("image/*")) }) { Text("Выбрать фотографию") }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val age = profileAgeInput.toIntOrNull()?.takeIf { it in 1..120 }
                    val updated = profile.copy(age = age, gender = profileGenderInput.trim())
                    persistProfiles(profiles.map { if (it.id == updated.id) updated else it })
                    editingProfile = null
                    status = "Настройки профиля сохранены."
                }) { Text("Сохранить") }
            },
            dismissButton = { TextButton(onClick = { editingProfile = null }) { Text("Отмена") } }
        )
    }

    if (showCreateProfile) {
        AlertDialog(
            containerColor = NovaDesign.Surface,
            titleContentColor = NovaDesign.Primary,
            textContentColor = NovaDesign.Secondary,
            onDismissRequest = { showCreateProfile = false },
            title = { Text("Новый профиль") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = newProfileName,
                        onValueChange = { newProfileName = it.take(24) },
                        label = { Text("Имя профиля") },
                        singleLine = true
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = newProfileIsChild, onCheckedChange = { newProfileIsChild = it })
                        Text("Детский профиль")
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val name = newProfileName.trim()
                    if (name.isNotEmpty()) {
                        val profile = HomeProfile(UUID.randomUUID().toString(), name, name.take(1).uppercase(), emptySet(), isChild = newProfileIsChild)
                        persistProfiles(profiles + profile)
                        switchProfile(profile)
                        newProfileIsChild = false
                        showCreateProfile = false
                    }
                }, enabled = newProfileName.trim().isNotEmpty()) { Text("Создать") }
            },
            dismissButton = { TextButton(onClick = { showCreateProfile = false }) { Text("Отмена") } }
        )
    }

    manageApp?.let { app ->
        AlertDialog(
            containerColor = NovaDesign.Surface,
            titleContentColor = NovaDesign.Primary,
            textContentColor = NovaDesign.Secondary,
            onDismissRequest = { manageApp = null },
            title = { Text(app.label) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(app.packageName, color = Subtle, fontSize = NovaDesign.CaptionSize)
                    Text(appVersionLabel(context, app.packageName), color = Subtle, fontSize = NovaDesign.MetadataSize)
                    Text(if (app.isSystem) "Системное приложение" else "Пользовательское приложение", color = Subtle, fontSize = NovaDesign.MetadataSize)
                    Text(
                        if (app.isSystem) "Системное приложение. NOVA не предлагает удаление системных компонентов."
                        else "Управление передаётся системным настройкам Android. Удаление потребует отдельного подтверждения.",
                        fontSize = NovaDesign.BodySize
                    )
                }
            },
            confirmButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(onClick = {
                        val wasHidden = app.packageName in activeProfile.hiddenApps
                        val updated = if (wasHidden) activeProfile.copy(hiddenApps = activeProfile.hiddenApps - app.packageName) else activeProfile.copy(hiddenApps = activeProfile.hiddenApps + app.packageName)
                        persistProfiles(profiles.map { if (it.id == updated.id) updated else it })
                        status = if (wasHidden) "Приложение возвращено в библиотеку NOVA." else "Приложение скрыто только в профиле «${activeProfile.name}». Оно осталось установленным."
                        manageApp = null
                    }) { Text(if (app.packageName in activeProfile.hiddenApps) "Показать" else "Скрыть") }
                    TextButton(onClick = {
                        openAppDetails(context, app) { status = it }
                        manageApp = null
                    }) { Text("Сведения") }
                    if (!app.isSystem) {
                        TextButton(onClick = {
                            requestAppUninstall(context, app) { status = it }
                            manageApp = null
                        }) { Text("Удалить") }
                    }
                }
            },
            dismissButton = { TextButton(onClick = { manageApp = null }) { Text("Закрыть") } }
        )
    }

            if (showAvatarMenu) {
                AvatarNavigationOverlay(
                    activeProfile = activeProfile,
                    selectedSection = selectedSection,
                    onDismiss = { showAvatarMenu = false },
                    onNavigate = { destination ->
                        showAvatarMenu = false
                        when (destination) {
                            "Поиск" -> {
                                globalSearch = ""
                                showGlobalSearch = true
                            }
                            "Профиль" -> selectedSection = 3
                            else -> selectedSection = when (destination) {
                                "Главная" -> 0
                                "Приложения" -> 1
                                "Кино" -> 2
                                "Настройки", "Центр обслуживания" -> 4
                                else -> selectedSection
                            }
                        }
                    }
                )
            }

    if (showGlobalSearch) {
        AlertDialog(
            containerColor = NovaDesign.Surface,
            titleContentColor = NovaDesign.Primary,
            textContentColor = NovaDesign.Secondary,
            onDismissRequest = { showGlobalSearch = false },
            title = { Text("Поиск NOVA", fontSize = NovaDesign.HeadingSize, fontWeight = FontWeight.SemiBold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    OutlinedTextField(value = globalSearch, onValueChange = { globalSearch = it }, singleLine = true, label = { Text("Приложения, профили и разделы") })
                    val query = globalSearch.trim()
                    val appResults = if (query.isBlank()) emptyList() else apps.filter { it.label.contains(query, true) || it.packageName.contains(query, true) }.take(6)
                    val destinations = listOf(
                        Triple("Главная", "дом избранное виджеты", 0),
                        Triple("Приложения", "библиотека установленные программы apk", 1),
                        Triple("Профили", "пользователи детский гостевой", 3),
                        Triple("Настройки и центр обслуживания", "настройки обслуживание диагностика память хранилище устройство паспорт система", 4),
                        Triple("Сеть и подключение", "сеть wifi интернет ethernet", 4),
                        Triple("Резервная копия", "резерв копия восстановление backup", 4)
                    )
                    val destinationResults = if (query.isBlank()) destinations.take(4) else destinations.filter { it.first.contains(query, true) || it.second.contains(query, true) }
                    val profileResults = if (query.isBlank()) emptyList() else profiles.filter { it.name.contains(query, true) }.take(3)
                    if (appResults.isNotEmpty()) {
                        Text("ПРИЛОЖЕНИЯ", color = Subtle, fontSize = NovaDesign.MetadataSize, letterSpacing = 1.4.sp)
                        appResults.forEach { app -> TextButton(onClick = { showGlobalSearch = false; launchAndRemember(app) }) { Text(app.label, color = NovaDesign.Primary) } }
                    }
                    if (profileResults.isNotEmpty()) {
                        Text("ПРОФИЛИ", color = Subtle, fontSize = NovaDesign.MetadataSize, letterSpacing = 1.4.sp)
                        profileResults.forEach { profile ->
                            TextButton(onClick = { switchProfile(profile); selectedSection = 3; showGlobalSearch = false }) {
                                Text(profile.name, color = NovaDesign.Primary)
                            }
                        }
                    }
                    if (destinationResults.isNotEmpty()) {
                        Text("РАЗДЕЛЫ И ДЕЙСТВИЯ", color = Subtle, fontSize = NovaDesign.MetadataSize, letterSpacing = 1.4.sp)
                        destinationResults.forEach { destination ->
                            TextButton(onClick = { selectedSection = destination.third; showGlobalSearch = false; globalSearch = "" }) {
                                Text(destination.first, color = NovaDesign.Primary)
                            }
                        }
                    }
                    if (query.isNotBlank() && appResults.isEmpty() && profileResults.isEmpty() && destinationResults.isEmpty()) {
                        Text("Ничего не найдено. Поиск по фильмам и содержимому сервисов появится после подключения каталогов.", color = Subtle, fontSize = NovaDesign.CaptionSize)
                    } else if (query.isBlank()) {
                        Text("Поиск охватывает установленные приложения, профили и разделы NOVA.", color = Subtle, fontSize = NovaDesign.MetadataSize)
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showGlobalSearch = false }) { Text("Закрыть") } }
        )
    }

    if (showControlCenter) {
        AlertDialog(
            containerColor = NovaDesign.Surface,
            titleContentColor = NovaDesign.Primary,
            textContentColor = NovaDesign.Secondary,
            onDismissRequest = { showControlCenter = false },
            title = {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("Центр управления", fontSize = NovaDesign.HeadingSize, fontWeight = FontWeight.SemiBold)
                    Text("БЫСТРЫЕ ДЕЙСТВИЯ NOVA", color = Subtle, fontSize = NovaDesign.MetadataSize, letterSpacing = 1.5.sp)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SettingsShortcut("Сеть", Settings.ACTION_WIFI_SETTINGS, Modifier.weight(1f), context) { status = it; showControlCenter = false }
                        SettingsShortcut("Экран", Settings.ACTION_DISPLAY_SETTINGS, Modifier.weight(1f), context) { status = it; showControlCenter = false }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SettingsShortcut("Звук", Settings.ACTION_SOUND_SETTINGS, Modifier.weight(1f), context) { status = it; showControlCenter = false }
                        SettingsShortcut("Все настройки", Settings.ACTION_SETTINGS, Modifier.weight(1f), context) { status = it; showControlCenter = false }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MetricCard("ПАМЯТЬ", formatBytes(facts.ramAvailable), "Свободно из ${formatBytes(facts.ramTotal)}", Modifier.weight(1f))
                        MetricCard("ХРАНИЛИЩЕ", formatBytes(facts.free), "Свободно из ${formatBytes(facts.total)}", Modifier.weight(1f))
                    }
                    Text("Устройство: NOVA · ${facts.platform}", color = Subtle, fontSize = NovaDesign.MetadataSize)
                }
            },
            confirmButton = {
                TextButton(onClick = { showControlCenter = false }) { Text("Готово") }
            }
        )
    }

    showProfileDelete?.let { profile ->
        AlertDialog(
            containerColor = NovaDesign.Surface,
            titleContentColor = NovaDesign.Primary,
            textContentColor = NovaDesign.Secondary,
            onDismissRequest = { showProfileDelete = null },
            title = { Text("Удалить профиль?") },
            text = { Text("Профиль «${profile.name}» и его избранное будут удалены из NOVA Home.") },
            confirmButton = {
                TextButton(onClick = {
                    val remaining = profiles.filterNot { it.id == profile.id }
                    persistProfiles(remaining)
                    if (activeId == profile.id) switchProfile(remaining.first())
                    showProfileDelete = null
                }) { Text("Удалить") }
            },
            dismissButton = { TextButton(onClick = { showProfileDelete = null }) { Text("Отмена") } }
        )
    }
}

@Composable
private fun AvatarNavigationOverlay(
    activeProfile: HomeProfile,
    selectedSection: Int,
    onDismiss: () -> Unit,
    onNavigate: (String) -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            Modifier.fillMaxSize().background(NovaDesign.Overlay),
            contentAlignment = Alignment.CenterStart
        ) {
            Column(
                Modifier.fillMaxHeight().width(416.dp)
                    .background(NovaDesign.Canvas)
                    .padding(start = 38.dp, end = 34.dp, top = 38.dp, bottom = 30.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("NOVA", color = NovaDesign.Primary, fontSize = 27.sp, fontWeight = FontWeight.Light, letterSpacing = 7.sp)
                Text("ВАШЕ ПРОСТРАНСТВО", color = NovaDesign.Muted, fontSize = 10.sp, letterSpacing = 2.4.sp)
                Spacer(Modifier.height(22.dp))
                NovaTvFocusableSurface(
                    onClick = { onNavigate("Профиль") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(NovaDesign.RadiusMedium)
                ) {
                    Row(
                        Modifier.padding(horizontal = 16.dp, vertical = 18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        ProfileAvatar(activeProfile.avatar, 52, activeProfile.avatarUri)
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(activeProfile.name, color = NovaDesign.Primary, fontSize = NovaDesign.HeadingSize, fontWeight = FontWeight.Medium)
                            Text("УПРАВЛЕНИЕ ПРОФИЛЕМ", color = NovaDesign.Secondary, fontSize = NovaDesign.MetadataSize, letterSpacing = 1.2.sp)
                        }
                    }
                }
                Spacer(Modifier.height(24.dp))
                Box(Modifier.fillMaxWidth().height(1.dp).background(NovaDesign.Divider))
                Spacer(Modifier.height(12.dp))
                Text("РАЗДЕЛЫ", color = NovaDesign.Muted, fontSize = 10.sp, letterSpacing = 2.sp)
                listOf("Главная", "Приложения", "Кино", "Поиск", "Профиль", "Настройки", "Центр обслуживания").forEach { destination ->
                    val selected = when (destination) {
                        "Главная" -> selectedSection == 0
                        "Приложения" -> selectedSection == 1
                        "Кино" -> selectedSection == 2
                        "Профиль" -> selectedSection == 3
                        "Настройки", "Центр обслуживания" -> selectedSection == 4
                        else -> false
                    }
                    NavigationItem(destination, selected) { onNavigate(destination) }
                }
                Spacer(Modifier.weight(1f))
                Box(Modifier.fillMaxWidth().height(1.dp).background(NovaDesign.Divider))
                Spacer(Modifier.height(8.dp))
                Text("NOVA HOME  ·  TV", color = NovaDesign.Muted, fontSize = 10.sp, letterSpacing = 1.8.sp)
            }
        }
    }
}

@Composable
private fun HomeSectionHeading(title: String, detail: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(title, color = NovaDesign.Primary, fontSize = NovaDesign.HeadingSize, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
        Text(detail, color = NovaDesign.Muted, fontSize = NovaDesign.MetadataSize, letterSpacing = 1.5.sp)
    }
}

@Composable
private fun HomeHero(
    backdrop: Int,
    recentApp: HomeApp?,
    onOpenApps: () -> Unit,
    onOpenCinema: () -> Unit,
    onResumeApp: (HomeApp) -> Unit
) {
    val palette = when (backdrop.coerceIn(0, 3)) {
        1 -> listOf(Color(0xFF34251F), Color(0xFF191719), Color(0xFF3B2924))
        2 -> listOf(Color(0xFF252B31), Color(0xFF15191E), Color(0xFF303940))
        3 -> listOf(Color(0xFF10131D), Color(0xFF080B13), Color(0xFF171D2A))
        else -> listOf(Color(0xFF17171B), Color(0xFF101014), Color(0xFF202026))
    }
    val artworkBase = when (backdrop.coerceIn(0, 3)) {
        1 -> Color(0xFF211A19)
        2 -> Color(0xFF1B2228)
        3 -> Color(0xFF0D111B)
        else -> Color(0xFF111114)
    }
    Box(
        Modifier.fillMaxWidth().height(374.dp)
            .clip(RoundedCornerShape(NovaDesign.RadiusHero))
            .background(Brush.horizontalGradient(palette))
    ) {
        HeroArtwork(Modifier.align(Alignment.CenterEnd).fillMaxHeight().fillMaxWidth(0.52f), artworkBase)
        Box(
            Modifier.fillMaxSize().background(
                Brush.horizontalGradient(
                    0f to palette.first(),
                    0.42f to palette.first().copy(alpha = 0.96f),
                    0.68f to palette[1].copy(alpha = 0.58f),
                    0.86f to palette.last().copy(alpha = 0.16f),
                    1f to Color.Transparent
                )
            )
        )
        Column(
            Modifier.align(Alignment.CenterStart).fillMaxWidth(0.62f).padding(start = 46.dp, top = 30.dp, bottom = 30.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("ВАШЕ ПРОСТРАНСТВО", color = NovaDesign.Secondary, fontSize = NovaDesign.MetadataSize, letterSpacing = 2.8.sp)
            Text(
                "Всё важное.\nНа одном экране.",
                color = NovaDesign.Primary,
                fontSize = 48.sp,
                lineHeight = 54.sp,
                fontWeight = FontWeight.Light,
                letterSpacing = (-1.8).sp
            )
            Text(
                "Фильмы, приложения и управление телевизором — в едином пространстве NOVA.",
                color = NovaDesign.Secondary,
                fontSize = NovaDesign.HeroBodySize,
                lineHeight = 24.sp,
                maxLines = 2
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                NovaTvFocusableSurface(
                    onClick = onOpenApps,
                    modifier = Modifier.height(54.dp).widthIn(min = 210.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(Modifier.padding(horizontal = 20.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Приложения", color = NovaDesign.Primary, fontSize = NovaDesign.BodySize, fontWeight = FontWeight.SemiBold)
                        Text("→", color = NovaDesign.Primary, fontSize = 20.sp)
                    }
                }
                NovaTvFocusableSurface(
                    onClick = { recentApp?.let(onResumeApp) ?: onOpenCinema() },
                    modifier = Modifier.height(54.dp).widthIn(min = 172.dp, max = 250.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        Modifier.padding(horizontal = 18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(11.dp)
                    ) {
                        if (recentApp != null) {
                            Image(
                                bitmap = recentApp.icon.asImageBitmap(),
                                contentDescription = null,
                                modifier = Modifier.size(27.dp)
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    "ПРОДОЛЖИТЬ",
                                    color = NovaDesign.Muted,
                                    fontSize = 9.sp,
                                    letterSpacing = 1.1.sp
                                )
                                Text(
                                    recentApp.label,
                                    color = NovaDesign.Primary,
                                    fontSize = NovaDesign.CaptionSize,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1
                                )
                            }
                        } else {
                            Text("NOVA Cinema", color = NovaDesign.Primary, fontSize = NovaDesign.BodySize)
                        }
                    }
                }
            }
        }
        Text(
            "NOVA",
            Modifier.align(Alignment.BottomEnd).padding(end = 34.dp, bottom = 24.dp),
            color = Color(0x66FFFFFF),
            fontSize = 12.sp,
            letterSpacing = 5.sp,
            fontWeight = FontWeight.Light
        )
    }
}

@Composable
private fun HeroArtwork(modifier: Modifier = Modifier, baseColor: Color = Color(0xFF111114)) {
    Box(
        modifier
            .clip(RoundedCornerShape(NovaDesign.RadiusHero))
            .background(baseColor)
            .border(1.dp, Color(0xFF303035), RoundedCornerShape(NovaDesign.RadiusHero))
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            // A restrained, cinematic landscape made from local vector shapes.
            // It is deliberately non-literal: no fake film poster or catalogue artwork.
            drawRect(baseColor)
            drawCircle(
                color = Color(0xFF77777D),
                radius = h * 0.17f,
                center = androidx.compose.ui.geometry.Offset(w * 0.73f, h * 0.34f)
            )
            drawCircle(
                color = Color(0xFF9A9AA0),
                radius = h * 0.19f,
                center = androidx.compose.ui.geometry.Offset(w * 0.73f, h * 0.34f),
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.dp.toPx())
            )
            val distant = androidx.compose.ui.graphics.Path().apply {
                moveTo(0f, h * 0.69f)
                lineTo(w * 0.18f, h * 0.47f)
                lineTo(w * 0.34f, h * 0.62f)
                lineTo(w * 0.52f, h * 0.42f)
                lineTo(w * 0.72f, h * 0.67f)
                lineTo(w, h * 0.48f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(distant, baseColor.copy(red = (baseColor.red + 0.13f).coerceAtMost(1f), green = (baseColor.green + 0.13f).coerceAtMost(1f), blue = (baseColor.blue + 0.13f).coerceAtMost(1f)))
            val foreground = androidx.compose.ui.graphics.Path().apply {
                moveTo(0f, h * 0.82f)
                lineTo(w * 0.24f, h * 0.65f)
                lineTo(w * 0.43f, h * 0.78f)
                lineTo(w * 0.66f, h * 0.58f)
                lineTo(w, h * 0.79f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(foreground, baseColor.copy(red = (baseColor.red + 0.06f).coerceAtMost(1f), green = (baseColor.green + 0.06f).coerceAtMost(1f), blue = (baseColor.blue + 0.06f).coerceAtMost(1f)))
            drawLine(
                Color(0xFF55555C),
                androidx.compose.ui.geometry.Offset(w * 0.06f, h * 0.88f),
                androidx.compose.ui.geometry.Offset(w * 0.94f, h * 0.88f),
                1.dp.toPx()
            )
            // Fine vertical accents add depth without turning the artwork into a UI card.
            for (index in 0..5) {
                val x = w * (0.08f + index * 0.045f)
                drawLine(
                    Color(0xFF29292F),
                    androidx.compose.ui.geometry.Offset(x, h * 0.08f),
                    androidx.compose.ui.geometry.Offset(x, h * 0.36f),
                    1.dp.toPx()
                )
            }
        }
        Box(
            Modifier.align(Alignment.BottomStart).fillMaxWidth().height(54.dp)
                .background(Color(0x66101012))
        )
    }
}

@Composable
private fun TopNavigationItem(label: String, selected: Boolean, onClick: () -> Unit) {
    var focused by remember(label) { mutableStateOf(false) }
    Column {
        NovaTvFocusableSurface(
            onClick = onClick,
            selected = false,
            modifier = Modifier,
            shape = RoundedCornerShape(NovaDesign.RadiusSmall),
            onFocusStateChanged = { focused = it }
        ) {
            Text(
                label,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                color = if (selected || focused) NovaDesign.Primary else NovaDesign.Muted,
                fontSize = NovaDesign.BodySize,
                fontWeight = if (selected || focused) FontWeight.Medium else FontWeight.Normal
            )
        }
        Box(
            Modifier
                .padding(horizontal = 16.dp)
                .fillMaxWidth()
                .height(2.dp)
                .background(if (selected) NovaDesign.Primary else Color.Transparent, RoundedCornerShape(2.dp))
        )
    }
}

@Composable
private fun AppRail(apps: List<HomeApp>, favorites: Set<String>, onLaunch: (HomeApp) -> Unit, onFavorite: (HomeApp) -> Unit) {
    androidx.compose.foundation.lazy.LazyRow(horizontalArrangement = Arrangement.spacedBy(18.dp), contentPadding = PaddingValues(horizontal = 4.dp, vertical = 12.dp)) {
        items(apps, key = { it.packageName }) { app ->
            var focused by remember(app.packageName) { mutableStateOf(false) }
            NovaTvFocusableSurface(
                onClick = { onLaunch(app) },
                modifier = Modifier.width(212.dp).height(184.dp).onFocusChanged { focused = it.isFocused },
                shape = RoundedCornerShape(NovaDesign.RadiusMedium)
            ) {
                Box(Modifier.fillMaxSize().padding(16.dp)) {
                    Surface(onClick = { onFavorite(app) }, modifier = Modifier.align(Alignment.TopEnd).size(34.dp).focusable(), shape = CircleShape, color = NovaDesign.SurfaceSoft) {
                        Box(contentAlignment = Alignment.Center) { Text(if (app.packageName in favorites) "★" else "＋", color = NovaDesign.Primary, fontSize = NovaDesign.HeroBodySize) }
                    }
                    Column(Modifier.fillMaxSize().padding(top = 8.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                        Image(app.icon.asImageBitmap(), app.label, Modifier.size(94.dp))
                        Spacer(Modifier.height(12.dp))
                        Text(app.label, color = NovaDesign.Primary, fontSize = NovaDesign.BodySize, fontWeight = FontWeight.Medium, maxLines = 1)
                    }
                }
            }
        }
    }
}

@Composable
private fun NavigationItem(label: String, selected: Boolean, onClick: () -> Unit) {
    var focused by remember(label) { mutableStateOf(false) }
    NovaTvFocusableSurface(
        onClick = onClick,
        selected = selected,
        modifier = Modifier.fillMaxWidth().onFocusChanged { focused = it.isFocused },
        shape = RoundedCornerShape(NovaDesign.RadiusSmall)
    ) {
        Text(
            label,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 16.dp),
            color = if (selected) Ink else if (focused) NovaDesign.Primary else Subtle,
            fontSize = NovaDesign.BodySize,
            fontWeight = if (selected || focused) FontWeight.SemiBold else FontWeight.Normal
        )
    }
}

private fun decodeAvatarThumbnail(context: Context, uri: Uri): Bitmap? {
    val resolver = context.contentResolver
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) } ?: return null
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

    var sampleSize = 1
    while (bounds.outWidth / sampleSize > 256 || bounds.outHeight / sampleSize > 256) {
        sampleSize *= 2
    }
    val options = BitmapFactory.Options().apply {
        inSampleSize = sampleSize
        inPreferredConfig = Bitmap.Config.ARGB_8888
    }
    return resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
}

@Composable
private fun ProfileAvatar(text: String, size: Int, avatarUri: String = "") {
    val context = LocalContext.current
    val photo by produceState<Bitmap?>(initialValue = null, avatarUri) {
        value = if (avatarUri.isBlank()) null else withContext(Dispatchers.IO) {
            runCatching { decodeAvatarThumbnail(context, Uri.parse(avatarUri)) }.getOrNull()
        }
    }
    Box(Modifier.size(size.dp).background(NovaDesign.SurfaceSoft, CircleShape), contentAlignment = Alignment.Center) {
        if (photo != null) Image(photo!!.asImageBitmap(), "Фото профиля", Modifier.fillMaxSize().clip(CircleShape))
        else Text(text.take(1).uppercase(), color = Ink, fontSize = (size / 2.4).sp, fontWeight = FontWeight.Black)
    }
}

@Composable
private fun AppGrid(
    apps: List<HomeApp>, favorites: Set<String>, compactCards: Boolean,
    onLaunch: (HomeApp) -> Unit, onFavorite: (HomeApp) -> Unit,
    onManage: (HomeApp) -> Unit, hiddenApps: Set<String>
) {
    if (apps.isEmpty()) EmptyPanel("Ничего не найдено", "Попробуйте изменить поисковый запрос или установите приложение.")
    else LazyVerticalGrid(columns = GridCells.Adaptive(minSize = 250.dp), modifier = Modifier.fillMaxWidth().heightIn(max = 520.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        items(apps, key = { it.packageName }) { app ->
            var focused by remember(app.packageName) { mutableStateOf(false) }
            NovaTvFocusableSurface(
                onClick = { onLaunch(app) },
                modifier = Modifier.height(if (compactCards) 132.dp else 176.dp).onFocusChanged { focused = it.isFocused },
                shape = RoundedCornerShape(NovaDesign.RadiusMedium)
            ) {
                Row(Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                    Image(bitmap = app.icon.asImageBitmap(), contentDescription = app.label, modifier = Modifier.size(if (compactCards) 72.dp else 104.dp))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(app.label, color = NovaDesign.Primary, fontSize = NovaDesign.HeadingSize, fontWeight = FontWeight.Medium, maxLines = 2)
                        Text(if (app.isSystem) "СИСТЕМНОЕ" else "УСТАНОВЛЕНО", color = Subtle, fontSize = NovaDesign.MetadataSize, letterSpacing = 1.2.sp, maxLines = 1)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Surface(onClick = { onFavorite(app) }, modifier = Modifier.size(42.dp).focusable(), shape = CircleShape, color = NovaDesign.SurfaceSoft) {
                            Box(contentAlignment = Alignment.Center) { Text(if (app.packageName in favorites) "★" else "＋", color = Accent, fontSize = 20.sp) }
                        }
                        TextButton(onClick = { onManage(app) }) { Text("Ещё", color = Subtle, fontSize = NovaDesign.MetadataSize) }
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricCard(label: String, value: String, detail: String, modifier: Modifier = Modifier) {
    NovaPanel(modifier = modifier, padding = 22.dp) {
        Text(label, color = NovaDesign.Muted, fontSize = NovaDesign.MetadataSize, letterSpacing = 1.4.sp)
        Text(value, color = NovaDesign.Primary, fontSize = NovaDesign.PanelValueSize, fontWeight = FontWeight.Medium)
        Text(detail, color = NovaDesign.Secondary, fontSize = NovaDesign.CaptionSize)
    }
}

@Composable
private fun SettingsShortcut(
    label: String,
    action: String,
    modifier: Modifier,
    context: Context,
    onStatus: (String) -> Unit
) {
    OutlinedButton(
        onClick = {
            runCatching {
                context.startActivity(Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                onStatus("Открыты системные настройки: $label.")
            }.onFailure {
                onStatus("Раздел «$label» не поддерживается этой прошивкой.")
            }
        },
        modifier = modifier.heightIn(min = 58.dp),
        shape = RoundedCornerShape(NovaDesign.RadiusSmall),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = NovaDesign.Primary),
        border = androidx.compose.foundation.BorderStroke(1.dp, NovaDesign.Divider)
    ) {
        Text(label, fontSize = NovaDesign.BodySize, maxLines = 1)
    }
}

@Composable
private fun NovaPanel(
    modifier: Modifier = Modifier,
    padding: androidx.compose.ui.unit.Dp = 22.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier
            .background(NovaDesign.Surface, RoundedCornerShape(NovaDesign.RadiusMedium))
            .border(1.dp, NovaDesign.Divider, RoundedCornerShape(NovaDesign.RadiusMedium))
            .padding(padding),
        verticalArrangement = Arrangement.spacedBy(NovaDesign.PanelContentGap),
        content = content
    )
}

@Composable
private fun SettingPanel(label: String, value: String, detail: String) {
    NovaPanel(Modifier.fillMaxWidth(), padding = 22.dp) {
        Text(label, color = NovaDesign.Muted, fontSize = NovaDesign.MetadataSize, letterSpacing = 1.3.sp)
        Text(value, color = NovaDesign.Primary, fontSize = NovaDesign.PanelValueSize, fontWeight = FontWeight.Medium)
        Text(detail, color = NovaDesign.Secondary, fontSize = NovaDesign.CaptionSize)
    }
}

@Composable
private fun EmptyPanel(title: String, detail: String) {
    NovaPanel(Modifier.fillMaxWidth(), padding = 24.dp) {
        Text(title, color = NovaDesign.Primary, fontSize = NovaDesign.PanelTitleSize, fontWeight = FontWeight.Medium)
        Text(detail, color = NovaDesign.Secondary, fontSize = NovaDesign.BodySize, lineHeight = 20.sp)
    }
}

private fun appVersionLabel(context: Context, packageName: String): String {
    return runCatching {
        @Suppress("DEPRECATION")
        val info = context.packageManager.getPackageInfo(packageName, 0)
        val versionName = info.versionName?.takeIf { it.isNotBlank() } ?: "без номера версии"
        val versionCode = if (Build.VERSION.SDK_INT >= 28) info.longVersionCode else {
            @Suppress("DEPRECATION")
            info.versionCode.toLong()
        }
        "Версия $versionName · сборка $versionCode"
    }.getOrDefault("Версия недоступна")
}

private fun openAppDetails(context: Context, app: HomeApp, onStatus: (String) -> Unit) {
    runCatching {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${app.packageName}"))
        context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        onStatus("Открыты сведения о приложении «${app.label}».")
    }.onFailure { onStatus("Не удалось открыть сведения: ${it.message ?: "ошибка Android"}") }
}

private fun requestAppUninstall(context: Context, app: HomeApp, onStatus: (String) -> Unit) {
    if (app.isSystem) {
        onStatus("Удаление системных приложений через NOVA заблокировано.")
        return
    }
    runCatching {
        val intent = Intent(Intent.ACTION_DELETE, Uri.parse("package:${app.packageName}"))
        context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        onStatus("Запрошено удаление «${app.label}». Подтвердите действие в системном окне Android.")
    }.onFailure { onStatus("Android не разрешил открыть удаление: ${it.message ?: "ошибка"}") }
}

private fun launchApp(context: Context, app: HomeApp, onError: (String) -> Unit = {}): Boolean {
    return runCatching {
        val intent = Intent(Intent.ACTION_MAIN)
            .addCategory(app.launchCategory)
            .setComponent(ComponentName(app.packageName, app.launchActivity))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
        true
    }.getOrElse {
        onError(it.message ?: app.label)
        false
    }
}

private fun toggleFavorite(
    profile: HomeProfile,
    app: HomeApp,
    persist: (HomeProfile) -> Unit
) {
    val updated = if (app.packageName in profile.favorites) {
        profile.copy(favorites = profile.favorites - app.packageName)
    } else {
        profile.copy(favorites = profile.favorites + app.packageName)
    }
    persist(updated)
}
