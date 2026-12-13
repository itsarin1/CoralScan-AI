package com.coralscan.ai.ui.about

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.coralscan.ai.R
import com.coralscan.ai.data.model.CoralClass
import com.coralscan.ai.ui.components.BottomNavBar
import com.coralscan.ai.ui.result.resultTheme
import com.coralscan.ai.ui.scan.ScanSourceSheet
import com.coralscan.ai.ui.theme.DeepOcean
import com.coralscan.ai.ui.theme.TextPrimary
import com.coralscan.ai.ui.theme.TextSecondary

private val AboutBackground = Color(0xFFF1F7F6)
private val WorkCardColor = Color(0xFF0A3D4A)
private val LineColor = Color(0xFF2FA9A0)
private val DeveloperCard = Color(0xFFFAE8C8)

private data class WorkStep(
    val title: String,
    val subtitle: String,
    val iconRes: Int,
    val boxColor: Color
)

private val Steps = listOf(
    WorkStep("Input Foto", "Kamera atau galeri", R.drawable.ic_kamera, Color(0xFF3FC1B5)),
    WorkStep("Preprocessing", "Foto disiapkan untuk model", R.drawable.ic_nav_pindai, Color(0xFFF6B26B)),
    WorkStep("EfficientNetV2B0 V4", "CNN mengenali pola visual", R.drawable.ic_nav_pindai, Color(0xFFC9B3E6)),
    WorkStep("Hasil Klasifikasi", "Skor prediksi empat kelas", R.drawable.ic_simpan, Color(0xFFF28B7B))
)

