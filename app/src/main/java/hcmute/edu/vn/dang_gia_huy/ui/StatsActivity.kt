package hcmute.edu.vn.dang_gia_huy.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import hcmute.edu.vn.dang_gia_huy.databinding.ActivityStatsBinding
import hcmute.edu.vn.dang_gia_huy.utils.TodoExportHelper

class StatsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityStatsBinding
    private var currentUserId = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityStatsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbarStats)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbarStats.setNavigationOnClickListener { finish() }

        val sp = getSharedPreferences("TodoPrefs", MODE_PRIVATE)
        currentUserId = sp.getString("user_email", "user@default.com") ?: "user@default.com"

        loadAndDisplayStats()

        binding.btnExportCsv.setOnClickListener {
            exportCsv()
        }
    }

    override fun onResume() {
        super.onResume()
        loadAndDisplayStats()
    }

    private fun loadAndDisplayStats() {
        val stats = TodoExportHelper.getStats(this, currentUserId)
        val tasks = TodoExportHelper.loadTasksForUser(this, currentUserId)

        val total = tasks.size
        val completed = tasks.count { it.isCompleted }
        val pending = total - completed
        val ratio = if (total > 0) (completed * 100 / total) else 0

        binding.tvStatsRatio.text = "$ratio%"

        // Update additional stats if views exist
        try { binding.tvStatTotal.text = total.toString() } catch (_: Exception) {}
        try { binding.tvStatCompleted.text = completed.toString() } catch (_: Exception) {}
        try { binding.tvStatPending.text = pending.toString() } catch (_: Exception) {}
        try { binding.tvStatStreak.text = "${stats.currentStreak}" } catch (_: Exception) {}
        try { binding.tvStatBestStreak.text = "${stats.bestStreak}" } catch (_: Exception) {}
    }

    private fun exportCsv() {
        val tasks = TodoExportHelper.loadTasksForUser(this, currentUserId)
        if (tasks.isEmpty()) {
            Toast.makeText(this, "Chưa có công việc nào để xuất!", Toast.LENGTH_SHORT).show()
            return
        }

        Toast.makeText(this, "⏳ Đang tạo file CSV...", Toast.LENGTH_SHORT).show()

        val shareIntent = TodoExportHelper.exportTasksAndShare(this, tasks)
        if (shareIntent != null) {
            // ✅ FIX: Mở chooser để người dùng chọn ứng dụng chia sẻ
            startActivity(Intent.createChooser(shareIntent, "Chia sẻ danh sách công việc qua..."))
        } else {
            Toast.makeText(this, "❌ Không thể tạo file CSV. Kiểm tra bộ nhớ!", Toast.LENGTH_LONG).show()
        }
    }
}
