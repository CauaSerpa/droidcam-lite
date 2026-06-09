package com.caua.droidcamlite

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

import android.widget.Button

import com.caua.droidcamlite.camera.CameraManager
import com.caua.droidcamlite.camera.ImageUtils
import com.caua.droidcamlite.network.FrameBuffer
import com.caua.droidcamlite.network.StreamServer

class MainActivity : AppCompatActivity() {

    private lateinit var previewView: PreviewView

    private lateinit var btnStart: Button
    private lateinit var btnStop: Button

    private lateinit var cameraManager: CameraManager
    private lateinit var streamServer: StreamServer

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(
            findViewById(android.R.id.content)
        ) { view, insets ->
            val navBar =
                insets.getInsets(
                    WindowInsetsCompat.Type.navigationBars()
                )

            view.setPadding(
                0,
                0,
                0,
                navBar.bottom
            )

            insets
        }

        previewView = findViewById(R.id.previewView)

        btnStart = findViewById(R.id.btnStart)
        btnStop = findViewById(R.id.btnStop)

        cameraManager = CameraManager(this)
        streamServer = StreamServer()

        btnStart.setOnClickListener {

            btnStart.isEnabled = false
            btnStop.isEnabled = true

            streamServer.start()

            cameraManager.start(
                previewView
            ) { image ->

                val jpeg =
                    ImageUtils.imageProxyToJpeg(image)

                FrameBuffer.currentFrame = jpeg

                Log.d(
                    "JPEG",
                    "Tamanho: ${jpeg.size} bytes"
                )

                image.close()

            }

        }

        btnStop.setOnClickListener {

            btnStart.isEnabled = true
            btnStop.isEnabled = false

            cameraManager.stop()
            streamServer.stop()

        }

        if (
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.CAMERA
            ) != PackageManager.PERMISSION_GRANTED
        ) {

            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.CAMERA),
                100
            )

        }
    }

    private fun startCamera() {

        val cameraProviderFuture =
            ProcessCameraProvider.getInstance(this)

        cameraProviderFuture.addListener({

            val cameraProvider =
                cameraProviderFuture.get()

            val preview =
                Preview.Builder().build()

            preview.surfaceProvider =
                previewView.surfaceProvider

            cameraProvider.unbindAll()

            cameraProvider.bindToLifecycle(
                this,
                CameraSelector.DEFAULT_BACK_CAMERA,
                preview
            )

        }, ContextCompat.getMainExecutor(this))
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {

        super.onRequestPermissionsResult(
            requestCode,
            permissions,
            grantResults
        )

        if (
            requestCode == 100 &&
            grantResults.isNotEmpty() &&
            grantResults[0] == PackageManager.PERMISSION_GRANTED
        ) {

            startCamera()

        }
    }
}