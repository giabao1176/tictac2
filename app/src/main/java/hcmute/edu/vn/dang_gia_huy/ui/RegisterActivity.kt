package hcmute.edu.vn.dang_gia_huy.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import hcmute.edu.vn.dang_gia_huy.databinding.ActivityRegisterBinding

/**
 * RegisterActivity – Màn hình tạo tài khoản mới.
 * Lưu tài khoản vào SharedPreferences (email → password).
 */
class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnRegister.setOnClickListener { performRegister() }
        binding.tvBackLogin.setOnClickListener { finish() }
    }

    private fun performRegister() {
        val name     = binding.etName.text?.toString()?.trim() ?: ""
        val email    = binding.etEmail.text?.toString()?.trim() ?: ""
        val password = binding.etPassword.text?.toString() ?: ""
        val confirm  = binding.etConfirmPassword.text?.toString() ?: ""

        // Validate
        var hasError = false
        if (name.isEmpty()) {
            binding.tilName.error = "Vui lòng nhập họ tên"; hasError = true
        } else binding.tilName.error = null

        if (email.isEmpty() || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.tilEmail.error = "Email không hợp lệ"; hasError = true
        } else binding.tilEmail.error = null

        if (password.length < 6) {
            binding.tilPassword.error = "Mật khẩu tối thiểu 6 ký tự"; hasError = true
        } else binding.tilPassword.error = null

        if (password != confirm) {
            binding.tilConfirmPassword.error = "Mật khẩu không khớp"; hasError = true
        } else binding.tilConfirmPassword.error = null

        if (hasError) return

        val prefs = getSharedPreferences("todo_users", MODE_PRIVATE)

        // Kiểm tra tài khoản đã tồn tại chưa
        if (prefs.contains(email)) {
            binding.tilEmail.error = "Email này đã được đăng ký!"
            return
        }

        // Lưu tài khoản
        prefs.edit()
            .putString(email, password)              // email → password
            .putString("name_$email", name)          // lưu tên
            .apply()

        // Tự động đăng nhập sau khi đăng ký
        getSharedPreferences("todo_session", MODE_PRIVATE)
            .edit().putString("current_user", email).apply()

        Toast.makeText(this, "🎉 Tài khoản tạo thành công! Chào $name!", Toast.LENGTH_LONG).show()

        val intent = Intent(this, MainActivity::class.java)
        intent.putExtra("user_id", email)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
    }
}
