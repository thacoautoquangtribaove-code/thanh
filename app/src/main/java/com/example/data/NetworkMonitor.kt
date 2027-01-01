package com.example.data

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import com.example.data.model.NetworkState
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged

class NetworkMonitor(context: Context) {

  private val connectivityManager =
    context.applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager

  val networkState: Flow<NetworkState> =
    callbackFlow {
        val cm = connectivityManager
        if (cm == null) {
          trySend(NetworkState.OFFLINE)
          close()
          return@callbackFlow
        }

        fun readCurrent(): NetworkState {
          val active = cm.activeNetwork ?: return NetworkState.OFFLINE
          val caps = cm.getNetworkCapabilities(active) ?: return NetworkState.OFFLINE
          return when {
            caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> NetworkState.ETHERNET
            caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> NetworkState.WIFI
            caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> NetworkState.WIFI
            else -> NetworkState.OFFLINE
          }
        }

        trySend(readCurrent())

        val callback =
          object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
              trySend(readCurrent())
            }

            override fun onLost(network: Network) {
              trySend(readCurrent())
            }

            override fun onCapabilitiesChanged(
              network: Network,
              networkCapabilities: NetworkCapabilities,
            ) {
              trySend(readCurrent())
            }
          }

        val request =
          NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()

        runCatching { cm.registerNetworkCallback(request, callback) }
          .onFailure { trySend(readCurrent()) }

        awaitClose { runCatching { cm.unregisterNetworkCallback(callback) } }
      }
      .distinctUntilChanged()
}
