package com.example.ruangku.firebase

import android.util.Log
import com.example.ruangku.data.local.TokenManager
import com.example.ruangku.data.model.DeviceTokenRequest
import com.example.ruangku.network.DeviceApi
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

object FcmHelper {

    private val _notificationEvents = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val notificationEvents = _notificationEvents.asSharedFlow()

    fun emitNotificationReceived() {
        _notificationEvents.tryEmit(Unit)
    }

    fun registerCurrentToken(
        tokenManager: TokenManager,
        deviceApi: DeviceApi
    ) {
        try {
            FirebaseMessaging.getInstance().token
                .addOnSuccessListener { fcmToken ->
                    if (fcmToken.isNullOrBlank()) return@addOnSuccessListener
                    CoroutineScope(Dispatchers.IO).launch {
                        try {
                            val jwt = tokenManager.getToken.first()
                            if (!jwt.isNullOrBlank()) {
                                deviceApi.registerDevice(
                                    token = "Bearer $jwt",
                                    request = DeviceTokenRequest(token = fcmToken)
                                )
                            }
                        } catch (e: Exception) {
                            Log.w("RUANGKU_FCM", "Gagal mendaftarkan token perangkat")
                        }
                    }
                }
                .addOnFailureListener {
                    Log.w("RUANGKU_FCM", "Token FCM belum tersedia")
                }
        } catch (_: Exception) {
            Log.w("RUANGKU_FCM", "FirebaseMessaging tidak tersedia")
        }
    }

    suspend fun unregisterCurrentToken(
        authHeader: String,
        deviceApi: DeviceApi
    ) {
        try {
            val fcmToken = kotlinx.coroutines.suspendCancellableCoroutine<String?> { cont ->
                FirebaseMessaging.getInstance().token
                    .addOnSuccessListener { token ->
                        if (cont.isActive) cont.resume(token, null)
                    }
                    .addOnFailureListener {
                        if (cont.isActive) cont.resume(null, null)
                    }
            }
            if (!fcmToken.isNullOrBlank()) {
                deviceApi.unregisterDevice(
                    token = authHeader,
                    request = DeviceTokenRequest(token = fcmToken)
                )
            }
        } catch (_: Exception) {
            // Abaikan error saat unregister
        }
    }
}
