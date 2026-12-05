package com.igallery.m.editor

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Matrix
import android.net.Uri
import com.igallery.m.data.EditSettings
import com.igallery.m.data.PhotoItem
import java.io.InputStream

 data class DrawPoint(val x: Float, val y: Float)
 data class DrawStroke(val points: List<DrawPoint>, val color: Int = Color.RED, val width: Float = 10f)

object ImageEditor {
    fun render(
        context: Context,
        photo: PhotoItem,
        settings: EditSettings,
        strokes: List<DrawStroke> = emptyList(),
        maxDimension: Int = 2400
    ): Bitmap {
        val resolver = context.contentResolver
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(photo.uri).use { input -> BitmapFactory.decodeStream(input, null, bounds) }
        require(bounds.outWidth > 0 && bounds.outHeight > 0) { "Unsupported or corrupt image" }
        var sample = 1
        while (bounds.outWidth / sample > maxDimension || bounds.outHeight / sample > maxDimension) sample *= 2
        val options = BitmapFactory.Options().apply { inSampleSize = sample; inPreferredConfig = Bitmap.Config.ARGB_8888 }
        val source = resolver.openInputStream(photo.uri).use { input -> BitmapFactory.decodeStream(input, null, options) }
            ?: error("Unable to decode image")
        var current = source

        val saturation = ColorMatrix().apply { setSaturation(settings.saturation.coerceIn(0f, 3f)) }
        val contrast = settings.contrast.coerceIn(0.1f, 3f)
        val brightness = settings.brightness.coerceIn(-1f, 1f) * 255f
        val tone = ColorMatrix(floatArrayOf(
            contrast, 0f, 0f, 0f, brightness,
            0f, contrast, 0f, 0f, brightness,
            0f, 0f, contrast, 0f, brightness,
            0f, 0f, 0f, 1f, 0f
        ))
        saturation.postConcat(tone)
        val adjusted = Bitmap.createBitmap(current.width, current.height, Bitmap.Config.ARGB_8888)
        Canvas(adjusted).drawBitmap(current, 0f, 0f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            colorFilter = ColorMatrixColorFilter(saturation)
            isFilterBitmap = true
        })
        if (current !== source) current.recycle()
        if (source !== adjusted) source.recycle()
        current = adjusted

        if (settings.cropSquare) {
            val side = minOf(current.width, current.height)
            val left = (current.width - side) / 2
            val top = (current.height - side) / 2
            val cropped = Bitmap.createBitmap(current, left, top, side, side)
            if (cropped !== current) current.recycle()
            current = cropped
        }
        val rotation = ((settings.rotation % 360f) + 360f) % 360f
        if (rotation != 0f) {
            val matrix = Matrix().apply { postRotate(rotation) }
            val rotated = Bitmap.createBitmap(current, 0, 0, current.width, current.height, matrix, true)
            if (rotated !== current) current.recycle()
            current = rotated
        }
        if (settings.overlayText.isNotBlank() || strokes.isNotEmpty()) {
            val composed = current.copy(Bitmap.Config.ARGB_8888, true)
            val canvas = Canvas(composed)
            val text = settings.overlayText.trim()
            if (text.isNotEmpty()) {
                val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.WHITE
                    textSize = (composed.width * 0.055f).coerceIn(24f, 88f)
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                    setShadowLayer(5f, 2f, 2f, Color.BLACK)
                }
                canvas.drawText(text.take(100), composed.width * 0.06f, composed.height * 0.91f, paint)
            }
            strokes.forEach { stroke ->
                if (stroke.points.size < 2) return@forEach
                val path = Path().apply {
                    moveTo(stroke.points.first().x * composed.width, stroke.points.first().y * composed.height)
                    stroke.points.drop(1).forEach { lineTo(it.x * composed.width, it.y * composed.height) }
                }
                canvas.drawPath(path, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = stroke.color
                    style = Paint.Style.STROKE
                    strokeWidth = stroke.width.coerceIn(2f, 48f) * (composed.width / 1000f).coerceAtLeast(1f)
                    strokeCap = Paint.Cap.ROUND
                    strokeJoin = Paint.Join.ROUND
                })
            }
            current.recycle()
            current = composed
        }
        return current
    }
}
