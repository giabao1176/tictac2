package hcmute.edu.vn.dang_gia_huy.ui

import android.os.Bundle
import android.os.CountDownTimer
import androidx.appcompat.app.AppCompatActivity
import hcmute.edu.vn.dang_gia_huy.databinding.ActivityPomodoroBinding

class PomodoroActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPomodoroBinding
    private var countDownTimer: CountDownTimer? = null
    private var isRunning = false
    private var timeLeftInMillis: Long = 25 * 60 * 1000 // 25 mins

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPomodoroBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbarPomodoro)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbarPomodoro.setNavigationOnClickListener { finish() }

        updateTimerText()

        binding.btnPlayPause.setOnClickListener {
            if (isRunning) pauseTimer() else startTimer()
        }

        binding.btnReset.setOnClickListener {
            resetTimer()
        }
    }

    private fun startTimer() {
        countDownTimer = object : CountDownTimer(timeLeftInMillis, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                timeLeftInMillis = millisUntilFinished
                updateTimerText()
            }
            override fun onFinish() {
                isRunning = false
                binding.btnPlayPause.setImageResource(android.R.drawable.ic_media_play)
                // Phóng notification/vibration hay pháo hoa ở đây
            }
        }.start()

        isRunning = true
        binding.btnPlayPause.setImageResource(android.R.drawable.ic_media_pause)
    }

    private fun pauseTimer() {
        countDownTimer?.cancel()
        isRunning = false
        binding.btnPlayPause.setImageResource(android.R.drawable.ic_media_play)
    }

    private fun resetTimer() {
        countDownTimer?.cancel()
        isRunning = false
        timeLeftInMillis = 25 * 60 * 1000
        updateTimerText()
        binding.btnPlayPause.setImageResource(android.R.drawable.ic_media_play)
    }

    private fun updateTimerText() {
        val minutes = (timeLeftInMillis / 1000) / 60
        val seconds = (timeLeftInMillis / 1000) % 60
        binding.tvTimer.text = String.format("%02d:%02d", minutes, seconds)
    }

    override fun onDestroy() {
        super.onDestroy()
        countDownTimer?.cancel()
    }
}
