package hcmute.edu.vn.dang_gia_huy.utils

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.os.Environment
import androidx.core.content.FileProvider
import hcmute.edu.vn.dang_gia_huy.providers.TodoDbHelper
import hcmute.edu.vn.dang_gia_huy.providers.TodoProvider
import hcmute.edu.vn.dang_gia_huy.providers.TodoStatsDbHelper
import hcmute.edu.vn.dang_gia_huy.providers.TodoStatsProvider
import hcmute.edu.vn.dang_gia_huy.services.TodoTask
import java.io.File
import java.io.FileWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * TodoExportHelper – Helper xuất danh sách task ra CSV và chia sẻ.
 * Nay đã chuyển sang giao tiếp trực tiếp với Content Providers thông qua ContentResolver.
 */
object TodoExportHelper {

    private val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("vi"))

    // ─── Content Provider Database helpers ──────────────────────────────────────

    /** Lưu task mới qua TodoProvider */
    fun saveTask(context: Context, task: TodoTask, userId: String): Long {
        val values = ContentValues().apply {
            put(TodoDbHelper.COL_TITLE,        task.title)
            put(TodoDbHelper.COL_DESCRIPTION,  task.description)
            put(TodoDbHelper.COL_PRIORITY,     task.priority.name)
            put(TodoDbHelper.COL_CATEGORY,     task.category)
            put(TodoDbHelper.COL_DEADLINE,     task.deadline)
            put(TodoDbHelper.COL_IS_COMPLETED, if (task.isCompleted) 1 else 0)
            put(TodoDbHelper.COL_USER_ID,      userId)
            put(TodoDbHelper.COL_CREATED_AT,   task.createdAt)
        }
        val uri = context.contentResolver.insert(TodoProvider.CONTENT_URI, values)
        return uri?.lastPathSegment?.toLongOrNull() ?: -1L
    }

    /** Cập nhật task qua TodoProvider */
    fun updateTask(context: Context, task: TodoTask, userId: String) {
        val values = ContentValues().apply {
            put(TodoDbHelper.COL_TITLE,        task.title)
            put(TodoDbHelper.COL_DESCRIPTION,  task.description)
            put(TodoDbHelper.COL_PRIORITY,     task.priority.name)
            put(TodoDbHelper.COL_CATEGORY,     task.category)
            put(TodoDbHelper.COL_DEADLINE,     task.deadline)
            put(TodoDbHelper.COL_IS_COMPLETED, if (task.isCompleted) 1 else 0)
        }
        context.contentResolver.update(
            TodoProvider.CONTENT_URI, 
            values, 
            "${TodoDbHelper.COL_ID} = ?", 
            arrayOf(task.id.toString())
        )
    }

    /** Xóa task qua TodoProvider */
    fun deleteTask(context: Context, taskId: Long) {
        context.contentResolver.delete(
            TodoProvider.CONTENT_URI, 
            "${TodoDbHelper.COL_ID} = ?", 
            arrayOf(taskId.toString())
        )
    }

    /** Đọc tất cả task của user từ TodoProvider */
    fun loadTasksForUser(context: Context, userId: String): List<TodoTask> {
        val tasks = mutableListOf<TodoTask>()
        val cursor = context.contentResolver.query(
            TodoProvider.CONTENT_URI,
            null,
            "${TodoDbHelper.COL_USER_ID} = ?",
            arrayOf(userId),
            null
        )

        cursor?.use { c ->
            while (c.moveToNext()) {
                tasks.add(
                    TodoTask(
                        id          = c.getLong(c.getColumnIndexOrThrow(TodoDbHelper.COL_ID)),
                        title       = c.getString(c.getColumnIndexOrThrow(TodoDbHelper.COL_TITLE)),
                        description = c.getString(c.getColumnIndexOrThrow(TodoDbHelper.COL_DESCRIPTION)),
                        priority    = enumValueOf(c.getString(c.getColumnIndexOrThrow(TodoDbHelper.COL_PRIORITY))),
                        category    = c.getString(c.getColumnIndexOrThrow(TodoDbHelper.COL_CATEGORY)),
                        deadline    = c.getLong(c.getColumnIndexOrThrow(TodoDbHelper.COL_DEADLINE)),
                        isCompleted = c.getInt(c.getColumnIndexOrThrow(TodoDbHelper.COL_IS_COMPLETED)) == 1,
                        createdAt   = c.getLong(c.getColumnIndexOrThrow(TodoDbHelper.COL_CREATED_AT))
                    )
                )
            }
        }
        return tasks
    }

    // ─── Stats ContentProvider helpers ────────────────────────────────────────

    fun recordTaskCompleted(context: Context, userId: String) {
        updateStats(context, userId, completedDelta = 1)
    }

    fun recordTaskAdded(context: Context, userId: String) {
        updateStats(context, userId, addedDelta = 1)
    }

    fun recordTaskDeleted(context: Context, userId: String) {
        updateStats(context, userId, deletedDelta = 1)
    }

    private fun updateStats(context: Context, userId: String,
                            addedDelta: Int = 0, completedDelta: Int = 0, deletedDelta: Int = 0) {

        val cursor = context.contentResolver.query(
            TodoStatsProvider.CONTENT_URI, null,
            "${TodoStatsDbHelper.COL_USER_ID} = ?", arrayOf(userId), null
        )

        if (cursor != null && cursor.moveToFirst()) {
            val currentAdded    = cursor.getInt(cursor.getColumnIndexOrThrow(TodoStatsDbHelper.COL_TOTAL_ADDED))
            val currentCompleted= cursor.getInt(cursor.getColumnIndexOrThrow(TodoStatsDbHelper.COL_TOTAL_COMPLETED))
            val currentDeleted  = cursor.getInt(cursor.getColumnIndexOrThrow(TodoStatsDbHelper.COL_TOTAL_DELETED))
            val currentStreak   = cursor.getInt(cursor.getColumnIndexOrThrow(TodoStatsDbHelper.COL_CURRENT_STREAK))
            val bestStreak      = cursor.getInt(cursor.getColumnIndexOrThrow(TodoStatsDbHelper.COL_BEST_STREAK))
            cursor.close()

            val newStreak = if (completedDelta > 0) currentStreak + 1 else currentStreak
            val values = ContentValues().apply {
                put(TodoStatsDbHelper.COL_TOTAL_ADDED,     currentAdded + addedDelta)
                put(TodoStatsDbHelper.COL_TOTAL_COMPLETED, currentCompleted + completedDelta)
                put(TodoStatsDbHelper.COL_TOTAL_DELETED,   currentDeleted + deletedDelta)
                put(TodoStatsDbHelper.COL_CURRENT_STREAK,  newStreak)
                put(TodoStatsDbHelper.COL_BEST_STREAK,     maxOf(bestStreak, newStreak))
                put(TodoStatsDbHelper.COL_LAST_ACTIVE,     System.currentTimeMillis())
            }
            context.contentResolver.update(
                TodoStatsProvider.CONTENT_URI, 
                values, 
                "${TodoStatsDbHelper.COL_USER_ID} = ?", 
                arrayOf(userId)
            )
        } else {
            cursor?.close()
            val values = ContentValues().apply {
                put(TodoStatsDbHelper.COL_USER_ID,         userId)
                put(TodoStatsDbHelper.COL_TOTAL_ADDED,     addedDelta)
                put(TodoStatsDbHelper.COL_TOTAL_COMPLETED, completedDelta)
                put(TodoStatsDbHelper.COL_TOTAL_DELETED,   deletedDelta)
                put(TodoStatsDbHelper.COL_CURRENT_STREAK,  if (completedDelta > 0) 1 else 0)
                put(TodoStatsDbHelper.COL_BEST_STREAK,     if (completedDelta > 0) 1 else 0)
                put(TodoStatsDbHelper.COL_LAST_ACTIVE,     System.currentTimeMillis())
            }
            context.contentResolver.insert(TodoStatsProvider.CONTENT_URI, values)
        }
    }

    data class UserStats(
        val totalAdded: Int = 0,
        val totalCompleted: Int = 0,
        val totalDeleted: Int = 0,
        val currentStreak: Int = 0,
        val bestStreak: Int = 0
    )

    fun getStats(context: Context, userId: String): UserStats {
        val cursor = context.contentResolver.query(
            TodoStatsProvider.CONTENT_URI, null,
            "${TodoStatsDbHelper.COL_USER_ID} = ?", arrayOf(userId), null
        )

        return cursor?.use { c ->
            if (c.moveToFirst()) UserStats(
                totalAdded     = c.getInt(c.getColumnIndexOrThrow(TodoStatsDbHelper.COL_TOTAL_ADDED)),
                totalCompleted = c.getInt(c.getColumnIndexOrThrow(TodoStatsDbHelper.COL_TOTAL_COMPLETED)),
                totalDeleted   = c.getInt(c.getColumnIndexOrThrow(TodoStatsDbHelper.COL_TOTAL_DELETED)),
                currentStreak  = c.getInt(c.getColumnIndexOrThrow(TodoStatsDbHelper.COL_CURRENT_STREAK)),
                bestStreak     = c.getInt(c.getColumnIndexOrThrow(TodoStatsDbHelper.COL_BEST_STREAK))
            ) else UserStats()
        } ?: UserStats()
    }

    // ─── Export CSV ────────────────────────────────────────────────────────────

    fun exportTasksAndShare(context: Context, tasks: List<TodoTask>): Intent? {
        if (tasks.isEmpty()) return null
        try {
            val dir = File(context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), "TodoExports")
            dir.mkdirs()
            val file = File(dir, "tasks_${System.currentTimeMillis()}.csv")
            FileWriter(file).use { w ->
                w.append("ID,Title,Description,Priority,Category,Deadline,Completed,CreatedAt\n")
                tasks.forEach { task ->
                    w.append("${task.id},")
                    w.append("\"${task.title.replace("\"","'")}\",")
                    w.append("\"${task.description.replace("\"","'")}\",")
                    w.append("${task.priority},")
                    w.append("${task.category},")
                    w.append("${if (task.deadline > 0) sdf.format(Date(task.deadline)) else ""},")
                    w.append("${if (task.isCompleted) "Xong" else "Chưa"},")
                    w.append("${sdf.format(Date(task.createdAt))}\n")
                }
            }
            val fileUri = FileProvider.getUriForFile(
                context, "${context.packageName}.fileprovider", file
            )
            return Intent(Intent.ACTION_SEND).apply {
                type = "text/csv"
                putExtra(Intent.EXTRA_STREAM, fileUri)
                putExtra(Intent.EXTRA_SUBJECT, "My To-Do List Export")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }
    }
}
