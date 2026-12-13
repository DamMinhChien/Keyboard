package com.damminhchien.keyboard.update

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.core.content.edit
import com.damminhchien.keyboard.AppIntents
import com.damminhchien.keyboard.MainActivity
import com.damminhchien.keyboard.R

/** Hiện thông báo "có bản mới", mỗi phiên bản đúng một lần. */
class UpdateNotifier(private val context: Context) {
    private val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    /** Trả về true nếu đã hiện thông báo; false nếu đã báo bản này rồi hoặc chưa được cấp quyền. */
    @SuppressLint("MissingPermission")
    fun notifyIfNew(release: ReleaseInfo): Boolean {
        if (prefs.getString(KEY_LAST_NOTIFIED, null) == release.tag || !canPost()) return false
        ensureChannel()
        val open = Intent(context, MainActivity::class.java)
            .putExtra(AppIntents.EXTRA_CHECK_UPDATE, true)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        val tap = PendingIntent.getActivity(
            context,
            REQUEST_OPEN,
            open,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_update)
            .setContentTitle(context.getString(R.string.update_notification_title, release.tag))
            .setContentText(context.getString(R.string.update_notification_text))
            .setContentIntent(tap)
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
        prefs.edit { putString(KEY_LAST_NOTIFIED, release.tag) }
        return true
    }

    private fun canPost(): Boolean {
        val granted = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
        return granted && NotificationManagerCompat.from(context).areNotificationsEnabled()
    }

    private fun ensureChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.update_channel_name),
            NotificationManager.IMPORTANCE_DEFAULT,
        )
        NotificationManagerCompat.from(context).createNotificationChannel(channel)
    }

    private companion object {
        const val PREFS = "update_notify"
        const val KEY_LAST_NOTIFIED = "last_notified_tag"
        const val CHANNEL_ID = "update"
        const val NOTIFICATION_ID = 1
        const val REQUEST_OPEN = 1
    }
}
