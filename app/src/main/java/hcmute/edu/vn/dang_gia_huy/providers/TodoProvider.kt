package hcmute.edu.vn.dang_gia_huy.providers

import android.content.ContentProvider
import android.content.ContentUris
import android.content.ContentValues
import android.content.UriMatcher
import android.database.Cursor
import android.net.Uri

class TodoProvider : ContentProvider() {

    private lateinit var dbHelper: TodoDbHelper

    companion object {
        const val AUTHORITY = "hcmute.edu.vn.dang_gia_huy.provider.tasks"
        val CONTENT_URI: Uri = Uri.parse("content://$AUTHORITY/${TodoDbHelper.TABLE_TASKS}")

        private const val TASKS = 100
        private const val TASK_ID = 101

        private val uriMatcher = UriMatcher(UriMatcher.NO_MATCH).apply {
            addURI(AUTHORITY, TodoDbHelper.TABLE_TASKS, TASKS)
            addURI(AUTHORITY, "${TodoDbHelper.TABLE_TASKS}/#", TASK_ID)
        }
    }

    override fun onCreate(): Boolean {
        dbHelper = TodoDbHelper(context!!)
        return true
    }

    override fun query(
        uri: Uri, projection: Array<out String>?, selection: String?,
        selectionArgs: Array<out String>?, sortOrder: String?
    ): Cursor? {
        val db = dbHelper.readableDatabase
        val cursor: Cursor

        when (uriMatcher.match(uri)) {
            TASKS -> {
                cursor = db.query(TodoDbHelper.TABLE_TASKS, projection, selection, selectionArgs, null, null, sortOrder)
            }
            TASK_ID -> {
                val id = uri.lastPathSegment
                cursor = db.query(
                    TodoDbHelper.TABLE_TASKS, projection,
                    "${TodoDbHelper.COL_ID} = ?", arrayOf(id), null, null, sortOrder
                )
            }
            else -> throw IllegalArgumentException("Unknown URI: $uri")
        }
        cursor.setNotificationUri(context?.contentResolver, uri)
        return cursor
    }

    override fun getType(uri: Uri): String? {
        return when (uriMatcher.match(uri)) {
            TASKS -> "vnd.android.cursor.dir/vnd.$AUTHORITY.${TodoDbHelper.TABLE_TASKS}"
            TASK_ID -> "vnd.android.cursor.item/vnd.$AUTHORITY.${TodoDbHelper.TABLE_TASKS}"
            else -> throw IllegalArgumentException("Unknown URI: $uri")
        }
    }

    override fun insert(uri: Uri, values: ContentValues?): Uri? {
        val db = dbHelper.writableDatabase
        val id = db.insert(TodoDbHelper.TABLE_TASKS, null, values)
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
            TASKS -> {
                rowsDeleted = db.delete(TodoDbHelper.TABLE_TASKS, selection, selectionArgs)
            }
            TASK_ID -> {
                val id = uri.lastPathSegment
                rowsDeleted = db.delete(TodoDbHelper.TABLE_TASKS, "${TodoDbHelper.COL_ID} = ?", arrayOf(id))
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
            TASKS -> {
                rowsUpdated = db.update(TodoDbHelper.TABLE_TASKS, values, selection, selectionArgs)
            }
            TASK_ID -> {
                val id = uri.lastPathSegment
                val finalSelection = if (selection.isNullOrEmpty()) "${TodoDbHelper.COL_ID} = ?" else "$selection AND ${TodoDbHelper.COL_ID} = ?"
                val finalArgs = if (selectionArgs == null) arrayOf(id as String) else arrayOf(*selectionArgs, id as String)
                rowsUpdated = db.update(TodoDbHelper.TABLE_TASKS, values, finalSelection, finalArgs)
            }
            else -> throw IllegalArgumentException("Unknown URI: $uri")
        }

        if (rowsUpdated > 0) {
            context?.contentResolver?.notifyChange(uri, null)
        }
        return rowsUpdated
    }
}
