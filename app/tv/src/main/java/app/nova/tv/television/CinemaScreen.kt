package app.nova.tv.television

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONArray
import org.json.JSONObject

private data class CinemaEntry(
    val id: String,
    val title: String,
    val url: String,
    val favorite: Boolean = false,
    val addedAt: Long = System.currentTimeMillis()
)

private object CinemaLibrary {
    private const val PREFS_KEY = "nova_cinema_entries_v1"

    fun load(context: Context): List<CinemaEntry> {
        val raw = context.getSharedPreferences("nova_home", Context.MODE_PRIVATE)
            .getString(PREFS_KEY, null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            (0 until array.length()).mapNotNull { index ->
                val item = array.optJSONObject(index) ?: return@mapNotNull null
                val url = item.optString("url")
                if (!isSupportedUrl(url)) return@mapNotNull null
                CinemaEntry(
                    id = item.optString("id").ifBlank { url },
                    title = item.optString("title").ifBlank { url },
                    url = url,
                    favorite = item.optBoolean("favorite", false),
                    addedAt = item.optLong("addedAt", 0L)
                )
            }.take(100)
        }.getOrDefault(emptyList())
    }

    fun save(context: Context, entries: List<CinemaEntry>) {
        val array = JSONArray()
        entries.take(100).forEach { entry ->
            array.put(
                JSONObject()
                    .put("id", entry.id)
                    .put("title", entry.title)
                    .put("url", entry.url)
                    .put("favorite", entry.favorite)
                    .put("addedAt", entry.addedAt)
            )
        }
        context.getSharedPreferences("nova_home", Context.MODE_PRIVATE)
            .edit().putString(PREFS_KEY, array.toString()).apply()
    }

    fun isSupportedUrl(value: String): Boolean {
        val parsed = runCatching { Uri.parse(value.trim()) }.getOrNull() ?: return false
        return (parsed.scheme == "https" || parsed.scheme == "http") && !parsed.host.isNullOrBlank()
    }
}