@Composable
fun AboutScreen(
    onNavClick: (Int) -> Unit,
    onTakePhoto: () -> Unit,
    onPickGallery: () -> Unit
) {
    var showScanSheet by rememberSaveable { mutableStateOf(false) }

    BackHandler { onNavClick(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AboutBackground)
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // ---------- LOGO + JUDUL ----------
            Image(
                painter = painterResource(R.drawable.ic_app_logo),
                contentDescription = "Logo CoralScan AI",
                modifier = Modifier.size(104.dp)
            )

            Spacer(Modifier.height(14.dp))

            Text(
                text = "CoralScan AI",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = DeepOcean
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "Aplikasi berbasis AI untuk membantu mengenali kondisi terumbu karang melalui analisis citra.",
                fontSize = 12.sp,
                lineHeight = 18.sp,
                color = TextSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 8.dp)
            )

            Spacer(Modifier.height(20.dp))

            // ---------- CARA KERJA ----------
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(WorkCardColor, RoundedCornerShape(24.dp))
                    .padding(20.dp)
            ) {
                Text(
                    text = "Cara Kerja",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Spacer(Modifier.height(16.dp))

                Steps.forEachIndexed { index, step ->
                    StepRow(step = step, isLast = index == Steps.lastIndex)
                }
            }

            Spacer(Modifier.height(24.dp))

            // ---------- EMPAT KATEGORI ----------
            Text(
                text = "Empat Kategori",
                modifier = Modifier.fillMaxWidth(),
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = DeepOcean
            )

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CategoryBox(
                    label = "Sehat (Healthy)",
                    iconRes = R.drawable.ic_sehat,
                    background = resultTheme(CoralClass.SEHAT).background,
                    modifier = Modifier.weight(1f)
                )
                CategoryBox(
                    label = "Memutih (Bleached)",
                    iconRes = R.drawable.ic_memutih,
                    background = resultTheme(CoralClass.MEMUTIH).background,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CategoryBox(
                    label = "Mati (Dead)",
                    iconRes = R.drawable.ic_mati,
                    background = resultTheme(CoralClass.MATI).background,
                    modifier = Modifier.weight(1f)
                )
                CategoryBox(
                    label = "Bukan Karang (Non-Coral)",
                    iconRes = null,
                    background = resultTheme(CoralClass.BUKAN_KARANG).background,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(24.dp))

            // ---------- TEKNOLOGI ----------
            Text(
                text = "Teknologi",
                modifier = Modifier.fillMaxWidth(),
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = DeepOcean
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "EfficientNetV2B0 V4 · Convolutional Neural Network (CNN) · 4 kelas",
                modifier = Modifier.fillMaxWidth(),
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary
            )

            Spacer(Modifier.height(16.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White, RoundedCornerShape(16.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ModelDetail("Format model", "TFLite FP16")
                ModelDetail("Input", "224 × 224 RGB")
                ModelDetail("Ukuran model", "11,63 MiB")
                ModelDetail("Inferensi", "Offline / on-device")
                Spacer(Modifier.height(4.dp))
                Text("Evaluasi Model", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = DeepOcean)
                ModelDetail("Internal reference test accuracy", "87,34%")
                ModelDetail("Macro F1", "84,65%")
                ModelDetail("External diagnostic accuracy", "76,06%")
                ModelDetail("Keras–TFLite prediction agreement (140 gambar)", "100%")
                Text(
                    text = "Metrik evaluasi bukan jaminan ketepatan setiap prediksi. Jika hasil tidak pasti, gunakan foto lain yang lebih jelas.",
                    fontSize = 11.sp,
                    lineHeight = 16.sp,
                    color = TextSecondary
                )
            }

            Spacer(Modifier.height(16.dp))

            // ---------- PENGEMBANG ----------
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DeveloperCard, RoundedCornerShape(16.dp))
                    .padding(16.dp)
            ) {
                Text(
                    text = "Pengembang",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = DeepOcean
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Kelompok 4",
                    fontSize = 11.sp,
                    color = TextPrimary
                )
                Text(
                    text = "Sistem dan Teknologi Informasi · Universitas Negeri Jakarta",
                    fontSize = 11.sp,
                    lineHeight = 16.sp,
                    color = TextPrimary
                )
            }

            Spacer(Modifier.height(16.dp))

            // ---------- DISCLAIMER ----------
            Text(
                text = "Hasil klasifikasi merupakan prediksi model dan tidak menggantikan penilaian ahli kelautan.",
                modifier = Modifier.fillMaxWidth(),
                fontSize = 10.sp,
                lineHeight = 15.sp,
                color = TextSecondary
            )
        }

        BottomNavBar(
            selectedIndex = 3,
            onItemClick = { index ->
                if (index == 1) showScanSheet = true else onNavClick(index)
            }
        )
    }

    if (showScanSheet) {
        ScanSourceSheet(
            onDismiss = { showScanSheet = false },
            onCameraClick = {
                showScanSheet = false
                onTakePhoto()
            },
            onGalleryClick = {
                showScanSheet = false
                onPickGallery()
            }
        )
    }
}

@Composable
private fun StepRow(step: WorkStep, isLast: Boolean) {
    Row(verticalAlignment = Alignment.Top) {
        // Kolom kiri: kotak ikon + garis penghubung ke langkah berikutnya
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(step.boxColor, RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(step.iconRes),
                    contentDescription = null,
                    tint = WorkCardColor,
                    modifier = Modifier.size(20.dp)
                )
            }
            if (!isLast) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(22.dp)
                        .background(LineColor)
                )
            }
        }

        Spacer(Modifier.width(12.dp))

        Column(modifier = Modifier.padding(top = 2.dp)) {
            Text(
                text = step.title,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                text = step.subtitle,
                fontSize = 11.sp,
                color = Color.White.copy(alpha = 0.75f)
            )
        }
    }
}

@Composable
private fun CategoryBox(
    label: String,
    iconRes: Int?,
    background: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(background)
            .padding(vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (iconRes != null) {
            Image(
                painter = painterResource(iconRes),
                contentDescription = null,
                modifier = Modifier.size(36.dp)
            )
        } else {
            Box(Modifier.size(36.dp), contentAlignment = Alignment.Center) {
                Text("?", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = DeepOcean)
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 6.dp),
            textAlign = TextAlign.Center,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = DeepOcean
        )
    }
}

@Composable
private fun ModelDetail(label: String, value: String) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(label, fontSize = 11.sp, color = TextSecondary)
        Text(value, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
    }
}
