package hcmute.edu.vn.dang_gia_huy.providers

import android.content.ContentProvider
import android.content.ContentUris
import android.content.ContentValues
import android.content.UriMatcher
import android.database.Cursor
import android.net.Uri

class TodoStatsProvider : ContentProvider() {

    private lateinit var dbHelper: TodoStatsDbHelper

    companion object {
        const val AUTHORITY = "hcmute.edu.vn.dang_gia_huy.provider.stats"
        val CONTENT_URI: Uri = Uri.parse("content://$AUTHORITY/${TodoStatsDbHelper.TABLE_STATS}")

        private const val STATS = 300
        private const val STATS_ID = 301

        private val uriMatcher = UriMatcher(UriMatcher.NO_MATCH).apply {
            addURI(AUTHORITY, TodoStatsDbHelper.TABLE_STATS, STATS)
            addURI(AUTHORITY, "${TodoStatsDbHelper.TABLE_STATS}/#", STATS_ID)
        }
    }

    override fun onCreate(): Boolean {
        dbHelper = TodoStatsDbHelper(context!!)
        return true
    }

    override fun query(
        uri: Uri, projection: Array<out String>?, selection: String?,
        selectionArgs: Array<out String>?, sortOrder: String?
    ): Cursor? {
        val db = dbHelper.readableDatabase
        val cursor: Cursor

        when (uriMatcher.match(uri)) {
            STATS -> {
                cursor = db.query(TodoStatsDbHelper.TABLE_STATS, projection, selection, selectionArgs, null, null, sortOrder)
            }
            STATS_ID -> {
                val id = uri.lastPathSegment
                cursor = db.query(
                    TodoStatsDbHelper.TABLE_STATS, projection,
                    "${TodoStatsDbHelper.COL_ID} = ?", arrayOf(id), null, null, sortOrder
                )
            }
            else -> throw IllegalArgumentException("Unknown URI: $uri")
        }
        cursor.setNotificationUri(context?.contentResolver, uri)
        return cursor
    }

    override fun getType(uri: Uri): String? {
        return when (uriMatcher.match(uri)) {
            STATS -> "vnd.android.cursor.dir/vnd.$AUTHORITY.${TodoStatsDbHelper.TABLE_STATS}"
            STATS_ID -> "vnd.android.cursor.item/vnd.$AUTHORITY.${TodoStatsDbHelper.TABLE_STATS}"
            else -> throw IllegalArgumentException("Unknown URI: $uri")
        }
    }

    override fun insert(uri: Uri, values: ContentValues?): Uri? {
        val db = dbHelper.writableDatabase
        val id = db.insertWithOnConflict(TodoStatsDbHelper.TABLE_STATS, null, values, android.database.sqlite.SQLiteDatabase.CONFLICT_REPLACE)
        if (id > 0) {
            val returnUri = ContentUris.withAppendedId(CONTENT_URI, id)
            context?.contentResolver?.notifyChange(returnUri, null)
            return returnUri
        }
        return null
    }

    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int {
        val db = dbHelper.writableDatabase
        val rowsDeleted: Int

        when (uriMatcher.match(uri)) {
            STATS -> {
                rowsDeleted = db.delete(TodoStatsDbHelper.TABLE_STATS, selection, selectionArgs)
            }
            STATS_ID -> {
                val id = uri.lastPathSegment
                rowsDeleted = db.delete(TodoStatsDbHelper.TABLE_STATS, "${TodoStatsDbHelper.COL_ID} = ?", arrayOf(id))
            }
            else -> throw IllegalArgumentException("Unknown URI: $uri")
        }

        if (rowsDeleted > 0) {
            context?.contentResolver?.notifyChange(uri, null)
        }
        return rowsDeleted
    }

    override fun update(uri: Uri, values: ContentValues?, selection: String?, selectionArgs: Array<out String>?): Int {
        val db = dbHelper.writableDatabase
        val rowsUpdated: Int

        when (uriMatcher.match(uri)) {
            STATS -> {
                rowsUpdated = db.update(TodoStatsDbHelper.TABLE_STATS, values, selection, selectionArgs)
            }
            STATS_ID -> {
                val id = uri.lastPathSegment
                val finalSelection = if (selection.isNullOrEmpty()) "${TodoStatsDbHelper.COL_ID} = ?" else "$selection AND ${TodoStatsDbHelper.COL_ID} = ?"
                val finalArgs = if (selectionArgs == null) arrayOf(id as String) else arrayOf(*selectionArgs, id as String)
                rowsUpdated = db.update(TodoStatsDbHelper.TABLE_STATS, values, finalSelection, finalArgs)
            }
            else -> throw IllegalArgumentException("Unknown URI: $uri")
        }

        if (rowsUpdated > 0) {
            context?.contentResolver?.notifyChange(uri, null)
        }
        return rowsUpdated
    }
}
