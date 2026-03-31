package hcmute.edu.vn.dang_gia_huy.ui

// Color import removed – using ContextCompat.getColor instead
import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageButton
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import hcmute.edu.vn.dang_gia_huy.R
import hcmute.edu.vn.dang_gia_huy.services.TaskPriority
import hcmute.edu.vn.dang_gia_huy.services.TodoTask
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * TaskAdapter – RecyclerView Adapter hiển thị danh sách task.
 */
class TaskAdapter(
    private var tasks: List<TodoTask>,
    private val onToggleComplete: (TodoTask) -> Unit,
    private val onEditClick: (TodoTask) -> Unit
) : RecyclerView.Adapter<TaskAdapter.TaskViewHolder>() {

    private val sdf = SimpleDateFormat("dd/MM/yyyy", Locale("vi"))

    inner class TaskViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val cbDone      : CheckBox    = view.findViewById(R.id.cb_task_done)
        val tvTitle     : TextView    = view.findViewById(R.id.tv_task_title)
        val tvCategory  : TextView    = view.findViewById(R.id.tv_task_category)
        val tvDeadline  : TextView    = view.findViewById(R.id.tv_task_deadline)
        val tvDesc      : TextView    = view.findViewById(R.id.tv_task_desc)
        val vPriority   : View        = view.findViewById(R.id.v_priority_bar)
        // 🛠 Fix: Đổi từ MaterialButton sang ImageButton để khớp với layout item_task.xml
        val btnEdit     : ImageButton = view.findViewById(R.id.btn_edit_task)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_task, parent, false)
        return TaskViewHolder(view)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        val task = tasks[position]
        val ctx  = holder.itemView.context

        // Checkbox
        holder.cbDone.setOnCheckedChangeListener(null)
        holder.cbDone.isChecked = task.isCompleted
        holder.cbDone.setOnCheckedChangeListener { _, _ -> onToggleComplete(task) }

        // Title với strikethrough nếu đã xong
        holder.tvTitle.text = task.title
        if (task.isCompleted) {
            holder.tvTitle.paintFlags = holder.tvTitle.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
            holder.tvTitle.setTextColor(ContextCompat.getColor(ctx, R.color.color_hint))
        } else {
            holder.tvTitle.paintFlags = holder.tvTitle.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
            holder.tvTitle.setTextColor(ContextCompat.getColor(ctx, R.color.color_text_primary))
        }

        // Category
        holder.tvCategory.text = task.category

        // Deadline
        if (task.deadline > 0) {
            holder.tvDeadline.visibility = View.VISIBLE
            val deadlineText = "📅 ${sdf.format(Date(task.deadline))}"
            val isOverdue = !task.isCompleted && task.deadline < System.currentTimeMillis()
            holder.tvDeadline.text = deadlineText
            holder.tvDeadline.setTextColor(
                if (isOverdue) ContextCompat.getColor(ctx, R.color.color_priority_high)
                else ContextCompat.getColor(ctx, R.color.color_hint)
            )
        } else {
            holder.tvDeadline.visibility = View.GONE
        }

        // Priority color bar
        val priorityColor = when (task.priority) {
            TaskPriority.HIGH   -> ContextCompat.getColor(ctx, R.color.color_priority_high)
            TaskPriority.MEDIUM -> ContextCompat.getColor(ctx, R.color.color_priority_medium)
            TaskPriority.LOW    -> ContextCompat.getColor(ctx, R.color.color_priority_low)
        }
        holder.vPriority.setBackgroundColor(priorityColor)

        // Description
        if (task.description.isNotBlank()) {
            holder.tvDesc.visibility = View.VISIBLE
            holder.tvDesc.text = task.description
            if (task.isCompleted) {
                holder.tvDesc.paintFlags = holder.tvDesc.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
            } else {
                holder.tvDesc.paintFlags = holder.tvDesc.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
            }
        } else {
            holder.tvDesc.visibility = View.GONE
        }

        holder.btnEdit.setOnClickListener { onEditClick(task) }
        
        // Cho phép bấm vào cả thẻ item để xem hoặc sửa nhanh
        holder.itemView.setOnClickListener { onEditClick(task) }
    }

    override fun getItemCount() = tasks.size

    fun updateTasks(newTasks: List<TodoTask>) {
        tasks = newTasks
        notifyDataSetChanged()
    }
}
