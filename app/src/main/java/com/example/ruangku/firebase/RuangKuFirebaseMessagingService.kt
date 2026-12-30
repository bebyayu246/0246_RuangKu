package com.example.ruangku.firebase

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.ruangku.MainActivity
import com.example.ruangku.R
import com.example.ruangku.data.local.TokenManager
import com.example.ruangku.data.model.DeviceTokenRequest
import com.example.ruangku.data.remote.ApiConfig
import com.example.ruangku.network.DeviceApi
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class RuangKuFirebaseMessagingService : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        val tokenManager = TokenManager(applicationContext)
        val deviceApi = ApiConfig.retrofit.create(DeviceApi::class.java)

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val jwt = tokenManager.getToken.first()
                if (!jwt.isNullOrBlank()) {
                    deviceApi.registerDevice(
                        token = "Bearer $jwt",
                        request = DeviceTokenRequest(token = token)
                    )
                }
            } catch (_: Exception) {
                // Abaikan jika gagal mengirim token baru
            }
        }
    }

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)
        FcmHelper.emitNotificationReceived()

        val title = remoteMessage.notification?.title
            ?: remoteMessage.data["judul"]
            ?: "RuangKu"
        val body = remoteMessage.notification?.body
            ?: remoteMessage.data["pesan"]
            ?: "Ada pembaruan peminjaman ruangan."

        showLocalNotification(title, body)
    }

    private fun showLocalNotification(title: String, body: String) {
        val channelId = "ruangku_notifications"
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Notifikasi RuangKu",
                NotificationManager.IMPORTANCE_DEFAULT
            )
            manager.createNotificationChannel(channel)
        }

        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            intent,
            PendingIntent.FLAG_ONE_SHOT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        manager.notify(System.currentTimeMillis().toInt(), notification)
    }
}
