package hcmute.edu.vn.dang_gia_huy.services

import android.app.Service
import android.content.Intent
import android.os.Binder
import android.os.IBinder

/**
 * TodoFilterService – Bound Service lọc và sắp xếp danh sách task.
 *
 * Vai trò:
 *  - Lọc task theo filter (ALL/ACTIVE/DONE)
 *  - Sort theo priority, deadline, ngày tạo
 *  - Tìm kiếm task theo keyword
 */
class TodoFilterService : Service() {

    private val binder = FilterBinder()

    inner class FilterBinder : Binder() {
        fun getService(): TodoFilterService = this@TodoFilterService
    }

    override fun onBind(intent: Intent): IBinder = binder

    private var sortMode = SortMode.BY_PRIORITY
    private var currentFilter = TaskFilter.ALL

    fun getSortMode() = sortMode
    fun setSortMode(mode: SortMode) { sortMode = mode }
    fun getCurrentFilter() = currentFilter
    fun setFilter(filter: TaskFilter) { currentFilter = filter }

    /** Lọc + Sort tasks */
    fun applyFilterAndSort(tasks: List<TodoTask>): List<TodoTask> {
        val filtered = when (currentFilter) {
            TaskFilter.ALL    -> tasks
            TaskFilter.ACTIVE -> tasks.filter { !it.isCompleted }
            TaskFilter.DONE   -> tasks.filter { it.isCompleted }
        }
        return when (sortMode) {
            SortMode.BY_PRIORITY -> filtered.sortedWith(
                compareByDescending<TodoTask> { it.priority.ordinal }
                    .thenBy { if (it.deadline == 0L) Long.MAX_VALUE else it.deadline }
            )
            SortMode.BY_DEADLINE -> filtered.sortedWith(
                compareBy { if (it.deadline == 0L) Long.MAX_VALUE else it.deadline }
            )
            SortMode.BY_DATE_CREATED -> filtered.sortedByDescending { it.createdAt }
        }
    }

    /** Tìm kiếm task theo keyword trong title hoặc description */
    fun searchTasks(tasks: List<TodoTask>, keyword: String): List<TodoTask> {
        if (keyword.isBlank()) return applyFilterAndSort(tasks)
        val kw = keyword.trim().lowercase()
        return tasks.filter {
            it.title.lowercase().contains(kw) || it.description.lowercase().contains(kw)
        }
    }
}

enum class SortMode { BY_PRIORITY, BY_DEADLINE, BY_DATE_CREATED }
