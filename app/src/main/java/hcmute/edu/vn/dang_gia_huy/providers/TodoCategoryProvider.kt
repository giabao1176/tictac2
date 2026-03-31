package hcmute.edu.vn.dang_gia_huy.providers

import android.content.ContentProvider
import android.content.ContentUris
import android.content.ContentValues
import android.content.UriMatcher
import android.database.Cursor
import android.net.Uri

class TodoCategoryProvider : ContentProvider() {

    private lateinit var dbHelper: TodoCategoryDbHelper

    companion object {
        const val AUTHORITY = "hcmute.edu.vn.dang_gia_huy.provider.categories"
        val CONTENT_URI: Uri = Uri.parse("content://$AUTHORITY/${TodoCategoryDbHelper.TABLE_CATEGORIES}")

        private const val CATEGORIES = 200
        private const val CATEGORY_ID = 201

        private val uriMatcher = UriMatcher(UriMatcher.NO_MATCH).apply {
            addURI(AUTHORITY, TodoCategoryDbHelper.TABLE_CATEGORIES, CATEGORIES)
            addURI(AUTHORITY, "${TodoCategoryDbHelper.TABLE_CATEGORIES}/#", CATEGORY_ID)
        }
    }

    override fun onCreate(): Boolean {
        dbHelper = TodoCategoryDbHelper(context!!)
        return true
    }

    override fun query(
        uri: Uri, projection: Array<out String>?, selection: String?,
        selectionArgs: Array<out String>?, sortOrder: String?
    ): Cursor? {
        val db = dbHelper.readableDatabase
        val cursor: Cursor

        when (uriMatcher.match(uri)) {
            CATEGORIES -> {
                cursor = db.query(TodoCategoryDbHelper.TABLE_CATEGORIES, projection, selection, selectionArgs, null, null, sortOrder)
            }
            CATEGORY_ID -> {
                val id = uri.lastPathSegment
                cursor = db.query(
                    TodoCategoryDbHelper.TABLE_CATEGORIES, projection,
                    "${TodoCategoryDbHelper.COL_ID} = ?", arrayOf(id), null, null, sortOrder
                )
            }
            else -> throw IllegalArgumentException("Unknown URI: $uri")
        }
        cursor.setNotificationUri(context?.contentResolver, uri)
        return cursor
    }

    override fun getType(uri: Uri): String? {
        return when (uriMatcher.match(uri)) {
            CATEGORIES -> "vnd.android.cursor.dir/vnd.$AUTHORITY.${TodoCategoryDbHelper.TABLE_CATEGORIES}"
            CATEGORY_ID -> "vnd.android.cursor.item/vnd.$AUTHORITY.${TodoCategoryDbHelper.TABLE_CATEGORIES}"
            else -> throw IllegalArgumentException("Unknown URI: $uri")
        }
    }

    override fun insert(uri: Uri, values: ContentValues?): Uri? {
        val db = dbHelper.writableDatabase
        val id = db.insert(TodoCategoryDbHelper.TABLE_CATEGORIES, null, values)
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
            CATEGORIES -> {
                rowsDeleted = db.delete(TodoCategoryDbHelper.TABLE_CATEGORIES, selection, selectionArgs)
            }
            CATEGORY_ID -> {
                val id = uri.lastPathSegment
                rowsDeleted = db.delete(TodoCategoryDbHelper.TABLE_CATEGORIES, "${TodoCategoryDbHelper.COL_ID} = ?", arrayOf(id))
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
            CATEGORIES -> {
                rowsUpdated = db.update(TodoCategoryDbHelper.TABLE_CATEGORIES, values, selection, selectionArgs)
            }
            CATEGORY_ID -> {
                val id = uri.lastPathSegment
                val finalSelection = if (selection.isNullOrEmpty()) "${TodoCategoryDbHelper.COL_ID} = ?" else "$selection AND ${TodoCategoryDbHelper.COL_ID} = ?"
                val finalArgs = if (selectionArgs == null) arrayOf(id as String) else arrayOf(*selectionArgs, id as String)
                rowsUpdated = db.update(TodoCategoryDbHelper.TABLE_CATEGORIES, values, finalSelection, finalArgs)
            }
            else -> throw IllegalArgumentException("Unknown URI: $uri")
        }

        if (rowsUpdated > 0) {
            context?.contentResolver?.notifyChange(uri, null)
        }
        return rowsUpdated
    }
}
