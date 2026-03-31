package hcmute.edu.vn.dang_gia_huy.services

import android.app.Service
import android.content.Intent
import android.os.Binder
import android.os.Build
import android.os.IBinder
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

/**
 * TodoVibrationService – Bound Service xử lý rung haptic feedback.
 *
 * Vai trò:
 *  - Rung khi thêm task mới
 *  - Rung khi hoàn thành task
 *  - Rung khi xóa task
 */
class TodoVibrationService : Service() {

    private val binder = VibrationBinder()

    inner class VibrationBinder : Binder() {
        fun getService(): TodoVibrationService = this@TodoVibrationService
    }

    override fun onBind(intent: Intent): IBinder = binder

    private var vibrationEnabled = true
    private val vibrator by lazy {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = getSystemService(VIBRATOR_MANAGER_SERVICE) as VibratorManager
            vm.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            getSystemService(VIBRATOR_SERVICE) as Vibrator
        }
    }

    fun isVibrationEnabled() = vibrationEnabled
    fun setVibrationEnabled(enabled: Boolean) { vibrationEnabled = enabled }

    fun vibrateOnTaskAdded() = vibrate(60L)
    fun vibrateOnTaskCompleted() = vibrate(longArrayOf(0, 80, 60, 80))
    fun vibrateOnTaskDeleted() = vibrate(40L)

    private fun vibrate(ms: Long) {
        if (!vibrationEnabled) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(ms)
        }
    }

    private fun vibrate(pattern: LongArray) {
        if (!vibrationEnabled) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createWaveform(pattern, -1))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(pattern, -1)
        }
    }
}
