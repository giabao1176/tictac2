package hcmute.edu.vn.dang_gia_huy.providers

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

/**
 * TodoBackupDbHelper – SQLite helper cho lịch sử backup task hàng ngày.
 * Lưu snapshot (bản chụp) của danh sách task mỗi ngày để người dùng
 * có thể xem lại trạng thái công việc của các ngày trước.
 */
class TodoBackupDbHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        const val DATABASE_NAME    = "todo_backup.db"
        const val DATABASE_VERSION = 1
        const val TABLE_BACKUP     = "task_backups"

        const val COL_ID          = "_id"
        const val COL_SNAPSHOT_DATE = "snapshot_date"   // "yyyy-MM-dd"
        const val COL_USER_ID     = "user_id"
        const val COL_TASK_TITLE  = "task_title"
        const val COL_IS_COMPLETED= "is_completed"
        const val COL_PRIORITY    = "priority"
        const val COL_CATEGORY    = "category"
        const val COL_ORIGINAL_ID = "original_task_id"
        const val COL_CREATED_AT  = "created_at"

        private const val CREATE_TABLE = """
            CREATE TABLE $TABLE_BACKUP (
                $COL_ID           INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_SNAPSHOT_DATE TEXT NOT NULL,
                $COL_USER_ID      TEXT NOT NULL,
                $COL_TASK_TITLE   TEXT NOT NULL,
                $COL_IS_COMPLETED INTEGER DEFAULT 0,
                $COL_PRIORITY     TEXT DEFAULT 'MEDIUM',
                $COL_CATEGORY     TEXT DEFAULT 'Chung',
                $COL_ORIGINAL_ID  INTEGER DEFAULT 0,
                $COL_CREATED_AT   INTEGER DEFAULT 0
            )
        """
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(CREATE_TABLE)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_BACKUP")
        onCreate(db)
    }
}
