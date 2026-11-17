package com.example.kostliv.feature.splitbill

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.core.UseCaseGroup
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val TAG = "ScanReceiptScreen"

private val ScanRosePink = Color(0xFFE48AA8)
private val ScanPeach = Color(0xFFF4AA8A)
private val ScanFrameBg = Color(0xFF613F4B)
private val ScanButtonStart = Color(0xFFD97B9E)
private val ScanButtonEnd = Color(0xFFE6908F)

@Composable
fun ScanReceiptScreen(
    onBackClick: () -> Unit,
    onReceiptScanned: (Uri, ReceiptReviewData) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    // ---------- Izin kamera ----------
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                    PackageManager.PERMISSION_GRANTED
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted -> hasCameraPermission = granted }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) permissionLauncher.launch(Manifest.permission.CAMERA)
    }

    // ---------- Galeri ----------
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let { processImage(context, it, onReceiptScanned) }
    }

    // ---------- Ambil foto ----------
    val imageCapture = remember {
        ImageCapture.Builder()
            .setCaptureMode(ImageCapture.CAPTURE_MODE_MAXIMIZE_QUALITY)
            .build()
    }
    var isCapturing by remember { mutableStateOf(false) }

    fun takePhoto() {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
            return
        }
        if (isCapturing) return
        isCapturing = true

        val photoFile = File(context.cacheDir, "struk_${System.currentTimeMillis()}.jpg")
        val outputOptions = ImageCapture.OutputFileOptions.Builder(photoFile).build()

        imageCapture.takePicture(
            outputOptions,
            ContextCompat.getMainExecutor(context),
            object : ImageCapture.OnImageSavedCallback {
                override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                    isCapturing = false
                    val uri = Uri.fromFile(photoFile)
                    processImage(context, uri, onReceiptScanned)
                }

                override fun onError(exception: ImageCaptureException) {
                    isCapturing = false
                    Log.e(TAG, "Gagal mengambil foto", exception)
                    Toast.makeText(context, "Gagal mengambil foto, coba lagi", Toast.LENGTH_SHORT).show()
                }
            }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(ScanRosePink, ScanPeach)))
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 16.dp)
    ) {
        // Header: tombol kembali, judul, tombol galeri
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .clickable(onClick = onBackClick),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.ChevronLeft,
                    contentDescription = "Kembali",
                    tint = ScanRosePink,
                    modifier = Modifier.size(26.dp)
                )
            }

            Text(
                text = "Scan Struk",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 14.dp)
            )

            // Tombol pilih dari galeri
            Box(
                modifier = Modifier
                    .padding(end = 12.dp)
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White)
                    .clickable { galleryLauncher.launch("image/*") },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Image,
                    contentDescription = "Pilih dari galeri",
                    tint = ScanRosePink,
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Posisikan struk di dalam bingkai.",
            fontSize = 13.sp,
            color = Color.White
        )

        Spacer(modifier = Modifier.height(28.dp))

        // Bingkai scan = preview kamera
        val frameShape = RoundedCornerShape(24.dp)
        Box(
            modifier = Modifier
                .padding(horizontal = 12.dp)
                .fillMaxWidth()
                .weight(1f)
                .clip(frameShape)
                .background(ScanFrameBg)
        ) {
            if (hasCameraPermission) {
                CameraPreview(
                    imageCapture = imageCapture,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                CameraPermissionPlaceholder(
                    onRequestPermission = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            // Border putih digambar paling atas supaya tidak tertutup preview
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .border(2.dp, Color.White, frameShape)
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = "Pastikan nama item dan nominal terbaca.\nKamu dapat memperbaikinya setelah scan.",
            fontSize = 12.sp,
            lineHeight = 20.sp,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 15.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Tombol ambil foto: langsung memotret & OCR
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .alpha(if (isCapturing) 0.7f else 1f)
                .clip(RoundedCornerShape(20.dp))
                .background(Brush.horizontalGradient(listOf(ScanButtonStart, ScanButtonEnd)))
                .clickable(enabled = !isCapturing, onClick = ::takePhoto),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (isCapturing) "Memindai Struk (OCR)..." else "Ambil Foto Struk",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
    }
}

private fun processImage(
    context: android.content.Context,
    uri: Uri,
    onReceiptScanned: (Uri, ReceiptReviewData) -> Unit
) {
    try {
        val image = InputImage.fromFilePath(context, uri)
        val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

        recognizer.process(image)
            .addOnSuccessListener { visionText ->
                val parsedData = parseReceipt(visionText)
                onReceiptScanned(uri, parsedData)
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "OCR Gagal", e)
                Toast.makeText(context, "Gagal membaca teks struk, menggunakan data default", Toast.LENGTH_SHORT).show()
                val fallbackData = ReceiptReviewData(
                    title = "Struk Belanja",
                    date = SimpleDateFormat("dd MMMM yyyy", Locale.forLanguageTag("id-ID")).format(Date()),
                    items = listOf(ReceiptReviewItem(1, "Item Belanja", 1, 25000L))
                )
                onReceiptScanned(uri, fallbackData)
            }
    } catch (e: Exception) {
        Log.e(TAG, "Gagal memproses gambar untuk OCR", e)
        Toast.makeText(context, "Gagal memproses gambar", Toast.LENGTH_SHORT).show()
        val fallbackData = ReceiptReviewData(
            title = "Struk Belanja",
            date = SimpleDateFormat("dd MMMM yyyy", Locale.forLanguageTag("id-ID")).format(Date()),
            items = listOf(ReceiptReviewItem(1, "Item Belanja", 1, 25000L))
        )
        onReceiptScanned(uri, fallbackData)
    }
}

private fun parseReceiptText(resultText: String): ReceiptReviewData {
    val lines = resultText.lines().map { it.trim() }.filter { it.isNotBlank() }
    val items = mutableListOf<ReceiptReviewItem>()
    var storeName = "Struk Belanja"
    var scannedDate: String? = null

    val datePatternRegex = Regex("""\b(\d{1,2})[/\.-](\d{1,2})[/\.-](\d{2,4})\b|\b(\d{4})[/\.-](\d{1,2})[/\.-](\d{1,2})\b""")
    val timePatternRegex = Regex("""\b\d{1,2}:\d{2}(?::\d{2})?\b""")

    if (lines.isNotEmpty()) {
        for (i in 0 until minOf(5, lines.size)) {
            val line = lines[i]
            val lower = line.lowercase()

            if (scannedDate == null && (datePatternRegex.containsMatchIn(line) || lower.contains("tanggal") || lower.contains("date"))) {
                val dateMatch = datePatternRegex.find(line)
                if (dateMatch != null) {
                    scannedDate = dateMatch.value
                }
            }

            if (storeName == "Struk Belanja" && line.length in 3..40 &&
                !lower.contains("jl.") && !lower.contains("telp") && !lower.contains("http") &&
                !datePatternRegex.containsMatchIn(line) && !lower.contains("tanggal")) {
                storeName = line
            }
        }
    }

    var scannedSubtotal: Long? = null
    var scannedTax: Long? = null
    var scannedService: Long = 0
    var scannedDiscount: Long = 0
    var scannedTotal: Long? = null

    val strictPriceRegex = Regex("""(?:Rp\.?\s*)(\d{1,3}(?:[.,]\d{3})+|\d{4,})|\b(\d{1,3}(?:\.\d{3})+)\b""")

    fun extractPricesFromLine(line: String): List<Long> {
        val cleanLine = line.replace(datePatternRegex, " ").replace(timePatternRegex, " ")
        val results = mutableListOf<Long>()
        val matches = strictPriceRegex.findAll(cleanLine)
        for (m in matches) {
            val g1 = m.groupValues.getOrNull(1)?.takeIf { it.isNotBlank() }
            val g2 = m.groupValues.getOrNull(2)?.takeIf { it.isNotBlank() }
            val valStr = (g1 ?: g2 ?: "").replace(".", "").replace(",", "")
            val num = valStr.toLongOrNull() ?: continue

            if (num in 2020..2035 && !m.value.lowercase().contains("rp")) {
                continue
            }
            if (num >= 500) {
                results.add(num)
            }
        }
        return results
    }

    val summaryKeywords = listOf("subtotal", "sub total", "tax", "pajak", "pb1", "ppn", "service", "layanan", "disc", "diskon", "potongan", "tunai", "cash", "kembali", "change", "debit", "qris", "visa", "kasir", "cashier", "tanggal", "date", "telp", "jl.", "terima kasih", "welcome", "total", "bayar", "kembalian")

    fun isSummaryOrHeaderLine(text: String): Boolean {
        val lower = text.lowercase()
        return summaryKeywords.any { lower.contains(it) } || datePatternRegex.containsMatchIn(text)
    }

    for (line in lines) {
        val lower = line.lowercase()
        val prices = extractPricesFromLine(line)

        if (lower.contains("subtotal") || lower.contains("sub total")) {
            if (prices.isNotEmpty()) scannedSubtotal = prices.last()
            continue
        }
        if (lower.contains("total") && !lower.contains("sub")) {
            if (prices.isNotEmpty()) scannedTotal = prices.last()
            continue
        }
        if (lower.contains("tax") || lower.contains("pajak") || lower.contains("pb1") || lower.contains("ppn")) {
            if (prices.isNotEmpty()) scannedTax = prices.last()
            continue
        }
        if (lower.contains("service") || lower.contains("layanan")) {
            if (prices.isNotEmpty()) scannedService = prices.last()
            continue
        }
        if (lower.contains("disc") || lower.contains("diskon") || lower.contains("potongan")) {
            if (prices.isNotEmpty()) scannedDiscount = prices.last()
            continue
        }

        if (isSummaryOrHeaderLine(line)) {
            continue
        }

        if (prices.isNotEmpty()) {
            val price = prices.last()

            var cleanLine = line.replace(datePatternRegex, "").replace(timePatternRegex, "")
            val priceMatches = strictPriceRegex.findAll(cleanLine).map { it.value }.toList()
            for (pStr in priceMatches) {
                cleanLine = cleanLine.replace(pStr, "")
            }
            cleanLine = cleanLine.trim('.', '-', ':', ' ', '_', '\t', '/')

            if (cleanLine.length > 1) {
                var qty = 1
                val qtyRegex = Regex("""^(\d+)\s*[xX@]\s*(.*)""")
                val qtyMatch = qtyRegex.find(cleanLine)
                val itemName = if (qtyMatch != null) {
                    qty = qtyMatch.groupValues[1].toIntOrNull() ?: 1
                    qtyMatch.groupValues[2].trim()
                } else {
                    cleanLine
                }

                val lowerName = itemName.lowercase()
                if (!isSummaryOrHeaderLine(itemName) && !lowerName.contains("total")) {
                    items.add(
                        ReceiptReviewItem(
                            id = items.size + 1,
                            name = itemName,
                            quantity = qty,
                            price = price
                        )
                    )
                }
            }
        }
    }

    if (items.isEmpty()) {
        items.add(
            ReceiptReviewItem(
                id = 1,
                name = "Item Belanja",
                quantity = 1,
                price = scannedSubtotal ?: scannedTotal ?: 25000L
            )
        )
    }

    val calculatedSubtotal = items.sumOf { it.price * it.quantity }
    val taxVal = scannedTax ?: (calculatedSubtotal * 10 / 100)
    val calculatedTotalWithoutOther = calculatedSubtotal + taxVal + scannedService - scannedDiscount
    val otherVal = if (scannedTotal != null) {
        scannedTotal - calculatedTotalWithoutOther
    } else {
        0L
    }

    val formattedDate = scannedDate ?: SimpleDateFormat("dd MMMM yyyy", Locale.forLanguageTag("id-ID")).format(Date())
    val taxPct = if (scannedTax != null && calculatedSubtotal > 0) {
        ((scannedTax * 100) / calculatedSubtotal).toInt()
    } else {
        10
    }

    return ReceiptReviewData(
        title = if (storeName.length > 30) "Struk Belanja" else storeName,
        date = formattedDate,
        items = items,
        taxPercent = taxPct,
        service = scannedService,
        discount = scannedDiscount,
        other = otherVal
    )
}

/** Preview kamera belakang (CameraX) + use case ImageCapture untuk memotret. */
@Composable
private fun CameraPreview(
    imageCapture: ImageCapture,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val previewView = remember {
        PreviewView(context).apply {
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
    }

    DisposableEffect(lifecycleOwner) {
        val providerFuture = ProcessCameraProvider.getInstance(context)

        providerFuture.addListener({
            val cameraProvider = providerFuture.get()

            val preview = Preview.Builder().build().also {
                it.setSurfaceProvider(previewView.surfaceProvider)
            }

            val useCaseGroup = UseCaseGroup.Builder()
                .addUseCase(preview)
                .addUseCase(imageCapture)
                .apply {
                    previewView.viewPort?.let { setViewPort(it) }
                }
                .build()

            try {
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(
                    lifecycleOwner,
                    CameraSelector.DEFAULT_BACK_CAMERA,
                    useCaseGroup
                )
            } catch (e: Exception) {
                Log.e(TAG, "Gagal membuka kamera", e)
            }
        }, ContextCompat.getMainExecutor(context))

        onDispose {
            if (providerFuture.isDone) {
                runCatching { providerFuture.get().unbindAll() }
            }
        }
    }

    AndroidView(
        factory = { previewView },
        modifier = modifier
    )
}

@Composable
private fun CameraPermissionPlaceholder(
    onRequestPermission: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Izin kamera diperlukan untuk memindai struk.",
            fontSize = 13.sp,
            color = Color.White,
            textAlign = TextAlign.Center
        )

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(14.dp))
                .background(Color.White)
                .clickable(onClick = onRequestPermission)
                .padding(horizontal = 20.dp, vertical = 10.dp)
        ) {
            Text(
                text = "Izinkan Kamera",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = ScanRosePink
            )
        }
    }
}
