package com.coralscan.ai.ui.history

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.coralscan.ai.R
import com.coralscan.ai.data.model.CoralClass
import com.coralscan.ai.data.model.HistoryEntry
import com.coralscan.ai.ui.components.BottomNavBar
import com.coralscan.ai.ui.result.ButtonTeal
import com.coralscan.ai.ui.result.formatPercent
import com.coralscan.ai.ui.result.resultTheme
import com.coralscan.ai.ui.result.rowLabel
import com.coralscan.ai.ui.scan.ScanSourceSheet
import com.coralscan.ai.ui.theme.DeepOcean
import com.coralscan.ai.ui.theme.OceanTeal
import com.coralscan.ai.ui.theme.TextMuted
import com.coralscan.ai.ui.theme.TextPrimary
import com.coralscan.ai.ui.theme.TextSecondary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Calendar

private val HistoryBackground = Color(0xFFF1F7F6)

private data class FilterChipData(
    val label: String,
    val coralClass: CoralClass?,   // null = Semua
    val color: Color
)

private val Filters = listOf(
    FilterChipData("Semua", null, ButtonTeal),
    FilterChipData("Sehat", CoralClass.SEHAT, Color(0xFF27A06B)),
    FilterChipData("Memutih", CoralClass.MEMUTIH, Color(0xFFE8913A)),
    FilterChipData("Mati", CoralClass.MATI, Color(0xFFD94F4F))
)

@Composable
fun HistoryScreen(
    entries: List<HistoryEntry>,
    onNavClick: (Int) -> Unit,
    onEntryClick: (HistoryEntry) -> Unit,
    onTakePhoto: () -> Unit,
    onPickGallery: () -> Unit
) {
    var query by rememberSaveable { mutableStateOf("") }
    var selectedFilter by rememberSaveable { mutableStateOf<CoralClass?>(null) }
    var showScanSheet by rememberSaveable { mutableStateOf(false) }

    BackHandler { onNavClick(0) }

    val filtered = entries.filter { e ->
        (selectedFilter == null || e.result.label == selectedFilter) &&
                e.fileName.contains(query.trim(), ignoreCase = true)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HistoryBackground)
    ) {
        // ---------- HEADER ----------
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    DeepOcean,
                    RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp)
                )
                .statusBarsPadding()
                .padding(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 20.dp)
        ) {
            Text(
                text = "Riwayat Pemindaian",
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(16.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .background(Color.White, RoundedCornerShape(14.dp))
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_search),
                    contentDescription = null,
                    tint = OceanTeal,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(10.dp))
                BasicTextField(
                    value = query,
                    onValueChange = { query = it },
                    singleLine = true,
                    textStyle = TextStyle(fontSize = 13.sp, color = TextPrimary),
                    cursorBrush = SolidColor(OceanTeal),
                    modifier = Modifier.weight(1f),
                    decorationBox = { inner ->
                        Box(contentAlignment = Alignment.CenterStart) {
                            if (query.isEmpty()) {
                                Text("Cari nama file", fontSize = 13.sp, color = TextMuted)
                            }
                            inner()
                        }
                    }
                )
            }
        }

        // ---------- CHIP FILTER ----------
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Filters.forEach { f ->
                val selected = selectedFilter == f.coralClass
                Box(
                    modifier = Modifier
                        .height(34.dp)
                        .clip(RoundedCornerShape(50))
                        .background(if (selected) f.color else Color.White)
                        .border(BorderStroke(1.dp, f.color), RoundedCornerShape(50))
                        .clickable { selectedFilter = f.coralClass }
                        .padding(horizontal = 18.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = f.label,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (selected) Color.White else TextPrimary
                    )
                }
            }
        }

        // ---------- ISI ----------
        Box(Modifier.weight(1f)) {
            if (filtered.isEmpty()) {
                EmptyHistory(onStart = { showScanSheet = true })
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 20.dp, end = 20.dp, bottom = 16.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filtered, key = { it.id }) { entry ->
                        HistoryCard(entry = entry, onClick = { onEntryClick(entry) })
                    }
                }
            }
        }

        BottomNavBar(
            selectedIndex = 2,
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
private fun HistoryCard(entry: HistoryEntry, onClick: () -> Unit) {
    val theme = resultTheme(entry.result.label)
    val shape = RoundedCornerShape(20.dp)

    val thumb by produceState<Bitmap?>(null, entry.photoPath) {
        value = withContext(Dispatchers.IO) { decodeThumbnail(entry.photoPath, 240) }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(theme.background)
            .clickable(onClick = onClick)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Color.White.copy(alpha = 0.5f))
        ) {
            thumb?.let {
                Image(
                    bitmap = it.asImageBitmap(),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
        }

        Spacer(Modifier.width(12.dp))

        Column {
            Text(
                text = entry.fileName,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = DeepOcean
            )
            Text(
                text = "${entry.result.label.rowLabel()} · ${formatPercent(entry.result.confidence)}",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary
            )
            Text(
                text = formatDate(entry.timestamp),
                fontSize = 11.sp,
                color = TextSecondary
            )
            Text(
                text = "Lihat detail",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = ButtonTeal
            )
        }
    }
}

@Composable
private fun EmptyHistory(onStart: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(R.drawable.ic_app_logo),
            contentDescription = null,
            modifier = Modifier.size(112.dp)
        )

        Spacer(Modifier.height(28.dp))

        Text(
            text = "Belum ada riwayat",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = DeepOcean
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "Hasil analisis yang Anda simpan akan\nmuncul di sini.",
            fontSize = 12.sp,
            lineHeight = 18.sp,
            color = TextSecondary,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(24.dp))

        Button(
            onClick = onStart,
            modifier = Modifier
                .width(190.dp)
                .height(46.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = ButtonTeal,
                contentColor = Color.White
            )
        ) {
            Text("Mulai Pemindaian", fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }
    }
}

// ---------- util ----------

private val Bulan = listOf(
    "Jan", "Feb", "Mar", "Apr", "Mei", "Jun",
    "Jul", "Agu", "Sep", "Okt", "Nov", "Des"
)

internal fun formatDate(timestamp: Long): String {
    val c = Calendar.getInstance().apply { timeInMillis = timestamp }
    return "%d %s %d, %02d.%02d".format(
        c.get(Calendar.DAY_OF_MONTH),
        Bulan[c.get(Calendar.MONTH)],
        c.get(Calendar.YEAR),
        c.get(Calendar.HOUR_OF_DAY),
        c.get(Calendar.MINUTE)
    )
}

/** Decode foto kecil (hemat memori) dan putar sesuai EXIF. */
internal fun decodeThumbnail(path: String, targetPx: Int): Bitmap? {
    return try {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(path, bounds)
        var sample = 1
        while (bounds.outWidth / (sample * 2) >= targetPx &&
            bounds.outHeight / (sample * 2) >= targetPx
        ) sample *= 2

        val bmp = BitmapFactory.decodeFile(
            path,
            BitmapFactory.Options().apply { inSampleSize = sample }
        ) ?: return null

        val degrees = when (
            ExifInterface(path).getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL
            )
        ) {
            ExifInterface.ORIENTATION_ROTATE_90 -> 90f
            ExifInterface.ORIENTATION_ROTATE_180 -> 180f
            ExifInterface.ORIENTATION_ROTATE_270 -> 270f
            else -> 0f
        }
        if (degrees == 0f) bmp
        else Bitmap.createBitmap(
            bmp, 0, 0, bmp.width, bmp.height,
            Matrix().apply { postRotate(degrees) }, true
        )
    } catch (e: Exception) {
        null
    }
}