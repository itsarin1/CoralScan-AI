package com.coralscan.ai.data.model

enum class CoralClass { SEHAT, MEMUTIH, MATI, BUKAN_KARANG }

/** scores dalam persen (0..100). */
data class ClassificationResult(
    val label: CoralClass,
    val scores: Map<CoralClass, Float>
) {
    val confidence: Float get() = scores[label] ?: 0f

    companion object {
        /** Data sementara sebelum model LiteRT tersambung. */
        fun dummy(index: Int): ClassificationResult = when (index % 4) {
            0 -> ClassificationResult(
                CoralClass.SEHAT,
                mapOf(
                    CoralClass.SEHAT to 94.2f,
                    CoralClass.MEMUTIH to 4.1f,
                    CoralClass.MATI to 1.7f
                )
            )
            1 -> ClassificationResult(
                CoralClass.MEMUTIH,
                mapOf(
                    CoralClass.SEHAT to 8.3f,
                    CoralClass.MEMUTIH to 87.5f,
                    CoralClass.MATI to 4.2f
                )
            )
            2 -> ClassificationResult(
                CoralClass.MATI,
                mapOf(
                    CoralClass.SEHAT to 2.6f,
                    CoralClass.MEMUTIH to 6.5f,
                    CoralClass.MATI to 90.9f
                )
            )
            else -> ClassificationResult(
                CoralClass.BUKAN_KARANG,
                mapOf(
                    CoralClass.SEHAT to 1.2f,
                    CoralClass.MEMUTIH to 1.5f,
                    CoralClass.MATI to 0.9f,
                    CoralClass.BUKAN_KARANG to 96.4f
                )
            )
        }
    }
}