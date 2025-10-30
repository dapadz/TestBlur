package com.dapadz.blur

import android.graphics.Bitmap
import android.util.Size
import androidx.core.graphics.scale

object Blur {

    fun Bitmap.blur(
        radius: Int,
        compress: Boolean = true,
        strategy: BlurStrategy = StackBlurStrategy()
    ): Bitmap {
        val maxHeight = 250; val maxWidth = 250
        val bitmap = if (!compress) this else {
            val size = when {
                width > height -> {
                    val ratio: Int = width / maxWidth
                    Size(maxWidth, height / ratio)
                }
                height < width -> {
                    val ratio: Int = height / maxHeight
                    Size(width / ratio, maxHeight)
                }
                else -> Size(width, height)
            }
            scale(size.width, size.height)
        }
        return strategy.blur(bitmap, radius)
    }

}