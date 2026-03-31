package hcmute.edu.vn.dang_gia_huy.services

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Binder
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import hcmute.edu.vn.dang_gia_huy.ui.MainActivity

/**
 * TodoNotificationService – Foreground Service hiển thị notification trạng thái To-Do.
 *
 * Tính năng:
 *  - Persistent notification: "Bạn có X task chưa hoàn thành"
 *  - Cập nhật số lượng task khi có thay đổi
 *  - Nút action tap để mở app
 */
class TodoNotificationService : Service() {

    companion object {
        private const val TAG = "TodoNotification"
        const val CHANNEL_ID   = "todo_channel"
        const val CHANNEL_NAME = "To-Do Reminder"
        const val NOTIFICATION_ID = 2001
    }

    private val binder = NotificationBinder()

    inner class NotificationBinder : Binder() {
        fun getService(): TodoNotificationService = this@TodoNotificationService
    }

    override fun onBind(intent: Intent): IBinder = binder

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        Log.d(TAG, "TodoNotificationService created")
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val notification = buildNotification("✅ To-Do List", "Ứng dụng đang chạy...")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(NOTIFICATION_ID, notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
        return START_STICKY
    }

    /**
     * Cập nhật notification với số task hiện tại.
     */
    fun updateTaskCount(total: Int, completed: Int) {
        val remaining = total - completed
        val text = when {
            total == 0      -> "Chưa có task nào. Thêm task ngay!"
            remaining == 0  -> "🎉 Tất cả $total task đã hoàn thành!"
            else            -> "$remaining task chưa xong · $completed/$total đã hoàn thành"
        }
        val notification = buildNotification("✅ My To-Do List", text)
        val mgr = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        mgr.notify(NOTIFICATION_ID, notification)
        Log.d(TAG, "Notification updated: $text")
    }

    fun notifyDeadlineAlert(taskTitle: String) {
        val text = "⏰ Task \"$taskTitle\" sắp đến hạn!"
        val notification = buildNotification("📋 Nhắc Deadline", text)
        val mgr = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        mgr.notify(NOTIFICATION_ID + 1, notification)
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(CHANNEL_ID, CHANNEL_NAME,
                NotificationManager.IMPORTANCE_LOW).apply {
                description = "Nhắc nhở task To-Do List"
                setShowBadge(false)
            }
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    private fun buildNotification(title: String, content: String): Notification {
        val openIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            this, 0, openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(title)
            .setContentText(content)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .setSilent(true)
            .build()
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "TodoNotificationService destroyed")
    }
}
