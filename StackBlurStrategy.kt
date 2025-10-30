package com.dapadz.blur

import android.graphics.Bitmap
import kotlin.math.abs

class StackBlurStrategy: BlurStrategy {

    override fun blur(
        bitmap: Bitmap,
        radius: Int
    ): Bitmap {

        val width = bitmap.width
        val height = bitmap.height
        val totalPixels = width * height

        val inputPixels = IntArray(totalPixels)
        val tempPixels = IntArray(totalPixels)
        val outputPixels = IntArray(totalPixels)

        bitmap.getPixels(inputPixels, 0, width, 0, 0, width, height)

        val weightValues = calculateRadiusWeight(radius)
        val weightSum = weightValues.sum()

        //Горизонтальное размытие
        for (y in 0 until height) {

            val rowOffset = y * width

            for (x in 0 until width) {
                var alphaSum = 0L
                var redSum = 0L
                var greenSum = 0L
                var blueSum = 0L
                var weightIndex = 0

                for (pixelOffsetX in -radius..radius) {
                    val sampleX = (x + pixelOffsetX).coerceIn(0, width - 1)
                    val color = inputPixels[rowOffset + sampleX]
                    val weight = weightValues[weightIndex++]
                    alphaSum += ((color ushr 24) and 0xFF) * weight
                    redSum += ((color ushr 16) and 0xFF) * weight
                    greenSum += ((color ushr 8) and 0xFF) * weight
                    blueSum += (color and 0xFF) * weight
                }

                val newAlpha = (alphaSum / weightSum).toInt().coerceIn(0, 255)
                val newRed = (redSum / weightSum).toInt().coerceIn(0, 255)
                val newGreen = (greenSum / weightSum).toInt().coerceIn(0, 255)
                val newBlue = (blueSum / weightSum).toInt().coerceIn(0, 255)

                tempPixels[rowOffset + x] = (newAlpha shl 24) or (newRed shl 16) or (newGreen shl 8) or newBlue
            }
        }

        //Вертикальное размытие
        for (x in 0 until width) {
            for (y in 0 until height) {
                var alphaSum = 0L
                var redSum = 0L
                var greenSum = 0L
                var blueSum = 0L
                var weightIndex = 0

                for (pixelOffsetY in -radius..radius) {
                    val sampleY = (y + pixelOffsetY).coerceIn(0, height - 1)
                    val color = tempPixels[sampleY * width + x]
                    val weight = weightValues[weightIndex++]

                    alphaSum += ((color ushr 24) and 0xFF) * weight
                    redSum += ((color ushr 16) and 0xFF) * weight
                    greenSum += ((color ushr 8) and 0xFF) * weight
                    blueSum += (color and 0xFF) * weight
                }

                val newAlpha = (alphaSum / weightSum).toInt().coerceIn(0, 255)
                val newRed = (redSum / weightSum).toInt().coerceIn(0, 255)
                val newGreen = (greenSum / weightSum).toInt().coerceIn(0, 255)
                val newBlue = (blueSum / weightSum).toInt().coerceIn(0, 255)

                outputPixels[y * width + x] = (newAlpha shl 24) or (newRed shl 16) or (newGreen shl 8) or newBlue
            }
        }

        return Bitmap.createBitmap(outputPixels, width, height, Bitmap.Config.ARGB_8888)
    }

    private fun calculateRadiusWeight(radius: Int): IntArray {
        val weightSize = 2 * radius + 1
        val array = IntArray(weightSize)
        for (i in -radius..radius) {
            val sign = if (i <= 0) 1 else -1
            array[i + radius] = abs(i + sign * radius + sign)
        }
        return array
    }
}