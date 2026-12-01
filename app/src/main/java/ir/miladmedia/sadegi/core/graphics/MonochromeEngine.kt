package ir.miladmedia.sadegi.core.graphics

import android.Manifest
import android.app.WallpaperManager
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.os.Build
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.content.ContextCompat
import androidx.core.graphics.createBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object MonochromeEngine {

    suspend fun loadHighContrastWallpaper(
        context: Context,
        contrast: Float = 2.1f,
        brightnessOffset: Float = -65f
    ): ImageBitmap? = withContext(Dispatchers.IO) {
        if (!hasWallpaperReadPermission(context)) return@withContext null

        val wallpaperManager = WallpaperManager.getInstance(context)
        val drawable = try {
            wallpaperManager.drawable
        } catch (_: SecurityException) {
            null
        } ?: return@withContext null

        val rawBitmap = drawableToBitmap(drawable, maxDimension = 1440)
        val processed = applyAmoledHighContrast(
            source = rawBitmap,
            contrast = contrast,
            brightnessOffset = brightnessOffset
        )
        if (rawBitmap != processed && !rawBitmap.isRecycled) {
            rawBitmap.recycle()
        }
        processed.asImageBitmap()
    }

    fun applyAmoledHighContrast(
        source: Bitmap,
        contrast: Float = 2.1f,
        brightnessOffset: Float = -65f
    ): Bitmap {
        val width = source.width.coerceAtLeast(1)
        val height = source.height.coerceAtLeast(1)
        val output = createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(output)

        val grayscaleMatrix = ColorMatrix().apply { setSaturation(0f) }
        val translate = ((-0.5f * contrast + 0.5f) * 255f) + brightnessOffset
        val contrastMatrix = ColorMatrix(
            floatArrayOf(
                contrast, 0f, 0f, 0f, translate,
                0f, contrast, 0f, 0f, translate,
                0f, 0f, contrast, 0f, translate,
                0f, 0f, 0f, 1f, 0f
            )
        )
        grayscaleMatrix.postConcat(contrastMatrix)

        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
            colorFilter = ColorMatrixColorFilter(grayscaleMatrix)
        }
        canvas.drawBitmap(source, 0f, 0f, paint)
        return output
    }

    fun toMonochromeIcon(drawable: Drawable, targetSizePx: Int = 144): ImageBitmap {
        val sourceBitmap = drawableToBitmap(drawable, maxDimension = targetSizePx)
        val output = createBitmap(targetSizePx, targetSizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(output)

        val grayMatrix = ColorMatrix().apply { setSaturation(0f) }
        val boostContrast = 1.25f
        val shift = (-0.5f * boostContrast + 0.5f) * 255f + 12f
        val contrastMatrix = ColorMatrix(
            floatArrayOf(
                boostContrast, 0f, 0f, 0f, shift,
                0f, boostContrast, 0f, 0f, shift,
                0f, 0f, boostContrast, 0f, shift,
                0f, 0f, 0f, 1f, 0f
            )
        )
        grayMatrix.postConcat(contrastMatrix)

        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
            colorFilter = ColorMatrixColorFilter(grayMatrix)
        }
        val scaled = Bitmap.createScaledBitmap(sourceBitmap, targetSizePx, targetSizePx, true)
        canvas.drawBitmap(scaled, 0f, 0f, paint)
        if (scaled != sourceBitmap) scaled.recycle()
        return output.asImageBitmap()
    }

    private fun drawableToBitmap(drawable: Drawable, maxDimension: Int): Bitmap {
        if (drawable is BitmapDrawable && drawable.bitmap != null) {
            val bmp = drawable.bitmap
            val ratio = minOf(
                maxDimension.toFloat() / bmp.width.coerceAtLeast(1),
                maxDimension.toFloat() / bmp.height.coerceAtLeast(1),
                1f
            )
            return if (ratio < 1f) {
                Bitmap.createScaledBitmap(
                    bmp,
                    (bmp.width * ratio).toInt().coerceAtLeast(1),
                    (bmp.height * ratio).toInt().coerceAtLeast(1),
                    true
                )
            } else {
                bmp
            }
        }

        val width = drawable.intrinsicWidth.takeIf { it > 0 } ?: maxDimension
        val height = drawable.intrinsicHeight.takeIf { it > 0 } ?: maxDimension
        val scale = minOf(maxDimension.toFloat() / width, maxDimension.toFloat() / height, 1f)
        val targetW = (width * scale).toInt().coerceAtLeast(1)
        val targetH = (height * scale).toInt().coerceAtLeast(1)

        val bitmap = createBitmap(targetW, targetH, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, targetW, targetH)
        drawable.draw(canvas)
        return bitmap
    }

    private fun hasWallpaperReadPermission(context: Context): Boolean {
        val permission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_IMAGES
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }
        return ContextCompat.checkSelfPermission(context, permission) ==
            PackageManager.PERMISSION_GRANTED
    }
}
