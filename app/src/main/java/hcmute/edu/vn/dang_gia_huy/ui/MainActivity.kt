package hcmute.edu.vn.dang_gia_huy.ui

import android.app.DatePickerDialog
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.ServiceConnection

import android.os.Build
import android.os.Bundle
import android.os.IBinder
import android.text.Editable
import android.text.TextWatcher
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.ArrayAdapter
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.view.ActionMode
import androidx.core.content.ContextCompat
import androidx.core.view.GravityCompat
import com.google.android.material.navigation.NavigationView
import androidx.recyclerview.widget.LinearLayoutManager
import hcmute.edu.vn.dang_gia_huy.R
import hcmute.edu.vn.dang_gia_huy.databinding.ActivityMainBinding
import hcmute.edu.vn.dang_gia_huy.databinding.ContentMainBinding
import hcmute.edu.vn.dang_gia_huy.databinding.DialogAddTaskBinding
import hcmute.edu.vn.dang_gia_huy.providers.TodoCategoryDbHelper
import hcmute.edu.vn.dang_gia_huy.providers.TodoCategoryProvider
import hcmute.edu.vn.dang_gia_huy.services.SortMode
import hcmute.edu.vn.dang_gia_huy.services.TaskFilter
import hcmute.edu.vn.dang_gia_huy.services.TaskPriority
import hcmute.edu.vn.dang_gia_huy.services.TodoFilterService
import hcmute.edu.vn.dang_gia_huy.services.TodoNotificationService
import hcmute.edu.vn.dang_gia_huy.services.TodoReminderService
import hcmute.edu.vn.dang_gia_huy.services.TodoService
import hcmute.edu.vn.dang_gia_huy.services.TodoSyncService
import hcmute.edu.vn.dang_gia_huy.services.TodoTask
import hcmute.edu.vn.dang_gia_huy.services.TodoUndoService
import hcmute.edu.vn.dang_gia_huy.services.TodoVibrationService

import hcmute.edu.vn.dang_gia_huy.utils.TodoExportHelper
import android.net.ConnectivityManager
import hcmute.edu.vn.dang_gia_huy.utils.ThemeHelper
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * MainActivity – To-Do List App v1
 *
 * Services tích hợp:
 *  1. [TodoService]             – Bound Service quản lý task list
 *  2. [TodoReminderService]     – Bound Service kiểm tra deadline
 *  3. [TodoSyncService]         – Bound Service auto-sync định kỳ
 *  4. [TodoVibrationService]    – Bound Service haptic feedback
 *  5. [TodoNotificationService] – Foreground Service notification
 *  6. [TodoFilterService]       – Bound Service lọc/sort task
 *  7. [TodoUndoService]         – Bound Service undo xóa/sửa
 */
class MainActivity : AppCompatActivity(), NavigationView.OnNavigationItemSelectedListener {

    private lateinit var drawerBinding: ActivityMainBinding
    private lateinit var binding: ContentMainBinding
    private lateinit var adapter: TaskAdapter
    private var actionMode: ActionMode? = null

    // ─── User session ─────────────────────────────────────────────────────────
    private var currentUserId = ""

    private val sdf = SimpleDateFormat("dd/MM/yyyy", Locale("vi"))

    // ─── Services ─────────────────────────────────────────────────────────────
    private var todoService       : TodoService?             = null
    private var reminderService   : TodoReminderService?     = null
    private var syncService       : TodoSyncService?         = null
    private var vibrationService  : TodoVibrationService?    = null
    private var notificationService: TodoNotificationService? = null
    private var filterService     : TodoFilterService?       = null
    private var undoService       : TodoUndoService?         = null

    private var isTodoServiceBound        = false
    private var isReminderServiceBound    = false
    private var isSyncServiceBound        = false
    private var isVibrationServiceBound   = false
    private var isNotificationServiceBound= false
    private var isFilterServiceBound      = false
    private var isUndoServiceBound        = false

