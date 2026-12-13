package com.coralscan.ai.data.model

data class HistoryEntry(
    val id: String,
    val fileName: String,      // contoh: karang_001.jpg
    val photoPath: String,     // path foto salinan di penyimpanan internal app
    val result: ClassificationResult,
    val timestamp: Long        // milidetik, System.currentTimeMillis()
)