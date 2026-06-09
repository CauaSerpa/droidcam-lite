package com.caua.droidcamlite.camera

import android.content.Context
import android.util.Log
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import android.util.Size
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.core.resolutionselector.ResolutionStrategy
import java.util.concurrent.Executors

class CameraManager(
    private val context: Context
) {

    companion object {
        private const val TAG = "CameraManager"
    }

    private val cameraExecutor =
        Executors.newSingleThreadExecutor()

    private var cameraProvider: ProcessCameraProvider? = null

    fun start(
        previewView: PreviewView,
        frameListener: FrameListener
    ) {

        val cameraProviderFuture =
            ProcessCameraProvider.getInstance(context)

        cameraProviderFuture.addListener({

            cameraProvider =
                cameraProviderFuture.get()

            val preview =
                Preview.Builder()

                    .setResolutionSelector(
                        ResolutionSelector.Builder()
                            .setResolutionStrategy(
                                ResolutionStrategy(
                                    Size(1920, 1080),
                                    ResolutionStrategy.FALLBACK_RULE_CLOSEST_HIGHER_THEN_LOWER
                                )
                            )
                            .build()
                    )

                    .build()

            preview.surfaceProvider =
                previewView.surfaceProvider

            val imageAnalysis =
                ImageAnalysis.Builder()

                    .setResolutionSelector(
                        ResolutionSelector.Builder()
                            .setResolutionStrategy(
                                ResolutionStrategy(
                                    Size(1920, 1080),
                                    ResolutionStrategy.FALLBACK_RULE_CLOSEST_HIGHER_THEN_LOWER
                                )
                            )
                            .build()
                    )

                    .setBackpressureStrategy(
                        ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST
                    )

                    .build()

            imageAnalysis.setAnalyzer(
                cameraExecutor
            ) { image ->

                Log.d(
                    "CAMERA",
                    "${image.width}x${image.height}"
                )

                frameListener.onFrame(image)
            }

            cameraProvider?.unbindAll()

            cameraProvider?.bindToLifecycle(
                context as androidx.lifecycle.LifecycleOwner,
                CameraSelector.DEFAULT_BACK_CAMERA,
                preview,
                imageAnalysis
            )

            Log.d(TAG, "CameraManager iniciado")

        }, ContextCompat.getMainExecutor(context))
    }

    fun stop() {

        cameraProvider?.unbindAll()

        cameraExecutor.shutdown()

        Log.d(
            TAG,
            "CameraManager parado"
        )
    }
}