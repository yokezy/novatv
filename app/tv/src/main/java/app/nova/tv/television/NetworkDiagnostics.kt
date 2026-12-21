package app.nova.tv.television

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build

/** Read-only network facts exposed by the active Android network. */
internal data class NetworkSnapshot(
    val connected: Boolean,
    val transport: String,
    val internetValidated: Boolean,
    val localAddresses: List<String>,
    val metered: Boolean,
    val capturedAtEpochMillis: Long = System.currentTimeMillis()
) {
    val summary: String
        get() = when {
            !connected -> "Нет активного сетевого подключения"
            internetValidated -> "Подключение есть, доступ к интернету подтверждён Android"
            else -> "Сеть подключена, но доступ к интернету не подтверждён"
        }
}

internal fun inspectNetwork(context: Context): NetworkSnapshot {
    val manager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    val network = manager.activeNetwork
    val capabilities = network?.let(manager::getNetworkCapabilities)
    val connected = capabilities != null
    val transport = when {
        capabilities?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true -> "Wi-Fi"
        capabilities?.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) == true -> "Ethernet"
        capabilities?.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) == true -> "Мобильная сеть"
        capabilities?.hasTransport(NetworkCapabilities.TRANSPORT_BLUETOOTH) == true -> "Bluetooth"
        connected -> "Другое подключение"
        else -> "Нет подключения"
    }
    val addresses = network?.let(manager::getLinkProperties)?.linkAddresses
        ?.map { it.address.hostAddress.orEmpty() }
        ?.filter { it.isNotBlank() }
        .orEmpty()
    val validated = capabilities?.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) == true
    val metered = manager.isActiveNetworkMetered
    return NetworkSnapshot(
        connected = connected,
        transport = transport,
        internetValidated = validated,
        localAddresses = addresses,
        metered = metered
    )
}
