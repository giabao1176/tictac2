package hcmute.edu.vn.dang_gia_huy.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import hcmute.edu.vn.dang_gia_huy.databinding.ActivityProfileBinding

class ProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProfileBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val sp = getSharedPreferences("TodoPrefs", MODE_PRIVATE)
        val email = sp.getString("user_email", "Chưa đăng nhập") ?: "Chưa đăng nhập"
        binding.tvProfileEmail.text = email

        val usersSp = getSharedPreferences("todo_users", MODE_PRIVATE)
        val currentName = usersSp.getString("name_$email", "Người dùng Todo")
        binding.etProfileName.setText(currentName)

        binding.toolbarProfile.setNavigationOnClickListener { finish() }

        binding.btnSaveProfile.setOnClickListener {
            val newName = binding.etProfileName.text?.toString()?.trim() ?: ""
            val newPass = binding.etProfilePassword.text?.toString() ?: ""

            if (newName.isEmpty()) {
                Toast.makeText(this, "Tên không được để trống", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val editor = usersSp.edit()
            editor.putString("name_$email", newName)
            if (newPass.isNotEmpty()) {
                if (newPass.length < 6) {
                    Toast.makeText(this, "Mật khẩu phải từ 6 ký tự", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                editor.putString(email, newPass)
            }
            editor.apply()
            
            Toast.makeText(this, "Cập nhật thành công!", Toast.LENGTH_SHORT).show()
            binding.etProfilePassword.setText("") // Xóa trắng mật khẩu sau khi lưu
        }

        binding.btnLogout.setOnClickListener {
            sp.edit().clear().apply()
            getSharedPreferences("todo_session", MODE_PRIVATE).edit().clear().apply()
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }
}
