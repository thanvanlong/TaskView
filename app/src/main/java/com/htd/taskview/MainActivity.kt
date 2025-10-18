package com.htd.taskview

import android.app.ActivityOptions
import android.content.Intent
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.hardware.input.InputManager
import android.os.Build
import android.os.Bundle
import android.util.DisplayMetrics
import android.util.Log
import android.view.InputEvent
import android.view.SurfaceHolder
import android.view.WindowManager
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity(), SurfaceHolder.Callback {
    lateinit var virtualDisplay: VirtualDisplay
    @RequiresApi(Build.VERSION_CODES.P)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val surfaceView = findViewById<android.view.SurfaceView>(R.id.task_view)

        surfaceView.holder.addCallback(this)

        surfaceView.setOnTouchListener { view, motionEvent ->
            injectInputEvent(motionEvent)
            true
        }
    }

    private fun getBaseDisplayDensity(): Int {
        val metrics = DisplayMetrics()
        this.getSystemService(WindowManager::class.java).defaultDisplay.getMetrics(metrics)
        return metrics.densityDpi
    }

    override fun onDestroy() {
        virtualDisplay.release()
        super.onDestroy()
    }

    override fun surfaceChanged(p0: SurfaceHolder, p1: Int, p2: Int, p3: Int) {
        if (!::virtualDisplay.isInitialized) {
            virtualDisplay.resize(
                p2,
                p3,
                getBaseDisplayDensity()
            )
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override fun surfaceCreated(p0: SurfaceHolder) {
        val displayManager = getSystemService(
            DisplayManager::class.java
        ) as DisplayManager
        val surfaceView = findViewById<android.view.SurfaceView>(R.id.task_view)

        val width: Int = surfaceView.width
        val height: Int = surfaceView.height
        virtualDisplay = displayManager.createVirtualDisplay(
            "ActivityViewVirtualDisplay@" + System.identityHashCode(
                this
            ), width, height, this.getBaseDisplayDensity(), p0.surface, 9)

        Log.d("anth", "surfaceCreated: displayId=${virtualDisplay.display.displayId}")
        val intent = Intent()
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        intent.setClassName("com.damoa.dv", "com.damoa.dv.activitys.devmanager.DeviceManagerActivity")
        val option = ActivityOptions.makeBasic().apply {
            launchDisplayId = virtualDisplay.display.displayId
        }

        startActivity(intent, option.toBundle())
    }

    override fun surfaceDestroyed(p0: SurfaceHolder) {
        virtualDisplay.release()
    }

    private fun injectInputEvent(event: InputEvent): Boolean {
        try {
            val displayId: Int = virtualDisplay.getDisplay().getDisplayId()
            event.setDisplayId(displayId)
            val result: Boolean = InputManager.getInstance().injectInputEvent(event, 0)
            return result
        } catch (var4: Exception) {
            return false
        }
    }
}