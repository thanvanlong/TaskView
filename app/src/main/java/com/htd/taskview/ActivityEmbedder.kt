package com.htd.taskview

import android.app.Activity
import android.app.PendingIntent
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.util.Log
import android.view.ViewGroup
import android.widget.FrameLayout

class ActivityEmbedder(
    private val activity: Activity,
    private val container: ViewGroup
) {
    private var activityView: Any? = null

    fun createAndStartEmbeddedActivity() {
        try {
            val activityViewClass = Class.forName("android.app.TaskView")

            val constructor = activityViewClass.getConstructor(Context::class.java)
            activityView = constructor.newInstance(activity)

            val activityViewInstance = activityView as? android.view.View
            container.addView(
                activityViewInstance,
                FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT,
                    FrameLayout.LayoutParams.MATCH_PARENT
                )
            )

            activityViewInstance?.post {
                val intent = Intent()
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                intent.setClassName("com.damoa.dv", "com.damoa.dv.activitys.devmanager.DeviceManagerActivity")

                val startActivityMethod = activityViewClass.getMethod(
                    "startActivity",
                    PendingIntent::class.java
                )
                startActivityMethod.invoke(activityView, PendingIntent.getActivity(activityViewInstance.context, 0, intent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT))
            }

        } catch (e: Exception) {
            Log.e("anth", "createAndStartEmbeddedActivity: ", e)
            e.printStackTrace()
        }
    }

    fun release() {
        try {
            val activityViewClass = Class.forName("android.app.TaskView")
            val releaseMethod = activityViewClass.getMethod("release")
            releaseMethod.invoke(activityView)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
