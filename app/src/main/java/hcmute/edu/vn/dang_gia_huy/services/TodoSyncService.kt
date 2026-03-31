package hcmute.edu.vn.dang_gia_huy.services

import android.app.Service
import android.content.Intent
import android.os.Binder
import android.os.Handler
import android.os.IBinder
import android.os.Looper

/**
 * TodoSyncService – Bound Service đồng bộ dữ liệu định kỳ (từ memory → SQLite).
 *
 * Vai trò:
 *  - Giả lập sync định kỳ mỗi 30 giây
 *  - Báo cáo trạng thái sync để MainActivity cập nhật UI
 */
class TodoSyncService : Service() {

    private val binder = SyncBinder()

    inner class SyncBinder : Binder() {
        fun getService(): TodoSyncService = this@TodoSyncService
    }

    override fun onBind(intent: Intent): IBinder = binder

    private val handler = Handler(Looper.getMainLooper())
    private var syncEnabled = true
    private var lastSyncTime = 0L

    var syncListener: OnSyncListener? = null

    interface OnSyncListener {
        fun onSyncComplete(timestamp: Long)
    }

    fun isSyncEnabled() = syncEnabled

    fun setSyncEnabled(enabled: Boolean) {
        syncEnabled = enabled
        if (!enabled) stopSync()
    }

    fun startAutoSync(intervalMs: Long = 30_000L) {
        if (!syncEnabled) return
        handler.postDelayed(object : Runnable {
            override fun run() {
                if (syncEnabled) {
                    lastSyncTime = System.currentTimeMillis()
                    syncListener?.onSyncComplete(lastSyncTime)
                    handler.postDelayed(this, intervalMs)
                }
            }
        }, intervalMs)
    }

    fun stopSync() {
        handler.removeCallbacksAndMessages(null)
    }

    fun getLastSyncTime() = lastSyncTime

    override fun onDestroy() {
        super.onDestroy()
        stopSync()
    }
}
