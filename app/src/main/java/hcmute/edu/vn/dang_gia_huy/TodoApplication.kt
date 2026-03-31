package hcmute.edu.vn.dang_gia_huy

import android.app.Application
import hcmute.edu.vn.dang_gia_huy.utils.ThemeHelper

/**
 * Application class – áp dụng theme đã lưu trước khi bất kỳ Activity nào được tạo.
 * Điều này đảm bảo dark/light mode được áp dụng nhất quán ngay từ đầu.
 */
class TodoApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        ThemeHelper.applyTheme(this)
    }
}
