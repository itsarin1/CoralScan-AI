package com.coralscan.ai.ui.result

import androidx.compose.ui.graphics.Color
import com.coralscan.ai.R
import com.coralscan.ai.data.model.CoralClass
import java.util.Locale

internal val ButtonTeal = Color(0xFF0B7F7C)
internal val TrackColor = Color(0xFFE3EDEB)

internal data class InfoItem(val title: String, val body: String)

internal data class ResultTheme(
    val background: Color,
    val accent: Color,
    val title: String,
    val subtitle: String,
    val iconRes: Int?,            // null = ikon "?" (Bukan Karang)
    val description: String,
    val sectionTitle: String,
    val infoItems: List<InfoItem>,
    val disclaimer: String,
    val primaryButton: String,
    val secondaryButton: String
)

internal fun CoralClass.barColor(): Color = when (this) {
    CoralClass.SEHAT -> Color(0xFF27A06B)
    CoralClass.MEMUTIH -> Color(0xFFF3D39A)
    CoralClass.MATI -> Color(0xFFD9534F)
    CoralClass.BUKAN_KARANG -> Color(0xFF9DB3B1)
}

internal fun CoralClass.rowLabel(): String = when (this) {
    CoralClass.SEHAT -> "Sehat"
    CoralClass.MEMUTIH -> "Memutih"
    CoralClass.MATI -> "Mati"
    CoralClass.BUKAN_KARANG -> "Bukan Karang"
}

internal fun formatPercent(value: Float): String =
    String.format(Locale.forLanguageTag("id-ID"), "%.1f%%", value)

private const val DISCLAIMER =
    "Skor keyakinan adalah probabilitas prediksi model, bukan persentase kesehatan karang. Hasil bukan diagnosis ahli."

internal fun resultTheme(c: CoralClass): ResultTheme = when (c) {

    CoralClass.SEHAT -> ResultTheme(
        background = Color(0xFFE2F0EB),
        accent = Color(0xFF2A9D6F),
        title = "Sehat",
        subtitle = "Healthy Corals",
        iconRes = R.drawable.ic_sehat,
        description = "CoralScan AI mengklasifikasikan foto terumbu karang ke dalam kategori sehat.",
        sectionTitle = "Pelajari Lebih Lanjut",
        infoItems = listOf(
            InfoItem("Apa itu karang sehat?", "Koloni hewan karang yang hidup bersama alga simbiotik (zooxanthellae)."),
            InfoItem("Ciri umum", "Warna alami, permukaan utuh, dan polip tampak hidup."),
            InfoItem("Manfaat", "Rumah bagi biota laut dan pelindung pantai."),
            InfoItem("Jaga bersama", "Jangan menyentuh atau menginjak karang, dan kurangi sampah ke laut.")
        ),
        disclaimer = DISCLAIMER,
        primaryButton = "Simpan Hasil",
        secondaryButton = "Pindai Kembali"
    )

    CoralClass.MEMUTIH -> ResultTheme(
        background = Color(0xFFFCEBD0),
        accent = Color(0xFFE8913A),
        title = "Memutih",
        subtitle = "Bleached Corals",
        iconRes = R.drawable.ic_memutih,
        description = "CoralScan AI mengklasifikasikan foto terumbu karang ke dalam kategori memutih.",
        sectionTitle = "Pelajari Lebih Lanjut",
        infoItems = listOf(
            InfoItem("Apa itu coral bleaching?", "Hilangnya alga simbiotik atau pigmen sehingga karang tampak pucat."),
            InfoItem("Penyebab", "Terutama suhu laut yang naik, juga polusi dan cahaya berlebih."),
            InfoItem("Dampak", "Karang kekurangan energi, melemah, dan rentan penyakit."),
            InfoItem("Masih bisa pulih", "Karang memutih belum tentu mati dan dapat pulih bila kondisi membaik.")
        ),
        disclaimer = DISCLAIMER,
        primaryButton = "Simpan Hasil",
        secondaryButton = "Pindai Kembali"
    )

    CoralClass.MATI -> ResultTheme(
        background = Color(0xFFF7D9D8),
        accent = Color(0xFFD94F4F),
        title = "Mati",
        subtitle = "Dead Corals",
        iconRes = R.drawable.ic_mati,
        description = "CoralScan AI mengklasifikasikan foto terumbu karang ke dalam kategori mati.",
        sectionTitle = "Pelajari Lebih Lanjut",
        infoItems = listOf(
            InfoItem("Apa itu karang mati?", "Karang yang jaringan hidupnya hilang dan tersisa kerangka kapur."),
            InfoItem("Ciri umum", "Kusam, tertutup alga atau sedimen, sering patah."),
            InfoItem("Dampak", "Habitat dan keanekaragaman biota laut berkurang."),
            InfoItem("Lindungi habitat", "Jaga kualitas air, hindari jangkar di terumbu, dukung kawasan konservasi.")
        ),
        disclaimer = DISCLAIMER,
        primaryButton = "Simpan Hasil",
        secondaryButton = "Pindai Kembali"
    )

    CoralClass.BUKAN_KARANG -> ResultTheme(
        background = Color(0xFFD5E6E4),
        accent = Color(0xFF173B45),
        title = "Bukan Karang",
        subtitle = "Non - Coral",
        iconRes = null,
        description = "Model AI tidak mengenali terumbu karang pada foto ini, sehingga kondisi karang tidak dapat diklasifikasikan.",
        sectionTitle = "Tips Pengambilan Foto",
        infoItems = listOf(
            InfoItem("Arahkan ke karang", "Pastikan objek utama adalah terumbu karang, bukan ikan, pasir, atau benda lain."),
            InfoItem("Dekatkan kamera", "Ambil foto dari jarak 0,5 sampai 1 meter agar tekstur karang terlihat jelas."),
            InfoItem("Cahaya cukup", "Hindari foto terlalu gelap atau terlalu silau akibat pantulan cahaya."),
            InfoItem("Tahan kamera stabil", "Foto yang buram membuat model sulit mengenali objek.")
        ),
        disclaimer = "$DISCLAIMER Jika kamu yakin ini karang, coba ambil foto dari sudut lain.",
        primaryButton = "Ambil Ulang Foto",
        secondaryButton = "Pilih Foto Lain"
    )
}