package hcmute.edu.vn.dang_gia_huy.services

import android.app.Service
import android.content.Intent
import android.os.Binder
import android.os.IBinder
import java.util.Stack

/**
 * TodoUndoService – Bound Service lưu lịch sử thao tác để Undo.
 *
 * Vai trò:
 *  - Push snapshot task vào stack trước mỗi thao tác xóa/sửa
 *  - Pop snapshot để khôi phục khi người dùng nhấn Undo
 */
class TodoUndoService : Service() {

    private val binder = UndoBinder()

    inner class UndoBinder : Binder() {
        fun getService(): TodoUndoService = this@TodoUndoService
    }

    override fun onBind(intent: Intent): IBinder = binder

    data class TaskSnapshot(
        val action: UndoAction,
        val task: TodoTask
    )

    enum class UndoAction { DELETE, UPDATE }

    private val history = Stack<TaskSnapshot>()

    val canUndo: Boolean get() = history.isNotEmpty()

    fun pushDelete(task: TodoTask) {
        history.push(TaskSnapshot(UndoAction.DELETE, task))
    }

    fun pushUpdate(oldTask: TodoTask) {
        history.push(TaskSnapshot(UndoAction.UPDATE, oldTask))
    }

    fun pop(): TaskSnapshot? = if (history.isNotEmpty()) history.pop() else null

    fun clearHistory() = history.clear()
}
