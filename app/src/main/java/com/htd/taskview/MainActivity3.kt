package com.htd.taskview

import android.app.ActivityOptions
import android.app.ActivityTaskManager
import android.app.PendingIntent
import android.app.TaskStackListener
import android.app.TaskView
import android.content.ComponentName
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.util.Log
import android.view.Window
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity3 : AppCompatActivity(){
    lateinit var taskView: TaskView
    @RequiresApi(Build.VERSION_CODES.P)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main3)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        taskView = findViewById(R.id.task_view)

        try {
            val field = Window::class.java.getDeclaredField("mPrivateFlags")
            field.isAccessible = true
            val old = field.getInt(window)
            field.setInt(window, old or 0x00000040) // trusted overlay
        } catch (e: Exception) {
            e.printStackTrace()
        }

        val callback = object : TaskView.StateCallback() {
            override fun onTaskViewReady(view: TaskView) {
                view.postDelayed(
                    {
                        val intent = Intent()
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                        intent.component = ComponentName("com.damoa.dv", "com.damoa.dv.activitys.devmanager.DeviceManagerActivity")
                        view.startActivity(PendingIntent.getActivity(view.context, 0, intent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT))
                    },
                    500
                )
            }

            override fun onTaskViewDestroyed(view: TaskView) {

            }

            @RequiresApi(Build.VERSION_CODES.Q)
            override fun onTaskMovedToFront(stackInfo: ActivityTaskManager.RootTaskInfo?) {
                super.onTaskMovedToFront(stackInfo)

            }
        }
        taskView.setCallback(callback)


    }
}