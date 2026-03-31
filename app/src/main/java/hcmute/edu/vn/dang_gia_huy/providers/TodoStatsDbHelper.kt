package hcmute.edu.vn.dang_gia_huy.providers

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

/**
 * TodoStatsDbHelper – SQLite helper cho bảng thống kê hoàn thành task.
 */
class TodoStatsDbHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        const val DATABASE_NAME    = "todo_stats.db"
        const val DATABASE_VERSION = 2
        const val TABLE_STATS      = "stats"

        const val COL_ID              = "_id"
        const val COL_USER_ID         = "user_id"
        const val COL_TOTAL_ADDED     = "total_added"
        const val COL_TOTAL_COMPLETED = "total_completed"
        const val COL_TOTAL_DELETED   = "total_deleted"
        const val COL_CURRENT_STREAK  = "current_streak"   // liên tiếp hoàn thành
        const val COL_BEST_STREAK     = "best_streak"
        const val COL_LAST_ACTIVE     = "last_active"      // epoch ms

        private const val CREATE_TABLE = """
            CREATE TABLE $TABLE_STATS (
                $COL_ID              INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_USER_ID         TEXT NOT NULL UNIQUE,
                $COL_TOTAL_ADDED     INTEGER DEFAULT 0,
                $COL_TOTAL_COMPLETED INTEGER DEFAULT 0,
                $COL_TOTAL_DELETED   INTEGER DEFAULT 0,
                $COL_CURRENT_STREAK  INTEGER DEFAULT 0,
                $COL_BEST_STREAK     INTEGER DEFAULT 0,
                $COL_LAST_ACTIVE     INTEGER DEFAULT 0
            )
        """
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(CREATE_TABLE)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_STATS")
        onCreate(db)
    }
}
