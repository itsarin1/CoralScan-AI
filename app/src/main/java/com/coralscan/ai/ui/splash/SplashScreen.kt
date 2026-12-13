package com.coralscan.ai.ui.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.coralscan.ai.R
import com.coralscan.ai.ui.theme.CoralScanAITheme
import com.coralscan.ai.ui.theme.DeepOcean
import com.coralscan.ai.ui.theme.Seafoam
import kotlinx.coroutines.delay

// Warna khusus Splash (sesuai desain Figma)
private val LogoPink = Color(0xFFF8D9D9)
private val LogoFrame = Color(0xFFA6EBDD)
private val GlowAqua = Color(0xFF78DCCB)

@Composable
fun SplashScreen(
    onFinished: () -> Unit
) {
    val currentOnFinished = rememberUpdatedState(onFinished)
    val contentAlpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        contentAlpha.animateTo(1f, animationSpec = tween(durationMillis = 800))
        delay(1800)
        currentOnFinished.value()
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val screenHeight = maxHeight

        // 1. Foto latar terumbu karang
        Image(
            painter = painterResource(id = R.drawable.backgroundsplash),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // 2. Overlay gradient teal gelap di atas foto
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF0A5A6B).copy(alpha = 0.82f),
                            Color(0xFF0B4A5A).copy(alpha = 0.86f),
                            DeepOcean.copy(alpha = 0.90f)
                        )
                    )
                )
        )

        // 3. Lingkaran glow dan partikel kecil
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .alpha(contentAlpha.value)
        ) {
            val w = size.width
            val h = size.height

            // Lingkaran luar (lebih tipis)
            drawCircle(
                color = GlowAqua.copy(alpha = 0.06f),
                radius = w * 0.42f,
                center = Offset(w * 0.5f, h * 0.33f)
            )

            // Lingkaran dalam
            drawCircle(
                color = GlowAqua.copy(alpha = 0.12f),
                radius = w * 0.33f,
                center = Offset(w * 0.5f, h * 0.33f)
            )

            drawCircle(GlowAqua, 3.dp.toPx(), Offset(w * 0.115f, h * 0.158f))
            drawCircle(Color(0xFFC9A66B), 5.dp.toPx(), Offset(w * 0.84f, h * 0.114f))
            drawCircle(Color.White.copy(alpha = 0.8f), 2.dp.toPx(), Offset(w * 0.776f, h * 0.311f))
            drawCircle(Color(0xFFD6B4D9), 4.dp.toPx(), Offset(w * 0.17f, h * 0.623f))
            drawCircle(Color(0xFFFF856B), 3.dp.toPx(), Offset(w * 0.88f, h * 0.714f))
        }

        // 4. Logo
        Image(
            painter = painterResource(id = R.drawable.ic_logo_coralscan),
            contentDescription = "Logo CoralScan AI",
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = screenHeight * 0.33f - 90.dp)
                .size(180.dp)
                .alpha(contentAlpha.value)
        )

        // 5. Nama aplikasi dan tagline
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = screenHeight * 0.55f)
                .padding(horizontal = 56.dp)
                .alpha(contentAlpha.value),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "CoralScan AI",
                color = Color.White,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Kenali Kondisi Terumbu Karang dengan AI.",
                color = Seafoam,
                fontSize = 15.sp,
                textAlign = TextAlign.Center
            )
        }

        // 6. Gelombang dan teks bawah
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .systemBarsPadding()
                .padding(bottom = 24.dp)
                .alpha(contentAlpha.value),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            WaveLine(modifier = Modifier.size(width = 56.dp, height = 18.dp))

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Teknologi untuk laut kita",
                color = Color.White.copy(alpha = 0.85f),
                fontSize = 12.sp
            )
        }
    }
}

// Logo: bingkai scan + cabang karang, digambar dengan Canvas
@Composable
private fun CoralScanLogo(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val u = size.width / 100f

        val frameStyle = Stroke(width = 4.5f * u, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val coralStyle = Stroke(width = 8f * u, cap = StrokeCap.Round, join = StrokeJoin.Round)

        // Bingkai scan (empat sudut)
        val m = 4f * u
        val e = 100f * u - m
        val c = 28f * u
        val frame = Path().apply {
            moveTo(m, m + c); lineTo(m, m); lineTo(m + c, m)
            moveTo(e - c, m); lineTo(e, m); lineTo(e, m + c)
            moveTo(e, e - c); lineTo(e, e); lineTo(e - c, e)
            moveTo(m + c, e); lineTo(m, e); lineTo(m, e - c)
        }
        drawPath(path = frame, color = LogoFrame, style = frameStyle)

        // Cabang karang
        val coral = Path().apply {
            moveTo(50f * u, 78f * u); lineTo(50f * u, 36f * u)
            moveTo(50f * u, 62f * u); lineTo(32f * u, 44f * u); lineTo(32f * u, 32f * u)
            moveTo(50f * u, 56f * u); lineTo(68f * u, 38f * u); lineTo(68f * u, 26f * u)
            moveTo(50f * u, 46f * u); lineTo(59f * u, 37f * u)
        }
        drawPath(path = coral, color = LogoPink, style = coralStyle)
    }
}

// Garis gelombang kecil di bagian bawah
@Composable
private fun WaveLine(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val wave = Path().apply {
            moveTo(0f, h * 0.7f)
            cubicTo(w * 0.25f, h * 0.1f, w * 0.4f, h * 0.1f, w * 0.5f, h * 0.5f)
            cubicTo(w * 0.6f, h * 0.9f, w * 0.75f, h * 0.9f, w, h * 0.3f)
        }
        drawPath(
            path = wave,
            color = Color.White.copy(alpha = 0.85f),
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
fun SplashScreenPreview() {
    CoralScanAITheme {
        SplashScreen(onFinished = {})
    }
}