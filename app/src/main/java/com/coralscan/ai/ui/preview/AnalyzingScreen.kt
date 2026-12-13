
package com.coralscan.ai.ui.preview

import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.coralscan.ai.ui.scan.loadBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

private val Mint = Color(0xFF7FE0D0)

@Composable
fun AnalyzingScreen(
    photo: Uri,
    onCancel: () -> Unit,
    onFinished: () -> Unit
) {
    val context = LocalContext.current

    val bitmap by produceState<Bitmap?>(null, photo) {
        value = withContext(Dispatchers.IO) {
            loadBitmap(context, photo)
        }
    }

    val finish by rememberUpdatedState(onFinished)

    BackHandler(onBack = onCancel)

    // Simulasi. Nanti diganti proses model LiteRT.
    LaunchedEffect(photo) {
        delay(3000)
        finish()
    }

    val transition = rememberInfiniteTransition(label = "analisis")

    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400),
            repeatMode = RepeatMode.Reverse
        ),
        label = "garis"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF083A4A),
                        Color(0xFF087F8C)
                    )
                )
            )
            .safeDrawingPadding()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Spacer(Modifier.weight(0.5f))

        // AREA PEMINDAIAN
        Box(
            Modifier.size(320.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(Modifier.fillMaxSize()) {
                drawCircle(Color.White.copy(alpha = .05f))

                drawCircle(
                    Color.White.copy(alpha = .06f),
                    radius = size.width * .42f
                )

                drawCircle(
                    Color(0xFFF2B36B),
                    5.dp.toPx(),
                    Offset(size.width * .98f, size.height * .36f)
                )

                drawCircle(
                    Color(0xFFE58B7B),
                    4.dp.toPx(),
                    Offset(size.width * .02f, size.height * .26f)
                )

                drawCircle(
                    Color.White,
                    3.dp.toPx(),
                    Offset(size.width * .52f, 4.dp.toPx())
                )
            }

            bitmap?.let {
                Image(
                    bitmap = it.asImageBitmap(),
                    contentDescription = "Foto yang dianalisis",
                    modifier = Modifier
                        .size(210.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
            }

            Canvas(
                Modifier
                    .fillMaxSize()
                    .padding(
                        horizontal = 4.dp,
                        vertical = 24.dp
                    )
            ) {
                val len = 28.dp.toPx()

                fun corner(
                    x: Float,
                    y: Float,
                    dx: Float,
                    dy: Float
                ) {
                    drawLine(
                        Mint,
                        Offset(x, y),
                        Offset(x + dx, y),
                        2.dp.toPx()
                    )

                    drawLine(
                        Mint,
                        Offset(x, y),
                        Offset(x, y + dy),
                        2.dp.toPx()
                    )
                }

                corner(0f, 0f, len, len)
                corner(size.width, 0f, -len, len)
                corner(0f, size.height, len, -len)
                corner(size.width, size.height, -len, -len)

                // Garis pindai bergerak naik turun
                val band = 36.dp.toPx()
                val top = (size.height - band) * progress

                drawRect(
                    Brush.verticalGradient(
                        listOf(
                            Color.Transparent,
                            Mint.copy(alpha = .55f)
                        ),
                        startY = top,
                        endY = top + band
                    ),
                    topLeft = Offset(0f, top),
                    size = Size(size.width, band)
                )
            }
        }

        Spacer(Modifier.height(32.dp))

        Text(
            text = "Sedang Menganalisis...",
            color = Color.White,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(10.dp))

        Text(
            text = "CoralScanAI sedang mengenali kondisi\nterumbu karang pada foto Anda.",
            color = Color.White.copy(alpha = .8f),
            fontSize = 14.sp,
            lineHeight = 20.sp,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(32.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            listOf(
                Color(0xFF27A06B),
                Color(0xFFFFE2A8),
                Color(0xFFE05A5F)
            ).forEach {
                Box(
                    Modifier
                        .alpha(0.5f + progress * 0.5f)
                        .size(10.dp)
                        .background(it, CircleShape)
                )
            }
        }

        Spacer(Modifier.weight(1f))

        Button(
            onClick = onCancel,
            modifier = Modifier
                .width(210.dp)
                .height(52.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.White,
                contentColor = Color(0xFF073B4C)
            )
        ) {
            Text(
                "Batalkan",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
