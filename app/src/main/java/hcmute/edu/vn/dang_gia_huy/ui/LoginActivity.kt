package hcmute.edu.vn.dang_gia_huy.ui

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import hcmute.edu.vn.dang_gia_huy.databinding.ActivityLoginBinding
import hcmute.edu.vn.dang_gia_huy.utils.ThemeHelper

/**
 * LoginActivity – Màn hình đăng nhập.
 *
 * Lưu tài khoản trong SharedPreferences (key = email, value = password).
 * Sau khi đăng nhập thành công → mở MainActivity.
 */
class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var prefs: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        ThemeHelper.applyTheme(this)   // Áp dụng dark/light trước setContentView
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        prefs = getSharedPreferences("todo_users", MODE_PRIVATE)

        // Nếu đã đăng nhập rồi thì bỏ qua màn hình login
        val loggedIn = getSharedPreferences("todo_session", MODE_PRIVATE)
            .getString("current_user", null)
        if (loggedIn != null) {
            navigateToMain(loggedIn)
            return
        }

        binding.btnLogin.setOnClickListener { performLogin() }
        binding.tvRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    private fun performLogin() {
        val email    = binding.etEmail.text?.toString()?.trim() ?: ""
        val password = binding.etPassword.text?.toString() ?: ""

        if (email.isEmpty()) {
            binding.tilEmail.error = "Vui lòng nhập email"
            return
        }
        binding.tilEmail.error = null

        if (password.isEmpty()) {
            binding.tilPassword.error = "Vui lòng nhập mật khẩu"
            return
        }
        binding.tilPassword.error = null

        val savedPassword = prefs.getString(email, null)
        when {
            savedPassword == null -> {
                binding.tilEmail.error = "Tài khoản không tồn tại. Hãy đăng ký!"
            }
            savedPassword != password -> {
                binding.tilPassword.error = "Mật khẩu không đúng"
            }
            else -> {
                // Lưu session
                getSharedPreferences("todo_session", MODE_PRIVATE)
                    .edit().putString("current_user", email).apply()
                Toast.makeText(this, "Chào mừng trở lại! 👋", Toast.LENGTH_SHORT).show()
                navigateToMain(email)
            }
        }
    }

    private fun navigateToMain(userId: String) {
        val intent = Intent(this, MainActivity::class.java)
        intent.putExtra("user_id", userId)
        startActivity(intent)
        finish()
    }
}
