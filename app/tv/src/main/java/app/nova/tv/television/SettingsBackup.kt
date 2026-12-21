package app.nova.tv.television

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest

internal data class BackupPreview(
    val createdAtEpochMillis: Long,
    val preferenceCount: Int,
    val encodedJson: String
)

private const val BACKUP_SCHEMA = 1
private const val MAX_BACKUP_BYTES = 1_048_576
private const val MAX_PREFERENCES = 256

internal fun createSettingsBackup(context: Context): String {
    val preferences = context.getSharedPreferences("nova_home", Context.MODE_PRIVATE).all
    require(preferences.size <= MAX_PREFERENCES) { "Слишком много параметров для резервной копии." }
    val payload = JSONObject()
    preferences.toSortedMap().forEach { (key, value) ->
        require(key.length <= 128) { "Недопустимое имя параметра." }
        val typed = when (value) {
            is String -> JSONObject().put("type", "string").put("value", value)
            is Boolean -> JSONObject().put("type", "boolean").put("value", value)
            is Int -> JSONObject().put("type", "int").put("value", value)
            is Long -> JSONObject().put("type", "long").put("value", value)
            is Float -> JSONObject().put("type", "float").put("value", value.toDouble())
            is Set<*> -> {
                val strings = value.filterIsInstance<String>()
                require(strings.size == value.size && strings.size <= 128) { "Недопустимый список параметров." }
                JSONObject().put("type", "string_set").put("value", JSONArray(strings.sorted()))
            }
            else -> throw IllegalArgumentException("Тип параметра «$key» не поддерживается.")
        }
        payload.put(key, typed)
    }
    val createdAt = System.currentTimeMillis()
    return JSONObject()
        .put("schemaVersion", BACKUP_SCHEMA)
        .put("createdAtEpochMillis", createdAt)
        .put("payload", payload)
        .put("checksumSha256", sha256(canonical(payload)))
        .toString(2)
}

internal fun validateSettingsBackup(encodedJson: String): BackupPreview {
    require(encodedJson.toByteArray(Charsets.UTF_8).size <= MAX_BACKUP_BYTES) { "Файл резервной копии слишком большой." }
    val root = JSONObject(encodedJson)
    require(root.optInt("schemaVersion", -1) == BACKUP_SCHEMA) { "Версия резервной копии не поддерживается." }
    val payload = root.optJSONObject("payload") ?: throw IllegalArgumentException("В файле нет данных настроек.")
    require(payload.length() <= MAX_PREFERENCES) { "В резервной копии слишком много параметров." }
    val checksum = root.optString("checksumSha256")
    require(checksum.matches(Regex("[a-fA-F0-9]{64}"))) { "Контрольная сумма отсутствует или повреждена." }
    require(sha256(canonical(payload)).equals(checksum, ignoreCase = true)) { "Контрольная сумма не совпадает. Восстановление отменено." }
    val keys = payload.keys()
    while (keys.hasNext()) {
        val key = keys.next()
        require(key.length in 1..128) { "В резервной копии обнаружено недопустимое имя параметра." }
        val item = payload.optJSONObject(key) ?: throw IllegalArgumentException("Повреждён параметр «$key».")
        val type = item.optString("type")
        require(type in setOf("string", "boolean", "int", "long", "float", "string_set")) { "Неизвестный тип параметра «$type»." }
        if (type == "string") require(item.optString("value").length <= 65_536) { "Слишком большое текстовое значение." }
        if (type == "string_set") require((item.optJSONArray("value")?.length() ?: -1) in 0..128) { "Повреждён список параметров." }
    }
    return BackupPreview(root.optLong("createdAtEpochMillis"), payload.length(), encodedJson)
}

internal fun restoreSettingsBackup(context: Context, preview: BackupPreview) {
    val verified = validateSettingsBackup(preview.encodedJson)
    require(verified.preferenceCount == preview.preferenceCount) { "Содержимое резервной копии изменилось после проверки." }
    val payload = JSONObject(preview.encodedJson).getJSONObject("payload")
    val editor = context.getSharedPreferences("nova_home", Context.MODE_PRIVATE).edit().clear()
    val keys = payload.keys()
    while (keys.hasNext()) {
        val key = keys.next()
        val item = payload.getJSONObject(key)
        when (item.getString("type")) {
            "string" -> editor.putString(key, item.getString("value"))
            "boolean" -> editor.putBoolean(key, item.getBoolean("value"))
            "int" -> editor.putInt(key, item.getInt("value"))
            "long" -> editor.putLong(key, item.getLong("value"))
            "float" -> editor.putFloat(key, item.getDouble("value").toFloat())
            "string_set" -> {
                val values = item.getJSONArray("value")
                editor.putStringSet(key, (0 until values.length()).map { values.getString(it) }.toSet())
            }
        }
    }
    check(editor.commit()) { "Android не смог сохранить восстановленные настройки." }
}

private fun sha256(value: String): String =
    MessageDigest.getInstance("SHA-256")
        .digest(value.toByteArray(Charsets.UTF_8))
        .joinToString("") { "%02x".format(it) }

private fun canonical(value: JSONObject): String {
    val normalized = JSONObject()
    value.keys().asSequence().toList().sorted().forEach { key ->
        val item = value.get(key)
        normalized.put(key, if (item is JSONObject) canonical(item) else item)
    }
    return normalized.toString()
}
