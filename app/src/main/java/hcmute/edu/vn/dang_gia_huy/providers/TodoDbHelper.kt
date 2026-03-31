package hcmute.edu.vn.dang_gia_huy.providers

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

/**
 * TodoDbHelper – SQLite helper cho bảng tasks chính.
 */
class TodoDbHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        const val DATABASE_NAME    = "todo.db"
        const val DATABASE_VERSION = 2
        const val TABLE_TASKS      = "tasks"

        const val COL_ID          = "_id"
        const val COL_TITLE       = "title"
        const val COL_DESCRIPTION = "description"
        const val COL_PRIORITY    = "priority"       // "LOW","MEDIUM","HIGH"
        const val COL_CATEGORY    = "category"
        const val COL_DEADLINE    = "deadline"       // epoch ms, 0 = none
        const val COL_IS_COMPLETED= "is_completed"   // 0/1
        const val COL_USER_ID     = "user_id"        // email of owner
        const val COL_CREATED_AT  = "created_at"     // epoch ms

        private const val CREATE_TABLE = """
            CREATE TABLE $TABLE_TASKS (
                $COL_ID           INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_TITLE        TEXT    NOT NULL,
                $COL_DESCRIPTION  TEXT    DEFAULT '',
                $COL_PRIORITY     TEXT    DEFAULT 'MEDIUM',
                $COL_CATEGORY     TEXT    DEFAULT 'Chung',
                $COL_DEADLINE     INTEGER DEFAULT 0,
                $COL_IS_COMPLETED INTEGER DEFAULT 0,
                $COL_USER_ID      TEXT    DEFAULT '',
                $COL_CREATED_AT   INTEGER DEFAULT 0
            )
        """
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(CREATE_TABLE)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_TASKS")
        onCreate(db)
    }
}
