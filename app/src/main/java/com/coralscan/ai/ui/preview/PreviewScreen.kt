package com.coralscan.ai.ui.preview

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.coralscan.ai.ui.scan.loadBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private val Navy = Color(0xFF073B4C)
private val Teal = Color(0xFF087F80)

private data class PhotoData(val bitmap: Bitmap?, val name: String, val info: String)

private fun readPhoto(context: Context, uri: Uri): PhotoData {
    val resolver = context.contentResolver
    var name = uri.lastPathSegment ?: "foto.jpg"
    if (uri.scheme == "content") {
        resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use {
            if (it.moveToFirst()) name = it.getString(0) ?: name
        }
    }
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
    val bitmap = loadBitmap(context, uri)
    var w = bounds.outWidth
    var h = bounds.outHeight
    // Tukar ukuran kalau foto diputar oleh data EXIF
    if (bitmap != null && (bitmap.width > bitmap.height) != (w > h)) w = h.also { h = w }
    val type = bounds.outMimeType?.substringAfter('/')?.uppercase()?.replace("JPEG", "JPG") ?: "Foto"
    val status = if (bitmap != null) "Siap dianalisis" else "Gagal dibaca"
    return PhotoData(bitmap, name, "$type · $w × $h px · $status")
}

@Composable
fun PreviewScreen(
    photo: Uri,
    onBack: () -> Unit,
    onChangePhoto: () -> Unit,
    onAnalyze: () -> Unit
) {
    val context = LocalContext.current
    val data by produceState<PhotoData?>(null, photo) {
        value = withContext(Dispatchers.IO) { runCatching { readPhoto(context, photo) }.getOrNull() }
    }
    BackHandler(onBack = onBack)

    Column(
        Modifier
            .fillMaxSize()
            .background(Color(0xFFE3F1ED))
            .safeDrawingPadding()
            .padding(horizontal = 18.dp, vertical = 12.dp)
    ) {
        Box(Modifier.fillMaxWidth().height(44.dp), contentAlignment = Alignment.Center) {
            Text(
                "‹",
                Modifier.align(Alignment.CenterStart).clickable(onClick = onBack).padding(horizontal = 12.dp),
                color = Navy,
                fontSize = 30.sp
            )
            Text("Pratinjau Foto", color = Navy, fontSize = 17.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(16.dp))
        Box(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xFFC9E2DD))
        ) {
            data?.bitmap?.let {
                Image(it.asImageBitmap(), "Foto karang", Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
            }
        }
        Spacer(Modifier.height(20.dp))
        Text(data?.name ?: "Memuat foto...", color = Navy, fontSize = 18.sp, fontWeight = FontWeight.Bold, maxLines = 1)
        Text(data?.info ?: "", color = Color(0xFF5F7880), fontSize = 12.sp)
        Spacer(Modifier.height(28.dp))
        PreviewButton("Ganti Foto", Color.White, Navy, true, onChangePhoto)
        Spacer(Modifier.height(10.dp))
        PreviewButton("Analisis dengan AI", Teal, Color.White, data?.bitmap != null, onAnalyze)
    }
}

@Composable
private fun PreviewButton(text: String, container: Color, content: Color, enabled: Boolean, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.fillMaxWidth().height(52.dp),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(containerColor = container, contentColor = content)
    ) {
        Text(text, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
    }
}