import os

base_dir = r"d:\laptrinhdidongh\Material\Project6\app\src\main"
receivers_dir = os.path.join(base_dir, "java", "hcmute", "edu", "vn", "dang_gia_huy", "receivers")

os.makedirs(receivers_dir, exist_ok=True)

# 1. BatteryLowReceiver
battery_code = """package hcmute.edu.vn.dang_gia_huy.receivers

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class BatteryLowReceiver : BroadcastReceiver() {
    var onBatteryStateChanged: ((Boolean) -> Unit)? = null

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_BATTERY_LOW -> onBatteryStateChanged?.invoke(true)
            Intent.ACTION_BATTERY_OKAY -> onBatteryStateChanged?.invoke(false)
        }
    }
}
"""

# 2. ScreenStateReceiver
screen_code = """package hcmute.edu.vn.dang_gia_huy.receivers

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class ScreenStateReceiver : BroadcastReceiver() {
    var onScreenStateChanged: ((Boolean) -> Unit)? = null

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_SCREEN_OFF -> onScreenStateChanged?.invoke(false)
            Intent.ACTION_SCREEN_ON -> onScreenStateChanged?.invoke(true)
        }
    }
}
"""

# 3. AudioBecomingNoisyReceiver
audio_code = """package hcmute.edu.vn.dang_gia_huy.receivers

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.AudioManager

class AudioBecomingNoisyReceiver : BroadcastReceiver() {
    var onAudioNoisy: (() -> Unit)? = null

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == AudioManager.ACTION_AUDIO_BECOMING_NOISY) {
            onAudioNoisy?.invoke()
        }
    }
}
"""

# 4. DailyReminderReceiver
reminder_code = """package hcmute.edu.vn.dang_gia_huy.receivers

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import hcmute.edu.vn.dang_gia_huy.services.GameNotificationService

class DailyReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val serviceIntent = Intent(context, GameNotificationService::class.java).apply {
            action = "ACTION_SHOW_REMINDER"
        }
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            context.startForegroundService(serviceIntent)
        } else {
            context.startService(serviceIntent)
        }
    }
}
"""

# 5. TicTacToeWidgetProvider
widget_code = """package hcmute.edu.vn.dang_gia_huy.receivers

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import hcmute.edu.vn.dang_gia_huy.R
import hcmute.edu.vn.dang_gia_huy.ui.MainActivity

class TicTacToeWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    companion object {
        fun updateAppWidget(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int) {
            val views = RemoteViews(context.packageName, R.layout.widget_tic_tac_toe)
            
            val intent = Intent(context, MainActivity::class.java)
            val pendingIntent = PendingIntent.getActivity(
                context, 0, intent, 
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_container, pendingIntent)
            
            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
"""

# Write Kotlin files
with open(os.path.join(receivers_dir, "BatteryLowReceiver.kt"), "w", encoding="utf-8") as f: f.write(battery_code)
with open(os.path.join(receivers_dir, "ScreenStateReceiver.kt"), "w", encoding="utf-8") as f: f.write(screen_code)
with open(os.path.join(receivers_dir, "AudioBecomingNoisyReceiver.kt"), "w", encoding="utf-8") as f: f.write(audio_code)
with open(os.path.join(receivers_dir, "DailyReminderReceiver.kt"), "w", encoding="utf-8") as f: f.write(reminder_code)
with open(os.path.join(receivers_dir, "TicTacToeWidgetProvider.kt"), "w", encoding="utf-8") as f: f.write(widget_code)

# Create Widget resources
layout_dir = os.path.join(base_dir, "res", "layout")
os.makedirs(layout_dir, exist_ok=True)
widget_layout_code = """<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:id="@+id/widget_container"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="#FF6200EE"
    android:gravity="center"
    android:padding="8dp"
    android:orientation="vertical">

    <TextView
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:text="Tic Tac Toe"
        android:textColor="#FFFFFF"
        android:textSize="18sp"
        android:textStyle="bold" />

    <TextView
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:text="Chạm để mở game!"
        android:textColor="#DDDDDD"
        android:textSize="12sp" />
</LinearLayout>
"""
with open(os.path.join(layout_dir, "widget_tic_tac_toe.xml"), "w", encoding="utf-8") as f: f.write(widget_layout_code)

xml_dir = os.path.join(base_dir, "res", "xml")
os.makedirs(xml_dir, exist_ok=True)
widget_info_code = """<?xml version="1.0" encoding="utf-8"?>
<appwidget-provider xmlns:android="http://schemas.android.com/apk/res/android"
    android:minWidth="110dp"
    android:minHeight="40dp"
    android:updatePeriodMillis="86400000"
    android:initialLayout="@layout/widget_tic_tac_toe"
    android:resizeMode="horizontal|vertical"
    android:widgetCategory="home_screen" />
"""
with open(os.path.join(xml_dir, "tic_tac_toe_widget_info.xml"), "w", encoding="utf-8") as f: f.write(widget_info_code)

# Schedule alarm in a helper
utils_dir = os.path.join(base_dir, "java", "hcmute", "edu", "vn", "dang_gia_huy", "utils")
alarm_helper_code = """package hcmute.edu.vn.dang_gia_huy.utils

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import hcmute.edu.vn.dang_gia_huy.receivers.DailyReminderReceiver
import java.util.Calendar

object AlarmHelper {
    fun scheduleDailyReminder(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, DailyReminderReceiver::class.java)
        
        val pendingIntent = PendingIntent.getBroadcast(
            context, 
            0, 
            intent, 
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val calendar = Calendar.getInstance().apply {
            timeInMillis = System.currentTimeMillis()
            add(Calendar.DAY_OF_YEAR, 1) // Hẹn 1 ngày sau
            set(Calendar.HOUR_OF_DAY, 19) // 7h tối
            set(Calendar.MINUTE, 0)
        }

        alarmManager.setRepeating(
            AlarmManager.RTC_WAKEUP,
            calendar.timeInMillis,
            AlarmManager.INTERVAL_DAY,
            pendingIntent
        )
    }
}
"""
with open(os.path.join(utils_dir, "AlarmHelper.kt"), "w", encoding="utf-8") as f: f.write(alarm_helper_code)

print("Files generated successfully.")
