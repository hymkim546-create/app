package com.example.speedguard.camera

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Matrix
import android.os.SystemClock
import android.util.Log
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import org.tensorflow.lite.support.image.TensorImage
import org.tensorflow.lite.task.core.BaseOptions
import org.tensorflow.lite.task.vision.detector.ObjectDetector

/**
 * AI Camera ចាប់ស្លាកល្បឿន (Offline) — TensorFlow Lite ដំណើរការលើទូរស័ព្ទផ្ទាល់។
 *
 * Model ត្រូវដាក់នៅ app/src/main/assets/speed_sign.tflite ហើយមាន metadata
 * ដែល label ជាប្រភេទ "speed_limit_40", "speed_limit_60", ... (មើល README)។
 */
class SpeedSignAnalyzer(
    context: Context,
    private val onLimitDetected: (Int) -> Unit,
) : ImageAnalysis.Analyzer {

    private val detector: ObjectDetector? = try {
        ObjectDetector.createFromFileAndOptions(
            context, MODEL_FILE,
            ObjectDetector.ObjectDetectorOptions.builder()
                .setBaseOptions(BaseOptions.builder().setNumThreads(2).build())
                .setMaxResults(3)
                .setScoreThreshold(SCORE_THRESHOLD)
                .build()
        )
    } catch (e: Exception) {
        Log.w(TAG, "មិនអាចផ្ទុក model $MODEL_FILE បាន — AI camera ត្រូវបានបិទ", e)
        null
    }

    private var lastRunMs = 0L
    private var candidate: Int? = null
    private var hits = 0

    override fun analyze(image: ImageProxy) {
        val now = SystemClock.elapsedRealtime()
        if (detector == null || now - lastRunMs < INTERVAL_MS) {
            image.close(); return
        }
        lastRunMs = now

        val bitmap = image.toBitmap().rotate(image.imageInfo.rotationDegrees)
        image.close()

        val best = detector.detect(TensorImage.fromBitmap(bitmap))
            .flatMap { it.categories }
            .maxByOrNull { it.score } ?: return
        val limit = parseLimit(best.label) ?: return

        // ទាមទារឲ្យឃើញលេខដដែល CONFIRM_FRAMES ដង ដើម្បីកាត់បន្ថយការអានខុស
        if (limit == candidate) hits++ else { candidate = limit; hits = 1 }
        if (hits == CONFIRM_FRAMES) onLimitDetected(limit)
    }

    fun close() = detector?.close()

    private fun Bitmap.rotate(degrees: Int): Bitmap =
        if (degrees == 0) this
        else Bitmap.createBitmap(this, 0, 0, width, height, Matrix().apply { postRotate(degrees.toFloat()) }, true)

    companion object {
        private const val TAG = "SpeedSignAnalyzer"
        const val MODEL_FILE = "speed_sign.tflite"
        private const val SCORE_THRESHOLD = 0.6f
        private const val INTERVAL_MS = 300L
        private const val CONFIRM_FRAMES = 3

        /** "speed_limit_60" → 60 */
        fun parseLimit(label: String): Int? =
            Regex("\\d{2,3}").find(label)?.value?.toIntOrNull()?.takeIf { it in 5..150 }
    }
}
