package com.n3t.mobile.core.services

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities

/** Mo ta vai tro cua NetworkService trong module hien tai. */
interface NetworkService {
    /** Xu ly nghiep vu cua ham isConnected. */
    fun isConnected(): Boolean
    /** Xu ly nghiep vu cua ham netWorkInfoChanged. */
    fun netWorkInfoChanged(callback: (isConnected: Boolean) -> Unit)
}

/** Mo ta vai tro cua NetworkServiceImpl trong module hien tai. */
class NetworkServiceImpl(context: Context) : NetworkService {
    private val _context = context

    /** Xu ly nghiep vu cua ham isConnected. */
    override fun isConnected(): Boolean {
        val manager =
            _context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager?
        val network: Network? = manager?.activeNetwork
        val capabilities = manager?.getNetworkCapabilities(network) ?: return false

        return when {
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> true
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> true
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> true
            else -> false
        }
    }

    /** Xu ly nghiep vu cua ham netWorkInfoChanged. */
    override fun netWorkInfoChanged(callback: (isConnected: Boolean) -> Unit) {
        val connectivityManager =
            _context.getSystemService(ConnectivityManager::class.java)

        connectivityManager.registerDefaultNetworkCallback(object :
            ConnectivityManager.NetworkCallback() {
            /** Xu ly nghiep vu cua ham onAvailable. */
            override fun onAvailable(network: Network) {
                callback(true)
            }

            /** Xu ly nghiep vu cua ham onLost. */
            override fun onLost(network: Network) {
                callback(false)
            }
        })
    }
}
