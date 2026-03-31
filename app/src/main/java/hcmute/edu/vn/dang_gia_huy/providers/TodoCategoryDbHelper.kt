package hcmute.edu.vn.dang_gia_huy.providers

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

/**
 * TodoCategoryDbHelper – SQLite helper cho bảng categories.
 */
class TodoCategoryDbHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        const val DATABASE_NAME      = "todo_categories.db"
        const val DATABASE_VERSION   = 2
        const val TABLE_CATEGORIES   = "categories"

        const val COL_ID   = "_id"
        const val COL_NAME = "name"
        const val COL_COLOR= "color"     // hex color string

        private const val CREATE_TABLE = """
            CREATE TABLE $TABLE_CATEGORIES (
                $COL_ID    INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_NAME  TEXT NOT NULL UNIQUE,
                $COL_COLOR TEXT DEFAULT '#53D8FB'
            )
        """
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(CREATE_TABLE)
        // Seed mặc định
        val defaults = listOf(
            Pair("Chung",    "#AAFFFFFF"),
            Pair("Công việc","#FFE94560"),
            Pair("Cá nhân",  "#FF53D8FB"),
            Pair("Học tập",  "#FFBB86FC"),
            Pair("Mua sắm",  "#FF03DAC5")
        )
        defaults.forEach { (name, color) ->
            db.execSQL("INSERT OR IGNORE INTO $TABLE_CATEGORIES ($COL_NAME,$COL_COLOR) VALUES ('$name','$color')")
        }
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_CATEGORIES")
        onCreate(db)
    }
}
