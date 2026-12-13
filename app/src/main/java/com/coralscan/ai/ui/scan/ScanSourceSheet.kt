package com.coralscan.ai.ui.scan

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.coralscan.ai.R
import kotlinx.coroutines.launch

private val SheetColor = Color(0xFFF4F8F6)
private val HandleColor = Color(0xFFA5BDBB)
private val TitleColor = Color(0xFF073B4C)
private val BodyColor = Color(0xFF3F5A63)
private val CloseColor = Color(0xFFE3F1ED)
private val TipAccent = Color(0xFF077A87)

private val CameraColors = listOf(
    Color(0xFF077A87),
    Color(0xFF073E4F)
)

private val GalleryColors = listOf(
    Color(0xFFEEB775),
    Color(0xFF13424E)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScanSourceSheet(
    onDismiss: () -> Unit,
    onCameraClick: () -> Unit,
    onGalleryClick: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true
    )
    val scope = rememberCoroutineScope()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(
            topStart = 28.dp,
            topEnd = 28.dp
        ),
        containerColor = SheetColor,
        scrimColor = Color.Black.copy(alpha = 0.4f),
        dragHandle = {
            Box(
                Modifier
                    .padding(top = 10.dp, bottom = 22.dp)
                    .size(width = 44.dp, height = 5.dp)
                    .clip(CircleShape)
                    .background(HandleColor)
            )
        }
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(
                    start = 22.dp,
                    end = 22.dp,
                    bottom = 32.dp
                )
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Mulai Pemindaian",
                    modifier = Modifier.weight(1f),
                    color = TitleColor,
                    fontSize = 22.sp,
                    lineHeight = 28.sp,
                    fontWeight = FontWeight.Bold
                )

                CloseButton {
                    scope.launch {
                        sheetState.hide()
                    }.invokeOnCompletion {
                        if (!sheetState.isVisible) onDismiss()
                    }
                }
            }

            Spacer(Modifier.height(4.dp))

            Text(
                text = "Pilih sumber foto terumbu karang yang ingin dianalisis.",
                color = BodyColor,
                fontSize = 12.sp,
                lineHeight = 17.sp
            )

            Spacer(Modifier.height(20.dp))

            ScanTipsCard()

            Spacer(Modifier.height(20.dp))

            SourceCard(
                icon = R.drawable.ic_kamera,
                title = "Ambil Foto dengan Kamera",
                subtitle = "Potret karang secara langsung",
                colors = CameraColors,
                onClick = onCameraClick
            )

            Spacer(Modifier.height(14.dp))

            SourceCard(
                icon = R.drawable.ic_gallery,
                title = "Pilih dari Galeri",
                subtitle = "Gunakan foto dari perangkat",
                colors = GalleryColors,
                onClick = onGalleryClick
            )
        }
    }
}

@Composable
private fun ScanTipsCard() {

    val tips = listOf(
        "Fokuskan foto pada satu koloni karang.",
        "Ambil gambar dari jarak yang cukup dekat tanpa menyentuh karang.",
        "Pastikan pencahayaan memadai dan gambar tidak buram.",
        "Hindari terlalu banyak objek lain dalam satu foto."
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                CloseColor,
                RoundedCornerShape(16.dp)
            )
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(
                    R.drawable.ic_nav_pindai
                ),
                contentDescription = null,
                modifier = Modifier.size(22.dp),
                colorFilter = ColorFilter.tint(TipAccent)
            )

            Spacer(Modifier.width(10.dp))

            Text(
                text = "Tips Pemindaian Karang",
                color = TitleColor,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                fontWeight = FontWeight.Bold
            )
        }

        tips.forEach { tip ->
            Row(
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .padding(top = 6.dp)
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(TipAccent)
                )

                Spacer(Modifier.width(10.dp))

                Text(
                    text = tip,
                    modifier = Modifier.weight(1f),
                    color = BodyColor,
                    fontSize = 12.sp,
                    lineHeight = 18.sp
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(
                    HandleColor.copy(alpha = 0.5f)
                )
        )

        Text(
            text = "Hasil klasifikasi merupakan prediksi AI dan bukan diagnosis biologis yang pasti.",
            color = BodyColor,
            fontSize = 11.sp,
            lineHeight = 17.sp
        )
    }
}

@Composable
private fun CloseButton(
    onClick: () -> Unit
) {
    Box(
        Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(CloseColor)
            .clickable(onClick = onClick)
            .semantics {
                contentDescription = "Tutup"
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.size(11.dp)) {
            val stroke = 1.8.dp.toPx()

            drawLine(
                TitleColor,
                Offset.Zero,
                Offset(size.width, size.height),
                stroke,
                StrokeCap.Round
            )

            drawLine(
                TitleColor,
                Offset(size.width, 0f),
                Offset(0f, size.height),
                stroke,
                StrokeCap.Round
            )
        }
    }
}

@Composable
private fun SourceCard(
    @DrawableRes icon: Int,
    title: String,
    subtitle: String,
    colors: List<Color>,
    onClick: () -> Unit,
    @DrawableRes decoration: Int? = null
) {
    Box(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 108.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.verticalGradient(colors)
            )
            .clickable(onClick = onClick)
    ) {
        if (decoration != null) {
            Image(
                painter = painterResource(decoration),
                contentDescription = null,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 8.dp)
                    .size(90.dp),
                alpha = 0.35f
            )
        }

        Column(
            Modifier
                .align(Alignment.BottomStart)
                .padding(18.dp)
        ) {
            Image(
                painter = painterResource(icon),
                contentDescription = null,
                modifier = Modifier.size(24.dp),
                colorFilter = ColorFilter.tint(Color.White)
            )

            Spacer(Modifier.height(10.dp))

            Text(
                text = title,
                color = Color.White,
                fontSize = 14.sp,
                lineHeight = 18.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = subtitle,
                color = Color.White.copy(alpha = 0.85f),
                fontSize = 11.sp,
                lineHeight = 15.sp
            )
        }
    }
}
