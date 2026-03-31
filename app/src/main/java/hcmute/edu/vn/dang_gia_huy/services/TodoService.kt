package hcmute.edu.vn.dang_gia_huy.services

import android.app.Service
import android.content.Intent
import android.os.Binder
import android.os.IBinder

/**
 * TodoService – Bound Service quản lý danh sách Task trong bộ nhớ.
 *
 * Vai trò:
 *  - Giữ trạng thái danh sách task (in-memory cache)
 *  - Cung cấp CRUD: addTask, updateTask, deleteTask, getAll
 *  - Gửi LocalBroadcast khi có thay đổi để MainActivity cập nhật UI
 */
class TodoService : Service() {

    // ─── Binder ───────────────────────────────────────────────────────────────
    private val binder = TodoBinder()

    inner class TodoBinder : Binder() {
        fun getService(): TodoService = this@TodoService
    }

    override fun onBind(intent: Intent): IBinder = binder

    // ─── In-memory task list ──────────────────────────────────────────────────
    private val _tasks = mutableListOf<TodoTask>()
    val tasks: List<TodoTask> get() = _tasks.toList()

    var completedCount: Int = 0
        private set

    var totalCount: Int = 0
        private set

    // ─── Public API ───────────────────────────────────────────────────────────

    fun addTask(task: TodoTask) {
        _tasks.add(task)
        updateCounts()
        notifyTaskChanged(ACTION_TASK_ADDED)
    }

    fun updateTask(task: TodoTask) {
        val idx = _tasks.indexOfFirst { it.id == task.id }
        if (idx >= 0) {
            _tasks[idx] = task
            updateCounts()
            notifyTaskChanged(ACTION_TASK_UPDATED)
        }
    }

    fun deleteTask(taskId: Long) {
        _tasks.removeAll { it.id == taskId }
        updateCounts()
        notifyTaskChanged(ACTION_TASK_DELETED)
    }

    fun toggleComplete(taskId: Long) {
        val idx = _tasks.indexOfFirst { it.id == taskId }
        if (idx >= 0) {
            _tasks[idx] = _tasks[idx].copy(isCompleted = !_tasks[idx].isCompleted)
            updateCounts()
            notifyTaskChanged(ACTION_TASK_UPDATED)
        }
    }

    fun loadTasks(list: List<TodoTask>) {
        _tasks.clear()
        _tasks.addAll(list)
        updateCounts()
    }

    fun getTasksByFilter(filter: TaskFilter): List<TodoTask> {
        return when (filter) {
            TaskFilter.ALL     -> _tasks.toList()
            TaskFilter.ACTIVE  -> _tasks.filter { !it.isCompleted }
            TaskFilter.DONE    -> _tasks.filter { it.isCompleted }
        }
    }

    // ─── Direct Listener (No Broadcast) ───────────────────────────────────────
    interface TaskChangeListener {
        fun onTasksChanged(action: String)
    }

    private var listener: TaskChangeListener? = null

    fun setTaskChangeListener(listener: TaskChangeListener?) {
        this.listener = listener
    }

    // ─── Private ──────────────────────────────────────────────────────────────
    private fun updateCounts() {
        completedCount = _tasks.count { it.isCompleted }
        totalCount = _tasks.size
    }

    private fun notifyTaskChanged(action: String) {
        listener?.onTasksChanged(action)
    }

    companion object {
        const val ACTION_TASK_ADDED   = "ACTION_TASK_ADDED"
        const val ACTION_TASK_UPDATED = "ACTION_TASK_UPDATED"
        const val ACTION_TASK_DELETED = "ACTION_TASK_DELETED"
    }
}

// ─── Data model ───────────────────────────────────────────────────────────────
data class TodoTask(
    val id: Long = System.currentTimeMillis(),
    val title: String,
    val description: String = "",
    val priority: TaskPriority = TaskPriority.MEDIUM,
    val category: String = "Chung",
    val deadline: Long = 0L,        // epoch millis, 0 = no deadline
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

enum class TaskPriority { LOW, MEDIUM, HIGH }
enum class TaskFilter   { ALL, ACTIVE, DONE }
