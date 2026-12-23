package app.nova.tv.core.model

/**
 * Identifies a broad device family from Android-exposed build strings.
 * This is a label only; it is not a compatibility certification.
 */
fun classifyDevicePlatform(
    vendorIdentity: String,
    model: String,
    hasLeanback: Boolean
): String {
    val identity = vendorIdentity.lowercase()
    val isSberFamily = "sber" in identity ||
        "salut" in identity ||
        model.uppercase().matches(Regex("^SDX-\\d{2}[A-Z].*"))

    return when {
        isSberFamily -> "Салют ТВ / Sber (семейство SDX; требуется проверка прошивки)"
        hasLeanback -> "Android TV / Google TV"
        else -> "Android"
    }
}
