package com.coralscan.ai.ui.result

import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.coralscan.ai.R
import com.coralscan.ai.data.model.ClassificationResult
import com.coralscan.ai.data.model.CoralClass
import com.coralscan.ai.ui.scan.loadBitmap
import com.coralscan.ai.ui.theme.DeepOcean
import com.coralscan.ai.ui.theme.OceanTeal
import com.coralscan.ai.ui.theme.TextMuted
import com.coralscan.ai.ui.theme.TextPrimary
import com.coralscan.ai.ui.theme.TextSecondary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal val InfoBarColors = listOf(
    Color(0xFF1E9AA0),
    Color(0xFFF28B7B),
    Color(0xFFC9B3E6),
    Color(0xFFF4B26B)
)

@Composable
fun ResultScreen(
    photo: Uri,
    result: ClassificationResult,
    onBack: () -> Unit,
    onPrimaryClick: () -> Unit,
    onSecondaryClick: () -> Unit
) {
    val context = LocalContext.current
    val t = resultTheme(result.label)

    BackHandler(onBack = onBack)

    val bitmap by produceState<Bitmap?>(null, photo) {
        value = withContext(Dispatchers.IO) { loadBitmap(context, photo) }
    }

    val share = {
        val text = "Hasil CoralScan AI: ${t.title} (${formatPercent(result.confidence)})"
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
                text = "Hasil Analisis",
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

        // ---------- FOTO + KARTU KLASIFIKASI (kartu menimpa foto) ----------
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
                        contentDescription = "Foto yang dianalisis",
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

        // ---------- DESKRIPSI ----------
        Text(
            text = t.description,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 14.dp),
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
        // TODO: ganti dengan R.drawable.banner_ikan setelah di-export dari Figma.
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
            onClick = onPrimaryClick,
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
            Text(t.primaryButton, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(Modifier.height(10.dp))

        Button(
            onClick = onSecondaryClick,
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
            Text(t.secondaryButton, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(
            Modifier
                .navigationBarsPadding()
                .height(24.dp)
        )
    }
}

@Composable
internal fun ClassificationCard(
    result: ClassificationResult,
    t: ResultTheme,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(20.dp)
    val isNonCoral = result.label == CoralClass.BUKAN_KARANG

    Column(
        modifier = modifier
            .fillMaxWidth()
            .shadow(3.dp, shape)
            .background(Color.White, shape)
            .padding(16.dp)
    ) {
        Text(
            text = "HASIL KLASIFIKASI",
            fontSize = 10.sp,
            letterSpacing = 0.8.sp,
            fontWeight = FontWeight.Medium,
            color = TextSecondary
        )

        Spacer(Modifier.height(8.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            if (t.iconRes != null) {
                Image(
                    painter = painterResource(t.iconRes),
                    contentDescription = null,
                    modifier = Modifier.size(36.dp)
                )
            } else {
                NonCoralIcon()
            }

            Spacer(Modifier.width(10.dp))

            Column(Modifier.weight(1f)) {
                Text(
                    text = t.title,
                    fontSize = if (isNonCoral) 20.sp else 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = t.accent
                )
                Text(
                    text = t.subtitle,
                    fontSize = 11.sp,
                    color = TextSecondary
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = formatPercent(result.confidence),
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    textAlign = TextAlign.End
                )
                Text(
                    text = "Keyakinan model",
                    fontSize = 10.sp,
                    color = TextMuted
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        CoralClass.entries
            .filter { it in result.scores }
            .forEach { cls ->
                ScoreRow(
                    label = cls.rowLabel(),
                    value = result.scores.getValue(cls),
                    color = cls.barColor()
                )
            }
    }
}

@Composable
private fun ScoreRow(label: String, value: Float, color: Color) {
    Column(Modifier.padding(top = 8.dp)) {
        Row {
            Text(
                text = label,
                modifier = Modifier.weight(1f),
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = TextPrimary
            )
            Text(
                text = formatPercent(value),
                fontSize = 11.sp,
                color = TextPrimary
            )
        }
        Spacer(Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(50))
                .background(TrackColor)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth((value / 100f).coerceIn(0.02f, 1f))
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(50))
                    .background(color)
            )
        }
    }
}

@Composable
internal fun InfoRow(item: InfoItem, barColor: Color) {
    Row(Modifier.height(IntrinsicSize.Min)) {
        Box(
            modifier = Modifier
                .width(3.dp)
                .fillMaxHeight()
                .background(barColor, RoundedCornerShape(2.dp))
        )
        Spacer(Modifier.width(8.dp))
        Column {
            Text(
                text = item.title,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Text(
                text = item.body,
                fontSize = 11.sp,
                lineHeight = 15.sp,
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun NonCoralIcon() {
    Box(Modifier.size(36.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            drawRoundRect(
                color = Color(0xFF64748B),
                cornerRadius = CornerRadius(6.dp.toPx()),
                style = Stroke(
                    width = 1.5.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f))
                )
            )
        }
        Text(
            text = "?",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = TextSecondary
        )
    }
}