package com.caua.droidcamlite.camera

import androidx.camera.core.ImageProxy

fun interface FrameListener {
    fun onFrame(image: ImageProxy)
}