    // ─── Service Connections ──────────────────────────────────────────────────
    private val todoServiceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, binder: IBinder?) {
            todoService = (binder as TodoService.TodoBinder).getService()
            isTodoServiceBound = true

            // Lắng nghe sự kiện để thay thế BroadcastReceiver cũ
            todoService?.setTaskChangeListener(object: TodoService.TaskChangeListener {
                override fun onTasksChanged(action: String) {
                    runOnUiThread { refreshTaskList(); updateStats() }
                }
            })

            loadTasksFromDb()
        }
        override fun onServiceDisconnected(name: ComponentName?) { 
            todoService?.setTaskChangeListener(null)
            isTodoServiceBound = false
            todoService = null 
        }
    }

    private val reminderServiceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, binder: IBinder?) {
            reminderService = (binder as TodoReminderService.ReminderBinder).getService()
            isReminderServiceBound = true
        }
        override fun onServiceDisconnected(name: ComponentName?) { isReminderServiceBound = false; reminderService = null }
    }

    private val syncServiceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, binder: IBinder?) {
            syncService = (binder as TodoSyncService.SyncBinder).getService()
            isSyncServiceBound = true
            syncService?.syncListener = object : TodoSyncService.OnSyncListener {
                override fun onSyncComplete(timestamp: Long) {
                    runOnUiThread {
                        binding.tvSyncStatus.text =
                            "🔄 Đồng bộ lúc ${sdf.format(Date(timestamp))}"
                    }
                }
            }
            syncService?.startAutoSync()
        }
        override fun onServiceDisconnected(name: ComponentName?) { isSyncServiceBound = false; syncService = null }
    }

    private val vibrationServiceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, binder: IBinder?) {
            vibrationService = (binder as TodoVibrationService.VibrationBinder).getService()
            isVibrationServiceBound = true
        }
        override fun onServiceDisconnected(name: ComponentName?) { isVibrationServiceBound = false; vibrationService = null }
    }

    private val notificationServiceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, binder: IBinder?) {
            notificationService = (binder as TodoNotificationService.NotificationBinder).getService()
            isNotificationServiceBound = true
        }
        override fun onServiceDisconnected(name: ComponentName?) { isNotificationServiceBound = false; notificationService = null }
    }

    private val filterServiceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, binder: IBinder?) {
            filterService = (binder as TodoFilterService.FilterBinder).getService()
            isFilterServiceBound = true
            refreshTaskList()
        }
        override fun onServiceDisconnected(name: ComponentName?) { isFilterServiceBound = false; filterService = null }
    }

    private val undoServiceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, binder: IBinder?) {
            undoService = (binder as TodoUndoService.UndoBinder).getService()
            isUndoServiceBound = true
            updateUndoButton()
        }
        override fun onServiceDisconnected(name: ComponentName?) { isUndoServiceBound = false; undoService = null }
    }



    // ─── Lifecycle ────────────────────────────────────────────────────────────
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        drawerBinding = ActivityMainBinding.inflate(layoutInflater)
        binding = drawerBinding.mainContent
        setContentView(drawerBinding.root)
        setSupportActionBar(binding.toolbar)

        // Setup ActionBarDrawerToggle
        val toggle = ActionBarDrawerToggle(
            this, drawerBinding.drawerLayout, binding.toolbar,
            R.string.open_drawer, R.string.close_drawer
        )
        drawerBinding.drawerLayout.addDrawerListener(toggle)
        toggle.syncState()
        drawerBinding.navView.setNavigationItemSelectedListener(this)

        val sp = getSharedPreferences("TodoPrefs", MODE_PRIVATE)
        currentUserId = intent.getStringExtra("user_id") ?: sp.getString("user_email", "user@default.com") ?: "user@default.com"
        sp.edit().putString("user_email", currentUserId).apply()
        
        // Update Drawer Header
        val headerView = drawerBinding.navView.getHeaderView(0)
        val tvName = headerView.findViewById<TextView>(R.id.tv_header_name)
        val tvEmail = headerView.findViewById<TextView>(R.id.tv_header_email)
        val usersSp = getSharedPreferences("todo_users", MODE_PRIVATE)
        val userName = usersSp.getString("name_$currentUserId", "Người dùng Todo")
        tvName.text = userName
        tvEmail.text = currentUserId

        setupRecyclerView()
        setupFilterButtons()
        setupSortButtons()
        setupSearchBar()

        binding.btnAddTask.setOnClickListener { showAddEditTaskDialog(null) }

        requestNotificationPermission()

        // Cập nhật title nút theme toggle theo trạng thái hiện tại
        updateThemeMenuTitle()
    }

    override fun onStart() {
        super.onStart()
        bindService(Intent(this, TodoService::class.java),           todoServiceConnection,          BIND_AUTO_CREATE)
        bindService(Intent(this, TodoReminderService::class.java),   reminderServiceConnection,      BIND_AUTO_CREATE)
        bindService(Intent(this, TodoSyncService::class.java),       syncServiceConnection,          BIND_AUTO_CREATE)
        bindService(Intent(this, TodoVibrationService::class.java),  vibrationServiceConnection,     BIND_AUTO_CREATE)
        bindService(Intent(this, TodoFilterService::class.java),     filterServiceConnection,        BIND_AUTO_CREATE)
        bindService(Intent(this, TodoUndoService::class.java),       undoServiceConnection,          BIND_AUTO_CREATE)

        // Kích hoạt notification
        val notifIntent = Intent(this, TodoNotificationService::class.java)
        startService(notifIntent)
        bindService(notifIntent, notificationServiceConnection, BIND_AUTO_CREATE)
    }

    override fun onStop() {
        super.onStop()

        if (isTodoServiceBound)         { unbindService(todoServiceConnection);          isTodoServiceBound = false }
        if (isReminderServiceBound)     { unbindService(reminderServiceConnection);      isReminderServiceBound = false }
        if (isSyncServiceBound)         { unbindService(syncServiceConnection);          isSyncServiceBound = false }
        if (isVibrationServiceBound)    { unbindService(vibrationServiceConnection);     isVibrationServiceBound = false }
        if (isNotificationServiceBound) { unbindService(notificationServiceConnection);  isNotificationServiceBound = false }
        if (isFilterServiceBound)       { unbindService(filterServiceConnection);        isFilterServiceBound = false }
        if (isUndoServiceBound)         { unbindService(undoServiceConnection);          isUndoServiceBound = false }

        stopService(Intent(this, TodoNotificationService::class.java))
    }

    // ─── Setup ────────────────────────────────────────────────────────────────
    private fun setupRecyclerView() {
        adapter = TaskAdapter(
            tasks = emptyList(),
            onToggleComplete = { task -> performToggleComplete(task) },
            onEditClick      = { task -> showAddEditTaskDialog(task) }
        )
        binding.rvTasks.layoutManager = LinearLayoutManager(this)
        binding.rvTasks.adapter = adapter
    }

    private fun setupFilterButtons() {
        binding.btnFilterAll.setOnClickListener    { applyFilter(TaskFilter.ALL) }
        binding.btnFilterActive.setOnClickListener { applyFilter(TaskFilter.ACTIVE) }
        binding.btnFilterDone.setOnClickListener   { applyFilter(TaskFilter.DONE) }
    }

    private fun setupSortButtons() {
        binding.btnSortPriority.setOnClickListener  { applySortMode(SortMode.BY_PRIORITY) }
        binding.btnSortDeadline.setOnClickListener  { applySortMode(SortMode.BY_DEADLINE) }
        binding.btnSortDate.setOnClickListener      { applySortMode(SortMode.BY_DATE_CREATED) }
    }

    private fun setupSearchBar() {
        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                performSearch(s?.toString() ?: "")
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    // ─── Data Loading ─────────────────────────────────────────────────────────
    private fun loadTasksFromDb() {
        val tasks = TodoExportHelper.loadTasksForUser(this, currentUserId)
        todoService?.loadTasks(tasks)
        refreshTaskList()
        updateStats()
    }

    // ─── Filter / Sort / Search ───────────────────────────────────────────────
    private fun applyFilter(filter: TaskFilter) {
        filterService?.setFilter(filter)
        updateFilterButtonHighlight(filter)
        refreshTaskList()
    }

    private fun applySortMode(mode: SortMode) {
        filterService?.setSortMode(mode)
        refreshTaskList()
    }

    private fun performSearch(keyword: String) {
        val all = todoService?.tasks ?: return
        val result = filterService?.searchTasks(all, keyword) ?: all
        displayTasks(result)
    }

    private fun updateFilterButtonHighlight(filter: TaskFilter) {
        val active  = 1.0f; val dim = 0.45f
        binding.btnFilterAll.alpha    = if (filter == TaskFilter.ALL)    active else dim
        binding.btnFilterActive.alpha = if (filter == TaskFilter.ACTIVE) active else dim
        binding.btnFilterDone.alpha   = if (filter == TaskFilter.DONE)   active else dim
    }

    private fun refreshTaskList() {
        val all = todoService?.tasks ?: return
        val filtered = filterService?.applyFilterAndSort(all) ?: all
        displayTasks(filtered)
    }

    private fun displayTasks(tasks: List<TodoTask>) {
        adapter.updateTasks(tasks)
        binding.rvTasks.visibility  = if (tasks.isEmpty()) View.GONE else View.VISIBLE
        binding.layoutEmpty.visibility = if (tasks.isEmpty()) View.VISIBLE else View.GONE
    }

    // ─── Task Operations ──────────────────────────────────────────────────────
    private fun performAddTask(task: TodoTask) {
        // 1. Lưu DB bằng file Helper
        val savedId = TodoExportHelper.saveTask(this, task, currentUserId)
        val taskWithId = task.copy(id = if (savedId > 0) savedId else task.id)
        // 2. Cập nhật in-memory
        todoService?.addTask(taskWithId)
        // 3. Stats
        TodoExportHelper.recordTaskAdded(this, currentUserId)
        // 4. Nhắc deadline (chỉ gọi Notification Service, không dùng AlarmManager)
        if (taskWithId.deadline > 0) {
            val upcoming = reminderService?.getUpcomingDeadlines(listOf(taskWithId)) ?: emptyList()
            upcoming.forEach { notificationService?.notifyDeadlineAlert(it.title) }
        }
        // 5. Vibration + notification
        vibrationService?.vibrateOnTaskAdded()
        updateNotification()
        updateStats()
        updateUndoButton()
    }

    private fun performUpdateTask(updatedTask: TodoTask) {
        val old = todoService?.tasks?.find { it.id == updatedTask.id }
        if (old != null) undoService?.pushUpdate(old)
        // DB
        TodoExportHelper.updateTask(this, updatedTask, currentUserId)
        // In-memory
        todoService?.updateTask(updatedTask)
        vibrationService?.vibrateOnTaskAdded()
        updateStats()
        updateUndoButton()
    }

    private fun performDeleteTask(task: TodoTask) {
        undoService?.pushDelete(task)
        // DB
        TodoExportHelper.deleteTask(this, task.id)
        // In-memory
        todoService?.deleteTask(task.id)

        // Stats
        TodoExportHelper.recordTaskDeleted(this, currentUserId)
        vibrationService?.vibrateOnTaskDeleted()
        updateNotification()
        updateStats()
        updateUndoButton()
        Toast.makeText(this, "Đã xóa task. Nhấn Hoàn tác để khôi phục.", Toast.LENGTH_SHORT).show()
    }

    private fun performToggleComplete(task: TodoTask) {
        val updated = task.copy(isCompleted = !task.isCompleted)
        TodoExportHelper.updateTask(this, updated, currentUserId)
        todoService?.toggleComplete(task.id)
        if (updated.isCompleted) {
            TodoExportHelper.recordTaskCompleted(this, currentUserId)
            vibrationService?.vibrateOnTaskCompleted()
            
            val stats = TodoExportHelper.getStats(this, currentUserId)
            Toast.makeText(this, "🎉 Hoàn thành! Streak: ${stats.currentStreak} 🔥", Toast.LENGTH_SHORT).show()
        }
        updateStats()
        updateNotification()
        updateUndoButton()
    }

    private fun performUndo() {
        val snapshot = undoService?.pop() ?: run {
            Toast.makeText(this, "Không có gì để hoàn tác!", Toast.LENGTH_SHORT).show()
            return
        }
        when (snapshot.action) {
            TodoUndoService.UndoAction.DELETE -> {
                // Khôi phục task đã xóa
                val savedId = TodoExportHelper.saveTask(this, snapshot.task, currentUserId)
                val restored = snapshot.task.copy(id = if (savedId > 0) savedId else snapshot.task.id)
                todoService?.addTask(restored)
                Toast.makeText(this, "↩ Đã khôi phục task!", Toast.LENGTH_SHORT).show()
            }
            TodoUndoService.UndoAction.UPDATE -> {
                // Khôi phục task về trạng thái cũ
                TodoExportHelper.updateTask(this, snapshot.task, currentUserId)
                todoService?.updateTask(snapshot.task)
                Toast.makeText(this, "↩ Đã hoàn tác chỉnh sửa!", Toast.LENGTH_SHORT).show()
            }
        }
        vibrationService?.vibrateOnTaskAdded()
        updateStats()
        updateUndoButton()
    }

    // ─── Add/Edit Dialog ──────────────────────────────────────────────────────
    private fun showAddEditTaskDialog(existingTask: TodoTask?) {
        val dialogBinding = DialogAddTaskBinding.inflate(layoutInflater)
        var selectedPriority = existingTask?.priority ?: TaskPriority.MEDIUM
        var selectedDeadline = existingTask?.deadline ?: 0L

        // Lấy danh sách Categories từ SQLite
        val categories = getCategoriesFromDb()
        val catAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, categories)
        dialogBinding.etCategory.setAdapter(catAdapter)

        // Pre-fill if editing
        existingTask?.let {
            dialogBinding.etTaskTitle.setText(it.title)
            dialogBinding.etTaskDesc.setText(it.description)
            dialogBinding.etCategory.setText(it.category, false)
            if (it.deadline > 0) {
                selectedDeadline = it.deadline
                dialogBinding.tvSelectedDeadline.text = "📅 Hạn: ${sdf.format(Date(it.deadline))}"
                dialogBinding.tvSelectedDeadline.visibility = View.VISIBLE
            }
        }

        // Highlight current priority
        fun highlightPriority(p: TaskPriority) {
            dialogBinding.btnPriorityLow.alpha    = if (p == TaskPriority.LOW)    1f else 0.45f
            dialogBinding.btnPriorityMedium.alpha = if (p == TaskPriority.MEDIUM) 1f else 0.45f
            dialogBinding.btnPriorityHigh.alpha   = if (p == TaskPriority.HIGH)   1f else 0.45f
        }
        highlightPriority(selectedPriority)

        dialogBinding.btnPriorityLow.setOnClickListener    { selectedPriority = TaskPriority.LOW;    highlightPriority(selectedPriority) }
        dialogBinding.btnPriorityMedium.setOnClickListener { selectedPriority = TaskPriority.MEDIUM; highlightPriority(selectedPriority) }
        dialogBinding.btnPriorityHigh.setOnClickListener   { selectedPriority = TaskPriority.HIGH;   highlightPriority(selectedPriority) }

        dialogBinding.btnPickDeadline.setOnClickListener {
            val cal = Calendar.getInstance()
            DatePickerDialog(this, { _, year, month, day ->
                cal.set(year, month, day, 23, 59, 0)
                selectedDeadline = cal.timeInMillis
                dialogBinding.tvSelectedDeadline.text = "📅 Hạn: ${sdf.format(Date(selectedDeadline))}"
                dialogBinding.tvSelectedDeadline.visibility = View.VISIBLE
            }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
        }

        val title = if (existingTask == null) "Thêm Task mới" else "Chỉnh sửa Task"
        AlertDialog.Builder(this)
            .setTitle(title)
            .setView(dialogBinding.root)
            .setPositiveButton("Lưu") { _, _ ->
                val taskTitle = dialogBinding.etTaskTitle.text?.toString()?.trim() ?: ""
                if (taskTitle.isEmpty()) {
                    Toast.makeText(this, "Vui lòng nhập tiêu đề!", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                val category = dialogBinding.etCategory.text?.toString()?.trim()
                    .let { if (it.isNullOrEmpty()) "Chung" else it }

                if (existingTask == null) {
                    performAddTask(TodoTask(
                        title       = taskTitle,
                        description = dialogBinding.etTaskDesc.text?.toString()?.trim() ?: "",
                        priority    = selectedPriority,
                        category    = category,
                        deadline    = selectedDeadline
                    ))
                } else {
                    performUpdateTask(existingTask.copy(
                        title       = taskTitle,
                        description = dialogBinding.etTaskDesc.text?.toString()?.trim() ?: "",
                        priority    = selectedPriority,
                        category    = category,
                        deadline    = selectedDeadline
                    ))
                }
            }
            .setNeutralButton(if (existingTask != null) "🗑 Xóa" else "Hủy") { _, _ ->
                if (existingTask != null) performDeleteTask(existingTask)
            }
            .setNegativeButton("Hủy", null)
            .show()
    }

    // ─── Stats + UI updates ───────────────────────────────────────────────────
    private fun updateStats() {
        val stats = TodoExportHelper.getStats(this, currentUserId)
        val total     = todoService?.totalCount ?: 0
        val completed = todoService?.completedCount ?: 0
        binding.tvTotalTasks.text     = total.toString()
        binding.tvCompletedTasks.text = completed.toString()
        binding.tvStreak.text         = stats.currentStreak.toString()
    }

    private fun updateNotification() {
        val total     = todoService?.totalCount ?: 0
        val completed = todoService?.completedCount ?: 0
        notificationService?.updateTaskCount(total, completed)
    }

    private fun updateUndoButton() {
        // Cập nhật trạng thái Undo trong Contextual Menu (nếu cần) thay vì button riêng
        // Button Undo đã được dời vào menu ngữ cảnh (action_undo).
    }

    private fun getCategoriesFromDb(): List<String> {
        val cats = mutableListOf<String>()
        try {
            val cursor = contentResolver.query(
                TodoCategoryProvider.CONTENT_URI, 
                arrayOf(TodoCategoryDbHelper.COL_NAME), 
                null, null, null
            )
            cursor?.use { c ->
                while (c.moveToNext()) {
                    cats.add(c.getString(c.getColumnIndexOrThrow(TodoCategoryDbHelper.COL_NAME)))
                }
            }
        } catch (e: Exception) { 
            cats.addAll(listOf("Chung", "Công việc", "Cá nhân", "Học tập")) 
        }
        if (cats.isEmpty()) cats.addAll(listOf("Chung", "Công việc", "Cá nhân", "Học tập"))
        return cats
    }

    private fun shareTasksCsv() {
        val tasks = todoService?.tasks ?: return
        val intent = TodoExportHelper.exportTasksAndShare(this, tasks)
        if (intent != null) {
            startActivity(Intent.createChooser(intent, "Chia sẻ danh sách task"))
        } else {
            Toast.makeText(this, "Chưa có task để xuất!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showStatsDialog() {
        val stats = TodoExportHelper.getStats(this, currentUserId)
        val total     = todoService?.totalCount ?: 0
        val completed = todoService?.completedCount ?: 0
        val pending   = total - completed
        val overdue   = reminderService?.getOverdueTasks(todoService?.tasks ?: emptyList())?.size ?: 0

        val msg = """
📋 Tổng task: $total
✅ Đã hoàn thành: $completed
⏳ Còn lại: $pending
⚠️ Quá hạn: $overdue

📊 Thống kê tổng:
• Tổng đã thêm: ${stats.totalAdded}
• Tổng hoàn thành: ${stats.totalCompleted}
• Tổng đã xóa: ${stats.totalDeleted}
🔥 Streak hiện tại: ${stats.currentStreak}
🏆 Streak tốt nhất: ${stats.bestStreak}
        """.trimIndent()

        AlertDialog.Builder(this)
            .setTitle("📊 Thống kê To-Do")
            .setMessage(msg)
            .setPositiveButton("Đóng", null)
            .setNeutralButton("📤 Xuất CSV") { _, _ -> shareTasksCsv() }
            .show()
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)
                != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 1001)
            }
        }
    }

    // ─── Contextual Action Mode (Long Press) ──────────────────────────────────
    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        // No top-level menu needed; use long-press contextual action mode
        return false
    }

    private val actionModeCallback = object : ActionMode.Callback {
        override fun onCreateActionMode(mode: ActionMode?, menu: Menu?): Boolean {
            mode?.menuInflater?.inflate(R.menu.contextual_menu, menu)
            mode?.title = "⚙ Tùy chọn"
            return true
        }
        override fun onPrepareActionMode(mode: ActionMode?, menu: Menu?): Boolean {
            menu?.findItem(R.id.action_sound)?.title =
                if (reminderService?.isSoundEnabled() == true) "🔕 Tắt âm thông báo" else "🔔 Bật âm thông báo"
            menu?.findItem(R.id.action_sync)?.title =
                if (syncService?.isSyncEnabled() == true) "⏸ Tắt Auto-Sync" else "▶ Bật Auto-Sync"
            menu?.findItem(R.id.action_vibration)?.title =
                if (vibrationService?.isVibrationEnabled() == true) "📳 Tắt Rung" else "📳 Bật Rung"
            menu?.findItem(R.id.action_undo)?.isEnabled = undoService?.canUndo == true
            return true
        }
        override fun onActionItemClicked(mode: ActionMode?, item: MenuItem?): Boolean {
            return when (item?.itemId) {
                R.id.action_clear_done -> {
                    val doneTasks = todoService?.tasks?.filter { it.isCompleted } ?: emptyList()
                    doneTasks.forEach { TodoExportHelper.deleteTask(this@MainActivity, it.id) }
                    todoService?.loadTasks(
                        TodoExportHelper.loadTasksForUser(this@MainActivity, currentUserId)
                    )
                    refreshTaskList(); updateStats()
                    Toast.makeText(this@MainActivity, "Đã xóa ${doneTasks.size} task đã xong.", Toast.LENGTH_SHORT).show()
                    mode?.finish(); true
                }
                R.id.action_history -> { showStatsDialog(); mode?.finish(); true }
                R.id.action_sound -> {
                    val svc = reminderService ?: return false
                    svc.setSoundEnabled(!svc.isSoundEnabled())
                    mode?.invalidate(); true
                }
                R.id.action_sync -> {
                    val svc = syncService ?: return false
                    if (svc.isSyncEnabled()) svc.setSyncEnabled(false) else { svc.setSyncEnabled(true); svc.startAutoSync() }
                    mode?.invalidate(); true
                }
                R.id.action_vibration -> {
                    val svc = vibrationService ?: return false
                    svc.setVibrationEnabled(!svc.isVibrationEnabled())
                    mode?.invalidate(); true
                }
                R.id.action_undo -> { performUndo(); mode?.finish(); true }
                R.id.action_export -> { shareTasksCsv(); mode?.finish(); true }
                R.id.action_logout -> {
                    getSharedPreferences("todo_session", MODE_PRIVATE).edit().clear().apply()
                    startActivity(Intent(this@MainActivity, LoginActivity::class.java).also {
                        it.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    })
                    true
                }
                else -> false
            }
        }
        override fun onDestroyActionMode(mode: ActionMode?) { actionMode = null }
    }

    // Bind long press to toolbar to open action mode
    override fun onOptionsItemSelected(item: MenuItem): Boolean = super.onOptionsItemSelected(item)
    override fun onNavigationItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.nav_home -> { } // Vẫn ở trang chủ
            R.id.nav_pomodoro -> {
                startActivity(Intent(this, PomodoroActivity::class.java))
            }
            R.id.nav_stats -> {
                startActivity(Intent(this, StatsActivity::class.java))
            }
            R.id.nav_profile -> {
                startActivity(Intent(this, ProfileActivity::class.java))
            }
            R.id.nav_toggle_theme -> {
                // Toggle Dark/Light Mode và recreate Activity
                ThemeHelper.toggleTheme(this)
                // Đóng drawer tước, sau đó recreate để apply theme
                drawerBinding.drawerLayout.closeDrawer(GravityCompat.START)
                recreate()
                return true
            }
            R.id.nav_logout -> {
                // Xoá session
                val sp = getSharedPreferences("TodoPrefs", MODE_PRIVATE)
                sp.edit().clear().apply()
                getSharedPreferences("todo_session", MODE_PRIVATE).edit().clear().apply()
                // Thoát về Login
                val intent = Intent(this, LoginActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
            }
        }
        drawerBinding.drawerLayout.closeDrawer(GravityCompat.START)
        return true
    }

    /** Cập nhật text của nút toggle theo mode hiện tại */
    private fun updateThemeMenuTitle() {
        val isDark = ThemeHelper.isDarkMode(this)
        val menu = drawerBinding.navView.menu
        menu.findItem(R.id.nav_toggle_theme)?.title =
            if (isDark) "☀️ Chuyển Light Mode" else "🌙 Chuyển Dark Mode"
    }

    override fun onBackPressed() {
        if (drawerBinding.drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerBinding.drawerLayout.closeDrawer(GravityCompat.START)
        } else {
            super.onBackPressed()
        }
    }
}
