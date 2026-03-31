package hcmute.edu.vn.dang_gia_huy.utils

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate

/**
 * ThemeHelper – Quản lý chuyển đổi Dark/Light Mode.
 *
 * Lưu preference vào SharedPreferences "todo_theme" dưới key "night_mode".
 * Gọi [applyTheme] trong Application.onCreate() và trước setContentView() mỗi Activity.
 */
object ThemeHelper {

    private const val PREFS_NAME  = "todo_theme"
    private const val KEY_NIGHT   = "night_mode"

    // Giá trị lưu: true = dark, false = light
    fun isDarkMode(context: Context): Boolean {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_NIGHT, false)           // mặc định: light mode
    }

    /** Áp dụng theme đã lưu — gọi ở Application.onCreate hoặc trước setContentView */
    fun applyTheme(context: Context) {
        val isDark = isDarkMode(context)
        AppCompatDelegate.setDefaultNightMode(
            if (isDark) AppCompatDelegate.MODE_NIGHT_YES
            else        AppCompatDelegate.MODE_NIGHT_NO
        )
    }

    /** Toggle và lưu lại preference */
    fun toggleTheme(context: Context) {
        val isDark = isDarkMode(context)
        val newDark = !isDark
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_NIGHT, newDark)
            .apply()
        AppCompatDelegate.setDefaultNightMode(
            if (newDark) AppCompatDelegate.MODE_NIGHT_YES
            else         AppCompatDelegate.MODE_NIGHT_NO
        )
    }

    /** Đặt cụ thể dark hay light */
    fun setDarkMode(context: Context, dark: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_NIGHT, dark)
            .apply()
        AppCompatDelegate.setDefaultNightMode(
            if (dark) AppCompatDelegate.MODE_NIGHT_YES
            else      AppCompatDelegate.MODE_NIGHT_NO
        )
    }
}
