package hcmute.edu.vn.dang_gia_huy.providers

import android.content.ContentProvider
import android.content.ContentUris
import android.content.ContentValues
import android.content.UriMatcher
import android.database.Cursor
import android.net.Uri
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * TodoBackupProvider – Content Provider lưu và truy vấn lịch sử snapshot task theo ngày.
 *
 * URI pattern:
 *  content://hcmute.edu.vn.dang_gia_huy.provider.backup/task_backups
 *  content://hcmute.edu.vn.dang_gia_huy.provider.backup/task_backups/{date}  ← query theo ngày
 *
 * Sử dụng:
 *  - Gọi insert() từ MainActivity mỗi khi app trở về foreground để lưu snapshot ngày hôm nay
 *  - Gọi query() với ngày cụ thể để xem lịch sử task của ngày đó
 */
class TodoBackupProvider : ContentProvider() {

    private lateinit var dbHelper: TodoBackupDbHelper

    companion object {
        const val AUTHORITY   = "hcmute.edu.vn.dang_gia_huy.provider.backup"
        val CONTENT_URI: Uri  = Uri.parse("content://$AUTHORITY/${TodoBackupDbHelper.TABLE_BACKUP}")

        private const val BACKUPS    = 200
        private const val BACKUP_DATE= 201

        private val uriMatcher = UriMatcher(UriMatcher.NO_MATCH).apply {
            addURI(AUTHORITY, TodoBackupDbHelper.TABLE_BACKUP,          BACKUPS)
            addURI(AUTHORITY, "${TodoBackupDbHelper.TABLE_BACKUP}/*",   BACKUP_DATE)
        }

        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        fun todayString(): String = sdf.format(Date())
    }

    override fun onCreate(): Boolean {
        dbHelper = TodoBackupDbHelper(context!!)
        return true
    }

    override fun query(
        uri: Uri, projection: Array<String>?,
        selection: String?, selectionArgs: Array<String>?,
        sortOrder: String?
    ): Cursor? {
        val db = dbHelper.readableDatabase
        return when (uriMatcher.match(uri)) {
            BACKUPS -> db.query(
                TodoBackupDbHelper.TABLE_BACKUP, projection, selection, selectionArgs, null, null,
                sortOrder ?: "${TodoBackupDbHelper.COL_SNAPSHOT_DATE} DESC"
            )
            BACKUP_DATE -> {
                // Query by specific date from path segment
                val date = uri.lastPathSegment
                db.query(
                    TodoBackupDbHelper.TABLE_BACKUP, projection,
                    "${TodoBackupDbHelper.COL_SNAPSHOT_DATE} = ?", arrayOf(date),
                    null, null, null
                )
            }
            else -> null
        }
    }

    override fun insert(uri: Uri, values: ContentValues?): Uri? {
        val db = dbHelper.writableDatabase
        val id = db.insert(TodoBackupDbHelper.TABLE_BACKUP, null, values)
        if (id > 0) {
            context?.contentResolver?.notifyChange(uri, null)
            return ContentUris.withAppendedId(CONTENT_URI, id)
        }
        return null
    }

    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<String>?): Int {
        val db = dbHelper.writableDatabase
        return when (uriMatcher.match(uri)) {
            BACKUPS    -> db.delete(TodoBackupDbHelper.TABLE_BACKUP, selection, selectionArgs)
            BACKUP_DATE -> {
                val date = uri.lastPathSegment
                db.delete(TodoBackupDbHelper.TABLE_BACKUP,
                    "${TodoBackupDbHelper.COL_SNAPSHOT_DATE} = ?", arrayOf(date))
            }
            else -> 0
        }.also { if (it > 0) context?.contentResolver?.notifyChange(uri, null) }
    }

    override fun update(uri: Uri, values: ContentValues?, selection: String?, selectionArgs: Array<String>?): Int {
        val db = dbHelper.writableDatabase
        val rows = db.update(TodoBackupDbHelper.TABLE_BACKUP, values, selection, selectionArgs)
        if (rows > 0) context?.contentResolver?.notifyChange(uri, null)
        return rows
    }

    override fun getType(uri: Uri): String = when (uriMatcher.match(uri)) {
        BACKUPS     -> "vnd.android.cursor.dir/vnd.$AUTHORITY.task_backups"
        BACKUP_DATE -> "vnd.android.cursor.dir/vnd.$AUTHORITY.task_backups"
        else        -> throw IllegalArgumentException("Unknown URI: $uri")
    }
}
