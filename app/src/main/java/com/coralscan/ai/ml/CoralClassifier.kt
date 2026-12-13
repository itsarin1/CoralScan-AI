
package com.coralscan.ai.ml

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import com.coralscan.ai.data.model.ClassificationResult
import com.coralscan.ai.data.model.CoralClass
import com.coralscan.ai.ui.scan.loadBitmap
import org.json.JSONObject
import org.tensorflow.lite.Interpreter
import org.tensorflow.lite.DataType
import java.io.Closeable
import java.io.FileInputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.channels.FileChannel
import kotlin.math.exp
import kotlin.math.ln

class CoralClassifier(
    private val context: Context
) : Closeable {

    private val imageSize = 224

    private val config = JSONObject(
        context.assets.open("model_config.json")
            .bufferedReader()
            .use { it.readText() }
    )

    private val temperature =
        config.getDouble("temperature")

    private val threshold =
        config.getDouble("confidence_threshold")

    private val labels = context.assets
        .open("labels.txt")
        .bufferedReader()
        .use { it.readLines() }
        .map { it.trim() }
        .filter { it.isNotEmpty() }

    private val classMapping = listOf(
        CoralClass.MATI,
        CoralClass.MEMUTIH,
        CoralClass.SEHAT,
        CoralClass.BUKAN_KARANG
    )

    private val interpreter: Interpreter

    init {
        require(
            labels == listOf(
                "Dead",
                "Bleached",
                "Healthy",
                "Non-Coral"
            )
        ) {
            "Urutan label model tidak sesuai."
        }

        require(temperature > 0.0)
        require(threshold in 0.0..1.0)

        val modelBuffer = context.assets
            .openFd("coralscan_model.tflite")
            .use { descriptor ->

                FileInputStream(
                    descriptor.fileDescriptor
                ).channel.use { channel ->

                    channel.map(
                        FileChannel.MapMode.READ_ONLY,
                        descriptor.startOffset,
                        descriptor.declaredLength
                    )
                }
            }

        interpreter = Interpreter(
            modelBuffer,
            Interpreter.Options().apply {
                setNumThreads(2)
            }
        )

        try {
            interpreter.allocateTensors()

            require(
                interpreter.getInputTensor(0)
                    .shape()
                    .contentEquals(
                        intArrayOf(1, 224, 224, 3)
                    )
            )

            require(
                interpreter.getOutputTensor(0)
                    .shape()
                    .contentEquals(
                        intArrayOf(1, 4)
                    )
            )

            require(
                interpreter.getInputTensor(0)
                    .dataType() == DataType.FLOAT32
            )

            require(
                interpreter.getOutputTensor(0)
                    .dataType() == DataType.FLOAT32
            )
        } catch (e: Exception) {
            interpreter.close()
            throw e
        }
    }

    data class Prediction(
        val result: ClassificationResult,
        val isUncertain: Boolean,
        val confidence: Float,
        val inferenceMs: Long
    )

    fun classify(uri: Uri): Prediction {

        val bitmap = loadBitmap(context, uri)
            ?: error("Foto tidak dapat dibaca.")

        return try {
            classify(bitmap)
        } finally {
            bitmap.recycle()
        }
    }

    @Synchronized
    fun classify(bitmap: Bitmap): Prediction {

        val resized = Bitmap.createScaledBitmap(
            bitmap,
            imageSize,
            imageSize,
            true
        )

        val input = ByteBuffer.allocateDirect(
            4 * imageSize * imageSize * 3
        ).order(ByteOrder.nativeOrder())

        val pixels = IntArray(
            imageSize * imageSize
        )

        try {
            resized.getPixels(
                pixels,
                0,
                imageSize,
                0,
                0,
                imageSize,
                imageSize
            )
        } finally {
            if (resized !== bitmap) {
                resized.recycle()
            }
        }

        // RGB float32, pixel range 0..255.
        // Normalization is embedded in EfficientNet.

        for (pixel in pixels) {

            val red = (pixel shr 16) and 0xFF
            val green = (pixel shr 8) and 0xFF
            val blue = pixel and 0xFF

            input.putFloat(red.toFloat())
            input.putFloat(green.toFloat())
            input.putFloat(blue.toFloat())
        }

        input.rewind()

        val output = Array(1) {
            FloatArray(4)
        }

        val start = System.nanoTime()

        interpreter.run(input, output)

        val inferenceMs =
            (System.nanoTime() - start) / 1_000_000

        val raw = output[0]

        require(
            raw.all {
                it.isFinite() &&
                        it >= 0f &&
                        it <= 1.001f
            }
        ) {
            "Model menghasilkan probabilitas tidak valid."
        }

        require(
            kotlin.math.abs(raw.sum() - 1f) < 0.01f
        ) {
            "Total probabilitas model tidak valid."
        }

        val calibrated = calibrate(raw)

        val bestIndex = calibrated.indices
            .maxByOrNull { calibrated[it] }
            ?: error("Prediksi kosong.")

        val confidence = calibrated[bestIndex]

        val scores = classMapping.indices.associate {
            classMapping[it] to
                    (calibrated[it] * 100f)
        }

        val result = ClassificationResult(
            label = classMapping[bestIndex],
            scores = scores
        )

        return Prediction(
            result = result,
            isUncertain = confidence < threshold,
            confidence = confidence * 100f,
            inferenceMs = inferenceMs
        )
    }

    private fun calibrate(
        probabilities: FloatArray
    ): FloatArray {

        val logits = DoubleArray(
            probabilities.size
        ) { index ->

            ln(
                probabilities[index]
                    .toDouble()
                    .coerceIn(1e-12, 1.0)
            ) / temperature
        }

        val maxLogit = logits.maxOrNull()!!

        val exponents = DoubleArray(
            logits.size
        ) { index ->
            exp(logits[index] - maxLogit)
        }

        val total = exponents.sum()

        return FloatArray(
            exponents.size
        ) { index ->
            (exponents[index] / total).toFloat()
        }
    }

    @Synchronized
    override fun close() {
        interpreter.close()
    }
}