@Composable
internal fun CinemaScreen(
    context: Context,
    onStatus: (String) -> Unit
) {
    var entries by remember { mutableStateOf(CinemaLibrary.load(context)) }
    var title by remember { mutableStateOf("") }
    var url by remember { mutableStateOf("") }
    var onlyFavorites by remember { mutableStateOf(false) }
    val visibleEntries = entries
        .filter { !onlyFavorites || it.favorite }
        .sortedWith(compareByDescending<CinemaEntry> { it.favorite }.thenByDescending { it.addedAt })

    fun persist(next: List<CinemaEntry>) {
        entries = next
        CinemaLibrary.save(context, next)
    }

    fun openZona() {
        // Do not assume one Zona package ID: store variants and regional builds
        // can use different application IDs. Resolve an installed app by package
        // identity or its visible label, then hand off through Android normally.
        val pm = context.packageManager
        val zonaApp = runCatching {
            pm.getInstalledApplications(0).firstOrNull { app ->
                val packageMatch = app.packageName.contains("zona", ignoreCase = true)
                val labelMatch = runCatching {
                    pm.getApplicationLabel(app).toString().contains("zona", ignoreCase = true)
                }.getOrDefault(false)
                packageMatch || labelMatch
            }
        }.getOrNull()
        val launchIntent = zonaApp?.let { pm.getLaunchIntentForPackage(it.packageName) }
        val intent = launchIntent ?: Intent(Intent.ACTION_VIEW, Uri.parse("https://w1.zona.im"))
        runCatching {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            onStatus(if (launchIntent != null) "Открыто приложение Zona." else "Открыт веб-каталог Zona. Для просмотра может потребоваться совместимый браузер.")
        }.onFailure {
            onStatus("Не удалось открыть Zona: ${it.message ?: "ошибка Android"}")
        }
    }

    fun openEntry(entry: CinemaEntry) {
        runCatching {
            val uri = Uri.parse(entry.url)
            val videoExtension = uri.lastPathSegment?.substringAfterLast('.', "")?.lowercase()
            val videoFile = videoExtension != null && videoExtension in setOf("mp4", "mkv", "webm", "avi", "mov", "m4v", "mpeg", "mpg", "m3u8", "mpd", "ts")
            val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                if (videoFile) setDataAndType(uri, "video/*")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            onStatus("Ссылка передана приложению, которое поддерживает этот формат.")
        }.onFailure {
            onStatus("Не удалось открыть ссылку: ${it.message ?: "нет подходящего приложения"}")
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("NOVA CINEMA", color = NovaDesign.Secondary, fontSize = NovaDesign.MetadataSize, letterSpacing = 2.4.sp)
            Text("Ваше пространство кино.", color = NovaDesign.Primary, fontSize = NovaDesign.SectionTitleSize, fontWeight = FontWeight.Light, letterSpacing = (-1.2).sp)
            Text(
                "Соберите ссылки на фильмы и сериалы в одном месте. Zona открывается через установленное приложение, а при его отсутствии — через веб-версию.",
                color = NovaDesign.Secondary,
                fontSize = NovaDesign.BodySize,
                lineHeight = 23.sp
            )
        }

        Surface(
            onClick = { openZona() },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(NovaDesign.RadiusLarge),
            color = NovaDesign.SurfaceRaised,
            border = androidx.compose.foundation.BorderStroke(1.dp, NovaDesign.Divider)
        ) {
            Row(
                Modifier.padding(horizontal = 24.dp, vertical = 22.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text("ZONA", color = NovaDesign.Primary, fontSize = 26.sp, fontWeight = FontWeight.Light, letterSpacing = 3.sp)
                    Text("Открыть каталог фильмов и сериалов", color = NovaDesign.Secondary, fontSize = NovaDesign.CaptionSize)
                }
                Text("ОТКРЫТЬ  →", color = NovaDesign.Primary, fontSize = NovaDesign.MetadataSize, letterSpacing = 1.sp)
            }
        }

        Column(
            Modifier.fillMaxWidth()
                .background(NovaDesign.SurfaceRaised, RoundedCornerShape(NovaDesign.RadiusLarge))
                .border(1.dp, NovaDesign.Divider, RoundedCornerShape(NovaDesign.RadiusLarge))
                .padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("ДОБАВИТЬ ВИДЕО", color = NovaDesign.Secondary, fontSize = NovaDesign.MetadataSize, letterSpacing = 1.5.sp)
            OutlinedTextField(
                value = title,
                onValueChange = { title = it.take(100) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text("Название фильма или ссылки") }
            )
            OutlinedTextField(
                value = url,
                onValueChange = { url = it.take(2048) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text("Ссылка https://…") },
                placeholder = { Text("Ссылка на страницу или прямой видеофайл") }
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Поддерживаются обычные веб-ссылки. Прямое воспроизведение зависит от формата и установленных проигрывателей.",
                    color = NovaDesign.Muted,
                    fontSize = NovaDesign.MetadataSize,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(12.dp))
                Button(
                    onClick = {
                        val normalized = url.trim()
                        if (!CinemaLibrary.isSupportedUrl(normalized)) {
                            onStatus("Добавьте корректную ссылку, начинающуюся с http:// или https://.")
                        } else if (entries.any { it.url.equals(normalized, ignoreCase = true) }) {
                            onStatus("Эта ссылка уже есть в вашей видеотеке.")
                        } else {
                            val entry = CinemaEntry(
                                id = java.util.UUID.randomUUID().toString(),
                                title = title.trim().ifBlank { Uri.parse(normalized).host ?: normalized },
                                url = normalized
                            )
                            persist(listOf(entry) + entries)
                            title = ""
                            url = ""
                            onStatus("Ссылка добавлена в NOVA Cinema.")
                        }
                    },
                    enabled = url.isNotBlank()
                ) { Text("Добавить") }
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text("МОЯ ВИДЕОТЕКА", color = NovaDesign.Primary, fontSize = NovaDesign.HeadingSize, fontWeight = FontWeight.Medium)
                Text("${entries.size} сохранённых ссылок", color = NovaDesign.Muted, fontSize = NovaDesign.MetadataSize)
            }
            TextButton(onClick = { onlyFavorites = !onlyFavorites }) {
                Text(if (onlyFavorites) "Все ссылки" else "Избранное", color = NovaDesign.Primary)
            }
        }

        if (visibleEntries.isEmpty()) {
            Column(
                Modifier.fillMaxWidth()
                    .background(NovaDesign.Surface, RoundedCornerShape(NovaDesign.RadiusLarge))
                    .border(1.dp, NovaDesign.Divider, RoundedCornerShape(NovaDesign.RadiusLarge))
                    .padding(28.dp),
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Text(if (onlyFavorites) "Избранное пока пусто" else "Видеотека пока пуста", color = NovaDesign.Primary, fontSize = NovaDesign.HeadingSize)
                Text(
                    if (onlyFavorites) "Отметьте сохранённые ссылки звёздочкой — они появятся здесь."
                    else "Добавьте ссылку на фильм или сериал либо откройте каталог Zona.",
                    color = NovaDesign.Secondary,
                    fontSize = NovaDesign.CaptionSize
                )
            }
        } else {
            visibleEntries.forEach { entry ->
                Surface(
                    onClick = { openEntry(entry) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(NovaDesign.RadiusMedium),
                    color = NovaDesign.Surface,
                    border = androidx.compose.foundation.BorderStroke(1.dp, NovaDesign.Divider)
                ) {
                    Row(
                        Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(entry.title, color = NovaDesign.Primary, fontSize = NovaDesign.BodySize, fontWeight = FontWeight.Medium, maxLines = 1)
                            Text(Uri.parse(entry.url).host.orEmpty(), color = NovaDesign.Muted, fontSize = NovaDesign.MetadataSize, maxLines = 1)
                        }
                        TextButton(onClick = {
                            val updated = entries.map { if (it.id == entry.id) it.copy(favorite = !it.favorite) else it }
                            persist(updated)
                        }) { Text(if (entry.favorite) "★" else "☆", color = NovaDesign.Primary, fontSize = 20.sp) }
                        TextButton(onClick = {
                            persist(entries.filterNot { it.id == entry.id })
                            onStatus("Ссылка удалена из NOVA Cinema.")
                        }) { Text("Удалить", color = NovaDesign.Secondary, fontSize = NovaDesign.MetadataSize) }
                    }
                }
            }
        }
        Text(
            "Примечание: NOVA не извлекает защищённые потоки и не обходит авторизацию или DRM. Ссылки открываются через Zona, браузер или совместимый видеоплеер.",
            color = NovaDesign.Muted,
            fontSize = NovaDesign.MetadataSize,
            lineHeight = 18.sp
        )
    }
}
