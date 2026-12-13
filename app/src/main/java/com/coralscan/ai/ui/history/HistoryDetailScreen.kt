package com.coralscan.ai.ui.history

import android.content.Intent
import android.graphics.Bitmap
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.coralscan.ai.R
import com.coralscan.ai.data.model.CoralClass
import com.coralscan.ai.data.model.HistoryEntry
import com.coralscan.ai.ui.result.ButtonTeal
import com.coralscan.ai.ui.result.ClassificationCard
import com.coralscan.ai.ui.result.InfoBarColors
import com.coralscan.ai.ui.result.InfoRow
import com.coralscan.ai.ui.result.formatPercent
import com.coralscan.ai.ui.result.resultTheme
import com.coralscan.ai.ui.theme.DeepOcean
import com.coralscan.ai.ui.theme.OceanTeal
import com.coralscan.ai.ui.theme.TextPrimary
import com.coralscan.ai.ui.theme.TextSecondary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun HistoryDetailScreen(
    entry: HistoryEntry,
    onBack: () -> Unit,
    onDelete: () -> Unit
) {
    val context = LocalContext.current
    val result = entry.result
    val t = resultTheme(result.label)
    var showConfirm by rememberSaveable { mutableStateOf(false) }

    BackHandler(onBack = onBack)

    val bitmap by produceState<Bitmap?>(null, entry.photoPath) {
        value = withContext(Dispatchers.IO) { decodeThumbnail(entry.photoPath, 1200) }
    }

    val share = {
        val text = "Hasil CoralScan AI untuk ${entry.fileName}: " +
                "${t.title} (${formatPercent(result.confidence)})"
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(intent, "Bagikan hasil"))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(t.background)
            .verticalScroll(rememberScrollState())
    ) {
        // ---------- APP BAR ----------
        Box(
            modifier = Modifier
                .statusBarsPadding()
                .fillMaxWidth()
                .height(52.dp)
                .padding(horizontal = 8.dp)
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.align(Alignment.CenterStart)
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_result_back),
                    contentDescription = "Kembali",
                    tint = TextPrimary
                )
            }
            Text(
                text = "Detail Riwayat",
                modifier = Modifier.align(Alignment.Center),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            IconButton(
                onClick = share,
                modifier = Modifier.align(Alignment.CenterEnd)
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_result_share),
                    contentDescription = "Bagikan",
                    tint = TextPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        // ---------- FOTO + KARTU KLASIFIKASI ----------
        Box(Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
                    .background(t.accent.copy(alpha = 0.25f))
            ) {
                bitmap?.let {
                    Image(
                        bitmap = it.asImageBitmap(),
                        contentDescription = "Foto riwayat",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
            }

            ClassificationCard(
                result = result,
                t = t,
                modifier = Modifier
                    .padding(top = 196.dp)
                    .padding(horizontal = 16.dp)
            )
        }

        // ---------- NAMA FILE + TANGGAL ----------
        Text(
            text = "${entry.fileName} · ${formatDate(entry.timestamp)}",
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 14.dp),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = DeepOcean
        )

        // ---------- DESKRIPSI ----------
        Text(
            text = detailDescription(result.label, t.description),
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp),
            fontSize = 12.sp,
            lineHeight = 18.sp,
            color = TextPrimary
        )

        // ---------- SECTION ----------
        Text(
            text = t.sectionTitle,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 18.dp),
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = DeepOcean
        )

        Image(
            painter = painterResource(R.drawable.backgroundsplash),
            contentDescription = null,
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .fillMaxWidth()
                .height(160.dp)
                .clip(RoundedCornerShape(16.dp)),
            contentScale = ContentScale.Crop,
            alignment = Alignment.BottomCenter
        )

        Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            t.infoItems.forEachIndexed { i, item ->
                InfoRow(item, InfoBarColors[i % InfoBarColors.size])
            }
        }

        // ---------- DISCLAIMER ----------
        Row(
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 16.dp)
                .fillMaxWidth()
                .background(Color.White, RoundedCornerShape(12.dp))
                .padding(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_result_info),
                contentDescription = null,
                tint = OceanTeal,
                modifier = Modifier
                    .padding(top = 1.dp)
                    .size(16.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = t.disclaimer,
                fontSize = 10.sp,
                lineHeight = 15.sp,
                color = TextSecondary
            )
        }

        // ---------- TOMBOL ----------
        Button(
            onClick = share,
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = ButtonTeal,
                contentColor = Color.White
            )
        ) {
            Text("Bagikan", fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(Modifier.height(10.dp))

        Button(
            onClick = { showConfirm = true },
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.White,
                contentColor = ButtonTeal
            )
        ) {
            Text("Hapus Riwayat", fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(
            Modifier
                .navigationBarsPadding()
                .height(24.dp)
        )
    }

    // ---------- KONFIRMASI HAPUS ----------
    if (showConfirm) {
        AlertDialog(
            onDismissRequest = { showConfirm = false },
            title = { Text("Hapus riwayat?") },
            text = {
                Text("${entry.fileName} akan dihapus dari riwayat dan tidak bisa dikembalikan.")
            },
            confirmButton = {
                TextButton(onClick = {
                    showConfirm = false
                    onDelete()
                }) { Text("Hapus") }
            },
            dismissButton = {
                TextButton(onClick = { showConfirm = false }) { Text("Batal") }
            }
        )
    }
}

/** Deskripsi panjang khusus layar detail (sesuai Figma untuk Memutih). */
private fun detailDescription(label: CoralClass, fallback: String): String = when (label) {
    CoralClass.SEHAT ->
        "Model AI mengklasifikasikan foto terumbu karang ke dalam kategori sehat. " +
                "Karang sehat hidup bersama alga simbiotik yang memberi warna dan energi, " +
                "sehingga koloninya tampak cerah dan polipnya aktif."

    CoralClass.MEMUTIH ->
        "Model AI mengklasifikasikan foto terumbu karang ke dalam kategori memutih. " +
                "Pemutihan karang terjadi ketika karang kehilangan alga simbiotik atau " +
                "pigmennya berkurang sehingga tampak lebih pucat."

    CoralClass.MATI ->
        "Model AI mengklasifikasikan foto terumbu karang ke dalam kategori mati. " +
                "Karang mati kehilangan jaringan hidupnya sehingga tersisa kerangka kapur " +
                "yang sering tertutup alga atau sedimen."

    else -> fallback
}