package com.coralscan.ai.ui.scan

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.view.CameraController
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.coralscan.ai.R
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private val Mint = Color(0xFF7FE0D0)
private val Amber = Color(0xFFFFC56E)

@Composable
fun CameraScreen(
    initialPhoto: Uri? = null,   // foto dari galeri (Beranda / sheet Pindai)
    onBack: () -> Unit,
    onImageReady: (Uri) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val cameraController = remember {
        LifecycleCameraController(context).apply {
            setEnabledUseCases(CameraController.IMAGE_CAPTURE)
        }
    }
    var flashOn by rememberSaveable { mutableStateOf(false) }
    // Foto yang sudah diambil; null = kamera masih live
    var photo by rememberSaveable { mutableStateOf(initialPhoto) }
    val bitmap by produceState<Bitmap?>(null, photo) {
        value = null
        value = photo?.let { withContext(Dispatchers.IO) { loadBitmap(context, it) } }
    }
    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                    PackageManager.PERMISSION_GRANTED
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { hasPermission = it }
    val galleryLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri -> uri?.let { photo = it } }

    // Kalau sudah ada foto, tombol kembali = foto ulang
    val back: () -> Unit = { if (photo != null && photo != initialPhoto) photo = null else onBack() }
    BackHandler(onBack = back)

    LaunchedEffect(Unit) {
        if (!hasPermission) permissionLauncher.launch(Manifest.permission.CAMERA)
    }

    DisposableEffect(hasPermission, lifecycleOwner) {
        if (hasPermission) cameraController.bindToLifecycle(lifecycleOwner)
        onDispose { cameraController.unbind() }
    }

    fun takePhoto() {
        if (!hasPermission || cameraController.cameraInfo == null) return
        cameraController.imageCaptureFlashMode =
            if (flashOn) ImageCapture.FLASH_MODE_ON else ImageCapture.FLASH_MODE_OFF
        val file = File(context.cacheDir, "karang_${System.currentTimeMillis()}.jpg")
        cameraController.takePicture(
            ImageCapture.OutputFileOptions.Builder(file).build(),
            ContextCompat.getMainExecutor(context),
            object : ImageCapture.OnImageSavedCallback {
                override fun onImageSaved(results: ImageCapture.OutputFileResults) {
                    photo = Uri.fromFile(file)
                }

                override fun onError(exception: ImageCaptureException) {
                    Toast.makeText(context, "Gagal mengambil foto", Toast.LENGTH_SHORT).show()
                }
            }
        )
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF0A7886), Color(0xFF074A58))))
            .safeDrawingPadding()
    ) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            DrawnButton("Kembali", back) {
                val path = Path().apply {
                    moveTo(size.width * .65f, size.height * .2f)
                    lineTo(size.width * .35f, size.height * .5f)
                    lineTo(size.width * .65f, size.height * .8f)
                }
                drawPath(path, Color.White, style = Stroke(2.dp.toPx()))
            }
            Text(
                "Pindai Karang",
                Modifier.weight(1f),
                color = Color.White,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.size(40.dp))   // penyeimbang supaya judul tetap di tengah
        }

        // Bingkai pemindaian
        Box(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 31.dp, vertical = 24.dp)
        ) {
            Box(Modifier.fillMaxSize().padding(9.dp).clip(RoundedCornerShape(20.dp))) {
                if (hasPermission) {
                    AndroidView(
                        factory = {
                            PreviewView(it).apply {
                                implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                                this.controller = cameraController
                            }
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Text(
                        "Izinkan akses kamera.\nKetuk di sini.",
                        Modifier
                            .align(Alignment.Center)
                            .clickable { permissionLauncher.launch(Manifest.permission.CAMERA) }
                            .padding(16.dp),
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                }
                bitmap?.let {
                    Image(
                        it.asImageBitmap(),
                        contentDescription = "Foto karang",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
            }
            Canvas(Modifier.fillMaxSize()) {
                drawRoundRect(
                    Color.White,
                    cornerRadius = CornerRadius(28.dp.toPx()),
                    style = Stroke(
                        2.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10.dp.toPx(), 8.dp.toPx()))
                    )
                )
                val x = 24.dp.toPx()
                val y = 72.dp.toPx()
                val len = 76.dp.toPx()
                fun corner(cx: Float, cy: Float, dx: Float, dy: Float) {
                    drawLine(Mint, Offset(cx, cy), Offset(cx + dx, cy), 3.dp.toPx(), StrokeCap.Round)
                    drawLine(Mint, Offset(cx, cy), Offset(cx, cy + dy), 3.dp.toPx(), StrokeCap.Round)
                }
                corner(x, y, len, len)
                corner(size.width - x, y, -len, len)
                corner(x, size.height - y, len, -len)
                corner(size.width - x, size.height - y, -len, -len)
                drawCircle(Color.White.copy(alpha = .6f), 7.dp.toPx(), Offset(46.dp.toPx(), 52.dp.toPx()))
            }
        }

        Text(
            if (photo == null)
                "Fokuskan satu koloni karang dari jarak dekat. Pastikan cahaya cukup dan foto tidak buram."
            else
                "Pastikan satu koloni terlihat jelas, tidak buram, dan minim objek lain sebelum analisis.",
            Modifier
                .padding(horizontal = 31.dp)
                .fillMaxWidth()
                .background(Color(0xFF073E4F), RoundedCornerShape(22.dp))
                .padding(horizontal = 12.dp, vertical = 17.dp),
            color = Color.White,
            fontSize = 12.sp,
            textAlign = TextAlign.Center
        )

        Row(
            Modifier.fillMaxWidth().padding(horizontal = 45.dp, vertical = 36.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SideButton("Buka galeri", {
                galleryLauncher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            }) {
                Icon(painterResource(R.drawable.ic_gallery), null, Modifier.size(24.dp), Color.White)
            }
            Box(
                Modifier
                    .size(84.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF0B7F80))
                    .border(5.dp, Color.White, CircleShape)
                    .clickable { photo?.let(onImageReady) ?: takePhoto() }
                    .semantics { contentDescription = if (photo == null) "Ambil foto" else "Analisis foto" },
                contentAlignment = Alignment.Center
            ) {
                Icon(painterResource(R.drawable.ic_nav_pindai), null, Modifier.size(28.dp), Color.White)
            }
            SideButton(
                if (flashOn) "Matikan flash" else "Nyalakan flash",
                { flashOn = !flashOn }
            ) {
                Canvas(Modifier.size(24.dp)) {
                    val w = size.width
                    val h = size.height
                    val bolt = Path().apply {
                        moveTo(w * .56f, h * .08f)
                        lineTo(w * .22f, h * .56f)
                        lineTo(w * .48f, h * .56f)
                        lineTo(w * .42f, h * .92f)
                        lineTo(w * .78f, h * .42f)
                        lineTo(w * .52f, h * .42f)
                        close()
                    }
                    if (flashOn) drawPath(bolt, Amber)
                    else drawPath(bolt, Color.White, style = Stroke(1.8.dp.toPx()))
                }
            }
        }
    }
}

// Memuat foto (diperkecil) dan memutarnya sesuai data EXIF
internal fun loadBitmap(context: Context, uri: Uri): Bitmap? = runCatching {
    fun open() = context.contentResolver.openInputStream(uri)
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    open()?.use { BitmapFactory.decodeStream(it, null, bounds) }
    val options = BitmapFactory.Options().apply {
        inSampleSize = 1
        while (maxOf(bounds.outWidth, bounds.outHeight) / inSampleSize > 2048) inSampleSize *= 2
    }
    val source = open()?.use { BitmapFactory.decodeStream(it, null, options) } ?: return@runCatching null
    val orientation = open()?.use {
        ExifInterface(it).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
    }
    val degrees = when (orientation) {
        ExifInterface.ORIENTATION_ROTATE_90 -> 90f
        ExifInterface.ORIENTATION_ROTATE_180 -> 180f
        ExifInterface.ORIENTATION_ROTATE_270 -> 270f
        else -> 0f
    }
    val matrix = Matrix().apply { postRotate(degrees) }
    Bitmap.createBitmap(source, 0, 0, source.width, source.height, matrix, true)
}.getOrNull()

@Composable
private fun DrawnButton(label: String, onClick: () -> Unit, draw: DrawScope.() -> Unit) {
    Box(
        Modifier
            .size(40.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.size(22.dp), draw)
    }
}

@Composable
private fun SideButton(label: String, onClick: () -> Unit, content: @Composable () -> Unit) {
    Box(
        Modifier
            .size(56.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF17414A))
            .clickable(onClick = onClick)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}