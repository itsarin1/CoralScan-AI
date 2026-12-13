package com.coralscan.ai

import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue

import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.coralscan.ai.data.model.ClassificationResult
import com.coralscan.ai.data.model.CoralClass
import com.coralscan.ai.data.model.HistoryEntry
import com.coralscan.ai.data.repository.HistoryRepository
import com.coralscan.ai.ui.about.AboutScreen
import com.coralscan.ai.ui.history.HistoryDetailScreen
import com.coralscan.ai.ui.history.HistoryScreen
import com.coralscan.ai.ui.home.HomeScreen
import com.coralscan.ai.ui.preview.AnalyzingScreen
import com.coralscan.ai.ui.preview.PreviewScreen
import com.coralscan.ai.ui.result.ResultScreen
import com.coralscan.ai.ui.scan.CameraScreen
import com.coralscan.ai.ui.splash.SplashScreen
import com.coralscan.ai.ui.theme.CoralScanAITheme
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.CancellationException
import android.util.Log
import com.coralscan.ai.ml.CoralClassifier

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CoralScanAITheme {
                val repository = remember { HistoryRepository(applicationContext) }
                val scope = rememberCoroutineScope()

                var showSplash by remember { mutableStateOf(true) }
                var showCamera by rememberSaveable { mutableStateOf(false) }
                var showHistory by rememberSaveable { mutableStateOf(false) }
                var showAbout by rememberSaveable { mutableStateOf(false) }
                var detailId by rememberSaveable { mutableStateOf<String?>(null) }
                var photo by rememberSaveable { mutableStateOf<Uri?>(null) }
                var analyzing by rememberSaveable { mutableStateOf(false) }

                // Hasil inferensi CNN EfficientNetV2B0.
                var realResult by remember { mutableStateOf<ClassificationResult?>(null) }

                // True bila hasil yang sedang tampil sudah disimpan ke riwayat.
                var resultSaved by rememberSaveable { mutableStateOf(false) }

                // Daftar riwayat, dimuat ulang saat berpindah layar atau setelah menyimpan.
                var history by remember { mutableStateOf<List<HistoryEntry>>(emptyList()) }
                LaunchedEffect(showHistory, showAbout, resultSaved) {
                    history = repository.getAll()
                }
                val detailEntry = history.firstOrNull { it.id == detailId }

                val galleryLauncher = rememberLauncherForActivityResult(
                    ActivityResultContracts.PickVisualMedia()
                ) { uri ->
                    if (uri != null) {
                        photo = uri
                        showHistory = false
                        showAbout = false
                        detailId = null
                    }
                }
                val openGallery = {
                    galleryLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                }
                LaunchedEffect(photo, analyzing, showSplash) {

                    val uri = photo

                    if (uri != null && analyzing && !showSplash) {

                        try {

                            val prediction = withContext(
                                Dispatchers.Default
                            ) {
                                CoralClassifier(
                                    applicationContext
                                ).use {
                                    it.classify(uri)
                                }
                            }

                            Log.d(
                                "CoralScanML",
                                "Label=${prediction.result.label}; " +
                                    "confidence=${prediction.confidence}; " +
                                    "latency=${prediction.inferenceMs}ms; " +
                                    "uncertain=${prediction.isUncertain}"
                            )

                            analyzing = false
                            resultSaved = false

                            if (prediction.isUncertain) {

                                realResult = null

                                Toast.makeText(
                                    this@MainActivity,
                                    "Prediksi belum meyakinkan. Coba foto lain.",
                                    Toast.LENGTH_LONG
                                ).show()

                            } else {

                                realResult = prediction.result
                            }

                        } catch (e: CancellationException) {

                            throw e

                        } catch (e: Exception) {

                            Log.e(
                                "CoralScanML",
                                "Inference failed",
                                e
                            )

                            analyzing = false
                            realResult = null

                            Toast.makeText(
                                this@MainActivity,
                                "Analisis gagal. Silakan coba kembali.",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }
                }

                val currentPhoto = photo
                val currentResult = realResult

                if (showSplash) {
                    SplashScreen(onFinished = { showSplash = false })
                } else if (currentPhoto != null && currentResult != null) {
                    val result = currentResult
                    val isNonCoral = result.label == CoralClass.BUKAN_KARANG
                    ResultScreen(
                        photo = currentPhoto,
                        result = result,
                        onBack = {
                            realResult = null
                            photo = null
                        },
                        onPrimaryClick = {
                            if (isNonCoral) {
                                // Ambil Ulang Foto
                                realResult = null
                                photo = null
                                showCamera = true
                            } else if (resultSaved) {
                                Toast.makeText(
                                    this,
                                    "Hasil ini sudah tersimpan",
                                    Toast.LENGTH_SHORT
                                ).show()
                            } else {
                                // Simpan Hasil
                                scope.launch {
                                    try {
                                        repository.save(currentPhoto, result)
                                        resultSaved = true
                                        Toast.makeText(
                                            this@MainActivity,
                                            "Hasil disimpan ke riwayat",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    } catch (e: Exception) {
                                        Toast.makeText(
                                            this@MainActivity,
                                            "Gagal menyimpan hasil",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                }
                            }
                        },
                        onSecondaryClick = {
                            if (isNonCoral) {
                                // Pilih Foto Lain
                                realResult = null
                                openGallery()
                            } else {
                                // Pindai Kembali
                                realResult = null
                                photo = null
                                showCamera = true
                            }
                        }
                    )
                } else if (currentPhoto != null && analyzing) {
                    AnalyzingScreen(
                        photo = currentPhoto,
                        onCancel = { analyzing = false },
                        onFinished = {}
                    )
                } else if (currentPhoto != null) {
                    PreviewScreen(
                        photo = currentPhoto,
                        onBack = { photo = null },
                        // Dari kamera: foto ulang. Dari Beranda: pilih lagi dari galeri.
                        onChangePhoto = { if (showCamera) photo = null else openGallery() },
                        onAnalyze = { analyzing = true }
                    )
                } else if (showCamera) {
                    CameraScreen(
                        onBack = { showCamera = false },
                        onImageReady = { photo = it }
                    )
                } else if (showAbout) {
                    AboutScreen(
                        onNavClick = { index ->
                            when (index) {
                                0 -> showAbout = false
                                2 -> {
                                    showAbout = false
                                    showHistory = true
                                }
                            }
                        },
                        onTakePhoto = {
                            showAbout = false
                            showCamera = true
                        },
                        onPickGallery = { openGallery() }
                    )
                } else if (showHistory && detailEntry != null) {
                    HistoryDetailScreen(
                        entry = detailEntry,
                        onBack = { detailId = null },
                        onDelete = {
                            scope.launch {
                                try {
                                    repository.delete(detailEntry.id)
                                    history = repository.getAll()
                                    detailId = null
                                    Toast.makeText(
                                        this@MainActivity,
                                        "Riwayat dihapus",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                } catch (e: Exception) {
                                    Toast.makeText(
                                        this@MainActivity,
                                        "Gagal menghapus riwayat",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                        }
                    )
                } else if (showHistory) {
                    HistoryScreen(
                        entries = history,
                        onNavClick = { index ->
                            when (index) {
                                0 -> showHistory = false
                                3 -> {
                                    showHistory = false
                                    showAbout = true
                                }
                            }
                        },
                        onEntryClick = { detailId = it.id },
                        onTakePhoto = {
                            showHistory = false
                            showCamera = true
                        },
                        onPickGallery = { openGallery() }
                    )
                } else {
                    HomeScreen(
                        onTakePhoto = { showCamera = true },
                        onPickGallery = { openGallery() },
                        onSeeAllHistory = { showHistory = true },
                        onNavClick = { index ->
                            when (index) {
                                2 -> showHistory = true
                                3 -> showAbout = true
                            }
                        },
                        history = history,
                        onHistoryClick = {
                            detailId = it.id
                            showHistory = true
                        }
                    )
                }
            }
        }
    }
}