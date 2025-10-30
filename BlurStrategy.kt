package com.dapadz.blur

import android.graphics.Bitmap

sealed interface BlurStrategy {

    fun blur(
        bitmap: Bitmap,
        radius: Int,
    ): Bitmap

}