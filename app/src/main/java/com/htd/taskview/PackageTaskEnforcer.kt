package com.htd.taskview

import android.app.ActivityManager
import android.app.ActivityTaskManager
import android.app.TaskStackListener
import android.content.ComponentName
import android.content.Context
import android.os.Build
import androidx.annotation.RequiresApi

class PackageTaskEnforcer(
    private val context: Context,
    private val pkg: String,
    private val targetDisplayId: Int
) : TaskStackListener() {

    private val atm by lazy {
        Class.forName("android.app.ActivityTaskManager")
            .getMethod("getService").invoke(null)
    }

    override fun onTaskCreated(taskId: Int, cn: ComponentName?) {
//        ActivityTaskManager.getService().moveRootTaskToDisplay(
//            taskId,
//            targetDisplayId
//        )
        ActivityTaskManager.getService().setTaskResizeable(taskId, 1)
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    override fun onTaskMovedToFront(task: ActivityManager.RunningTaskInfo?) {
//        ActivityTaskManager.getService().moveRootTaskToDisplay(
//            task!!.taskId,
//            targetDisplayId
//        )
        ActivityTaskManager.getService().setTaskResizeable(task!!.taskId, 1)
    }

    private fun moveToTarget(taskId: Int) {
        try {
            // IActivityTaskManager#moveTaskToDisplay(int taskId, int displayId, boolean toTop)
            val m = atm.javaClass.getMethod(
                "moveTaskToDisplay",
                Int::class.javaPrimitiveType,
                Int::class.javaPrimitiveType,
                Boolean::class.javaPrimitiveType
            )
            m.invoke(atm, taskId, targetDisplayId, true)
        } catch (t: Throwable) {
            // Fallback "cứng": remove + relaunch vào TaskView (nếu cần kiosk cứng tay)
            // removeAndRelaunchIntoTaskView(taskId)
        }
    }
}


