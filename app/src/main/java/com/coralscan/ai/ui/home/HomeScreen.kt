package com.coralscan.ai.ui.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.ui.res.painterResource
import com.coralscan.ai.data.model.CoralClass
import com.coralscan.ai.data.model.HistoryEntry
import com.coralscan.ai.ui.history.formatDate
import com.coralscan.ai.ui.result.formatPercent
import com.coralscan.ai.ui.result.rowLabel
import com.coralscan.ai.ui.theme.ErrorRed
import com.coralscan.ai.ui.theme.TextSecondary
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.coralscan.ai.R
import com.coralscan.ai.ui.components.BottomNavBar
import com.coralscan.ai.ui.scan.ScanSourceSheet
import com.coralscan.ai.ui.theme.BleachedBackground
import com.coralscan.ai.ui.theme.BleachedOrange
import com.coralscan.ai.ui.theme.CoralScanAITheme
import com.coralscan.ai.ui.theme.DeepOcean
import com.coralscan.ai.ui.theme.HealthyBackground
import com.coralscan.ai.ui.theme.HealthyGreen
import com.coralscan.ai.ui.theme.OceanTeal
import com.coralscan.ai.ui.theme.Seafoam
import com.coralscan.ai.ui.theme.TextPrimary

private val HomeBackground = Color(0xFFEAF5F2)

@Composable
fun HomeScreen(
    onStartScan: () -> Unit = {},
    onTakePhoto: () -> Unit = {},
    onPickGallery: () -> Unit = {},
    onSeeAllHistory: () -> Unit = {},
    onNavClick: (Int) -> Unit = {},
    history: List<HistoryEntry> = emptyList(),
    onHistoryClick: (HistoryEntry) -> Unit = {}
) {
    var showScanSheet by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HomeBackground)
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(id = R.drawable.ic_app_logo),
                    contentDescription = "Logo CoralScan AI",
                    modifier = Modifier.size(40.dp)
                )

                Spacer(modifier = Modifier.width(12.dp))

                Text(
                    text = "CoralScan AI",
                    color = TextPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Selamat Datang!",
                color = DeepOcean,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(16.dp))

            HeroBanner(
                onStartScan = {
                    showScanSheet = true
                    onStartScan()
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ActionCard(
                    modifier = Modifier.weight(1f),
                    title = "Ambil Foto",
                    subtitle = "Gunakan kamera",
                    iconRes = R.drawable.ic_kamera,
                    iconTint = Seafoam,
                    containerColor = DeepOcean,
                    contentColor = Color.White,
                    onClick = onTakePhoto
                )
                ActionCard(
                    modifier = Modifier.weight(1f),
                    title = "Pilih dari Galeri",
                    subtitle = "Foto tersimpan",
                    iconRes = R.drawable.ic_gallery,
                    iconTint = DeepOcean,
                    containerColor = SandButton,
                    contentColor = DeepOcean,
                    onClick = onPickGallery
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Kenali Kondisi Karang",
                color = DeepOcean,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                CategoryCard(
                    modifier = Modifier.weight(1f),
                    title = "Sehat",
                    subtitle = "Healthy",
                    photoRes = R.drawable.img_sehat,
                    iconRes = R.drawable.ic_sehat,
                    backgroundColor = HealthyBackground
                )
                CategoryCard(
                    modifier = Modifier.weight(1f),
                    title = "Memutih",
                    subtitle = "Bleached",
                    photoRes = R.drawable.img_memutih,
                    iconRes = R.drawable.ic_memutih,
                    backgroundColor = BleachedBackground
                )
                CategoryCard(
                    modifier = Modifier.weight(1f),
                    title = "Mati",
                    subtitle = "Dead",
                    photoRes = R.drawable.img_mati,
                    iconRes = R.drawable.ic_mati,
                    backgroundColor = DeadBackground
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Riwayat Terbaru",
                    color = DeepOcean,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Lihat semua",
                    color = OceanTeal,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clickable(onClick = onSeeAllHistory)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (history.isEmpty()) {
                Text(
                    text = "Belum ada riwayat. Hasil analisis yang Anda simpan akan muncul di sini.",
                    color = TextSecondary,
                    fontSize = 12.sp,
                    lineHeight = 18.sp
                )
            } else {
                history.take(2).forEachIndexed { index, entry ->
                    if (index > 0) Spacer(modifier = Modifier.height(10.dp))
                    HistoryItem(
                        fileName = entry.fileName,
                        label = entry.result.label.rowLabel(),
                        confidence = formatPercent(entry.result.confidence),
                        dotColor = when (entry.result.label) {
                            CoralClass.SEHAT -> HealthyGreen
                            CoralClass.MEMUTIH -> BleachedOrange
                            else -> ErrorRed
                        },
                        date = formatDate(entry.timestamp),
                        thumbPath = entry.photoPath,
                        onClick = { onHistoryClick(entry) }
                    )
                }
            }
        }

        BottomNavBar(
            selectedIndex = 0,
            onItemClick = { index ->
                // Index 1 = menu "Pindai"
                if (index == 1) showScanSheet = true
                onNavClick(index)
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

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
fun HomeScreenPreview() {
    CoralScanAITheme {
        HomeScreen()
    }
}