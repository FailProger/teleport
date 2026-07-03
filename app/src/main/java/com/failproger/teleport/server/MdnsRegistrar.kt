package com.failproger.teleport.server

import android.content.Context
import android.net.nsd.NsdManager
import android.net.nsd.NsdServiceInfo
import android.util.Log

class MdnsRegistrar(private val context: Context) {
    private var nsdManager: NsdManager? = null
    private var registrationListener: NsdManager.RegistrationListener? = null

    fun register(serviceName: String = "my-phone", port: Int = 8443) {
        nsdManager = context.getSystemService(Context.NSD_SERVICE) as NsdManager
        val serviceInfo = NsdServiceInfo().apply {
            this.serviceName = serviceName
            serviceType = "_http._tcp."
            this.port = port
            // Можно добавить дополнительные атрибуты, если нужно
        }

        registrationListener = object : NsdManager.RegistrationListener {
            override fun onServiceRegistered(regInfo: NsdServiceInfo) {
                Log.d("MdnsRegistrar", "Service registered: ${regInfo.serviceName}")
            }

            override fun onRegistrationFailed(serviceInfo: NsdServiceInfo?, errorCode: Int) {
                Log.e("MdnsRegistrar", "Registration failed: $errorCode")
            }

            override fun onServiceUnregistered(serviceInfo: NsdServiceInfo?) {
                Log.d("MdnsRegistrar", "Service unregistered")
            }

            override fun onUnregistrationFailed(serviceInfo: NsdServiceInfo?, errorCode: Int) {
                Log.e("MdnsRegistrar", "Unregistration failed: $errorCode")
            }
        }

        nsdManager?.registerService(
            serviceInfo,
            NsdManager.PROTOCOL_DNS_SD,
            registrationListener
        )
    }

    fun unregister() {
        registrationListener?.let {
            nsdManager?.unregisterService(it)
        }
        registrationListener = null
        nsdManager = null
    }
}
