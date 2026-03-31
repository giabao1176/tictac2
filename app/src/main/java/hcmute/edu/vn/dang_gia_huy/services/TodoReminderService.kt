package hcmute.edu.vn.dang_gia_huy.services

import android.app.Service
import android.content.Intent
import android.os.Binder
import android.os.IBinder

/**
 * TodoReminderService – Bound Service kiểm tra và nhắc nhở deadline task.
 *
 * Vai trò:
 *  - Nhận danh sách task, tìm task sắp đến hạn (trong 24h)
 *  - Trả về danh sách task cần nhắc
 */
class TodoReminderService : Service() {

    private val binder = ReminderBinder()

    inner class ReminderBinder : Binder() {
        fun getService(): TodoReminderService = this@TodoReminderService
    }

    override fun onBind(intent: Intent): IBinder = binder

    private var soundEnabled = true

    fun isSoundEnabled() = soundEnabled
    fun setSoundEnabled(enabled: Boolean) { soundEnabled = enabled }

    /** Lấy danh sách task sắp đến hạn (trong vòng threshold ms từ bây giờ) */
    fun getUpcomingDeadlines(tasks: List<TodoTask>, thresholdMs: Long = 86_400_000L): List<TodoTask> {
        if (!soundEnabled) return emptyList()
        val now = System.currentTimeMillis()
        return tasks.filter { task ->
            !task.isCompleted && task.deadline > 0 && task.deadline - now in 0..thresholdMs
        }
    }

    /** Kiểm tra xem có task quá hạn không */
    fun getOverdueTasks(tasks: List<TodoTask>): List<TodoTask> {
        val now = System.currentTimeMillis()
        return tasks.filter { task -> !task.isCompleted && task.deadline > 0 && task.deadline < now }
    }
}
