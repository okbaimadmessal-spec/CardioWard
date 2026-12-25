package com.cardioward.local.ui.screens

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas as AndroidCanvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Matrix
import android.graphics.Paint as AndroidPaint
import android.graphics.Path as AndroidPath
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import com.cardioward.local.ui.theme.CardioTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.FileProvider
import com.cardioward.local.data.local.entity.LocalAttachment
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

enum class MedicalPhotoFilterMode(val label: String) {
    ORIGINAL("Original HD"),
    ECG_HIGH_CONTRAST("⚡ Grille ECG & Texte Net (+)"),
    DOC_SCAN_BW("📄 Scan N&B Contrasté"),
    BRIGHTEN("☀️ Éclaircir (+)"),
    INVERT_NEGATIVE("🌓 Négatif")
}

data class NormalizedAnnotationStroke(
    val points: List<Pair<Float, Float>>, // Normalized 0f..1f coordinates relative to displayed box
    val colorArgb: Int,
    val strokeWidthRatio: Float = 0.006f
)

object MedicalPhotoStorage {
    const val CATEGORY_ECG_PHOTO = "ECG_PHOTO"
    const val CATEGORY_LAB_PHOTO = "LAB_PHOTO"
    const val CATEGORY_ECHO_PHOTO = "ECHO_PHOTO"
    const val CATEGORY_DOC_PHOTO = "DOC_PHOTO"

    fun attachmentsDir(context: Context): File =
        File(context.filesDir, "attachments").apply { mkdirs() }

    fun createNewPhotoFile(context: Context, prefix: String = "IMG"): File {
        val dir = attachmentsDir(context)
        val fileName = "${prefix}_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(4)}.jpg"
        return File(dir, fileName)
    }

    fun copyUriToInternalStorage(context: Context, uri: Uri, prefix: String = "IMG"): File? {
        return runCatching {
            val destFile = createNewPhotoFile(context, prefix)
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(destFile).use { output ->
                    input.copyTo(output)
                }
            }
            if (destFile.exists() && destFile.length() > 0L) destFile else null
        }.getOrNull()
    }

    fun resolveAttachmentFile(context: Context, internalFilePath: String): File {
        val direct = File(internalFilePath)
        if (direct.isAbsolute && direct.exists()) return direct
        val inAttachments = File(attachmentsDir(context), File(internalFilePath).name)
        if (inAttachments.exists()) return inAttachments
        return File(context.filesDir, internalFilePath)
    }

    fun loadRawBitmap(file: File, maxDim: Int = 3200): Bitmap? = runCatching {
        if (!file.exists()) return@runCatching null
        val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.absolutePath, boundsOpts)
        var sampleSize = 1
        while (boundsOpts.outWidth / sampleSize > maxDim || boundsOpts.outHeight / sampleSize > maxDim) {
            sampleSize *= 2
        }
        val decodeOpts = BitmapFactory.Options().apply {
            inSampleSize = sampleSize
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        BitmapFactory.decodeFile(file.absolutePath, decodeOpts)
    }.getOrNull()

    fun loadScaledBitmap(file: File, maxDim: Int = 1600) = runCatching {
        loadRawBitmap(file, maxDim)?.asImageBitmap()
    }.getOrNull()

    fun buildColorMatrixForFilter(filterMode: MedicalPhotoFilterMode): ColorMatrix? {
        return when (filterMode) {
            MedicalPhotoFilterMode.ORIGINAL -> null
            MedicalPhotoFilterMode.ECG_HIGH_CONTRAST -> {
                // Boost contrast (1.45x) and slightly shift brightness (-35) so faint ECG grids & thermal traces become sharp
                val c = 1.45f
                val t = -35f
                ColorMatrix(
                    floatArrayOf(
                        c, 0f, 0f, 0f, t,
                        0f, c, 0f, 0f, t,
                        0f, 0f, c, 0f, t,
                        0f, 0f, 0f, 1f, 0f
                    )
                )
            }
            MedicalPhotoFilterMode.DOC_SCAN_BW -> {
                val bw = ColorMatrix().apply { setSaturation(0f) }
                val c = 1.65f
                val t = -45f
                val contrast = ColorMatrix(
                    floatArrayOf(
                        c, 0f, 0f, 0f, t,
                        0f, c, 0f, 0f, t,
                        0f, 0f, c, 0f, t,
                        0f, 0f, 0f, 1f, 0f
                    )
                )
                bw.postConcat(contrast)
                bw
            }
            MedicalPhotoFilterMode.BRIGHTEN -> {
                val c = 1.12f
                val t = 38f
                ColorMatrix(
                    floatArrayOf(
                        c, 0f, 0f, 0f, t,
                        0f, c, 0f, 0f, t,
                        0f, 0f, c, 0f, t,
                        0f, 0f, 0f, 1f, 0f
                    )
                )
            }
            MedicalPhotoFilterMode.INVERT_NEGATIVE -> {
                ColorMatrix(
                    floatArrayOf(
                        -1f, 0f, 0f, 0f, 255f,
                        0f, -1f, 0f, 0f, 255f,
                        0f, 0f, -1f, 0f, 255f,
                        0f, 0f, 0f, 1f, 0f
                    )
                )
            }
        }
    }

    fun applyTransformationsToBitmap(
        source: Bitmap,
        rotationDegrees: Int,
        flipHorizontal: Boolean,
        filterMode: MedicalPhotoFilterMode,
        strokes: List<NormalizedAnnotationStroke> = emptyList()
    ): Bitmap {
        val matrix = Matrix()
        if (flipHorizontal) {
            matrix.postScale(-1f, 1f, source.width / 2f, source.height / 2f)
        }
        if (rotationDegrees % 360 != 0) {
            matrix.postRotate(rotationDegrees.toFloat())
        }
        val transformed = Bitmap.createBitmap(
            source, 0, 0, source.width, source.height, matrix, true
        )
        val outBmp = Bitmap.createBitmap(transformed.width, transformed.height, Bitmap.Config.ARGB_8888)
        val canvas = AndroidCanvas(outBmp)
        val paint = AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG or AndroidPaint.FILTER_BITMAP_FLAG)
        buildColorMatrixForFilter(filterMode)?.let { cm ->
            paint.colorFilter = ColorMatrixColorFilter(cm)
        }
        canvas.drawBitmap(transformed, 0f, 0f, paint)
        if (transformed != source) {
            transformed.recycle()
        }

        // Draw any annotations onto the full-resolution output bitmap
        if (strokes.isNotEmpty()) {
            val w = outBmp.width.toFloat()
            val h = outBmp.height.toFloat()
            val maxDim = maxOf(w, h)
            strokes.forEach { stroke ->
                if (stroke.points.size >= 2) {
                    val strokePaint = AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG).apply {
                        color = stroke.colorArgb
                        style = AndroidPaint.Style.STROKE
                        strokeWidth = (maxDim * stroke.strokeWidthRatio).coerceAtLeast(4f)
                        strokeCap = AndroidPaint.Cap.ROUND
                        strokeJoin = AndroidPaint.Join.ROUND
                    }
                    val path = AndroidPath()
                    val first = stroke.points.first()
                    path.moveTo(first.first * w, first.second * h)
                    for (i in 1 until stroke.points.size) {
                        val pt = stroke.points[i]
                        path.lineTo(pt.first * w, pt.second * h)
                    }
                    canvas.drawPath(path, strokePaint)
                }
            }
        }
        return outBmp
    }

    fun saveBitmapToInternalFile(bitmap: Bitmap, targetFile: File): Boolean {
        return runCatching {
            targetFile.parentFile?.mkdirs()
            FileOutputStream(targetFile).use { fos ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 98, fos)
                fos.flush()
            }
            true
        }.getOrDefault(false)
    }

    fun saveBitmapToPhoneGallery(context: Context, bitmap: Bitmap, title: String): Boolean {
        return runCatching {
            val cleanName = title.replace(Regex("[^A-Za-z0-9_-]"), "_").take(32).ifBlank { "CardioWard_Photo" }
            val fileName = "${cleanName}_${System.currentTimeMillis()}.jpg"
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/CardioWard")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
            }
            val resolver = context.contentResolver
            val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: return false
            resolver.openOutputStream(uri)?.use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 98, out)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
            }
            true
        }.getOrDefault(false)
    }

    fun sharePhotoFileHd(context: Context, file: File, title: String) {
        runCatching {
            if (!file.exists()) return
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "image/jpeg"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, title)
                putExtra(Intent.EXTRA_TEXT, title)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(
                Intent.createChooser(intent, "Partager la photo HD ($title)").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        }.onFailure {
            Toast.makeText(context, "Impossible de partager l'image : ${it.localizedMessage}", Toast.LENGTH_SHORT).show()
        }
    }
}

private val photoDateFmt = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.FRANCE)

/**
 * Reusable interactive Multi-Photo Capture + Gallery + Medical Image Studio Card
 * for ECGs (12 Dérivations), Lab Tests (Bilans Biologiques), Echocardiography (ETT/ETO), and Clinical Documents.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MedicalPhotoSectionCard(
    title: String,
    subtitle: String,
    categoryPrefix: String,
    defaultLabelPrefix: String,
    attachments: List<LocalAttachment>,
    accentColor: Color = Color(0xFF0D47A1),
    onAddAttachment: (LocalAttachment) -> Unit,
    onDeleteAttachment: (String) -> Unit,
    onAnalyzePhotoWithGemini: ((File) -> Unit)? = null
) {
    val context = LocalContext.current
    var photoRefreshVersion by remember { mutableIntStateOf(0) }

    val matchingPhotos = remember(attachments, categoryPrefix, photoRefreshVersion) {
        attachments
            .filter {
                it.category.startsWith(categoryPrefix, ignoreCase = true) ||
                    (categoryPrefix == MedicalPhotoStorage.CATEGORY_ECG_PHOTO &&
                        (it.category.contains("ECG", ignoreCase = true) || it.title.contains("ECG", ignoreCase = true)))
            }
            .sortedByDescending { it.createdAtEpochMillis }
    }

    var customPhotoTitle by remember { mutableStateOf("") }
    var pendingCameraFile by remember { mutableStateOf<File?>(null) }
    var fullScreenPhoto by remember { mutableStateOf<LocalAttachment?>(null) }

    // Camera capture launcher
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val captured = pendingCameraFile
        if (success && captured != null && captured.exists() && captured.length() > 0L) {
            val label = customPhotoTitle.trim().ifBlank {
                "$defaultLabelPrefix (${photoDateFmt.format(Date())})"
            }
            onAddAttachment(
                LocalAttachment(
                    title = label,
                    category = categoryPrefix,
                    internalFilePath = "attachments/${captured.name}",
                    mimeType = "image/jpeg"
                )
            )
            customPhotoTitle = ""
            photoRefreshVersion++
        }
    }

    // MULTI-IMAGE Gallery picker launcher
    val multiGalleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { uris: List<Uri> ->
        if (uris.isNotEmpty()) {
            val baseLabel = customPhotoTitle.trim().ifBlank {
                "$defaultLabelPrefix (${photoDateFmt.format(Date())})"
            }
            uris.forEachIndexed { index, uri ->
                val copied = MedicalPhotoStorage.copyUriToInternalStorage(context, uri, categoryPrefix)
                if (copied != null) {
                    val itemLabel = if (uris.size > 1) "$baseLabel #${index + 1}" else baseLabel
                    onAddAttachment(
                        LocalAttachment(
                            title = itemLabel,
                            category = categoryPrefix,
                            internalFilePath = "attachments/${copied.name}",
                            mimeType = "image/jpeg"
                        )
                    )
                }
            }
            customPhotoTitle = ""
            photoRefreshVersion++
        }
    }

    // Full-screen Medical Photo Studio & Editor Dialog
    fullScreenPhoto?.let { selected ->
        MedicalPhotoEditorStudioDialog(
            attachment = selected,
            refreshKey = photoRefreshVersion,
            onDismiss = { fullScreenPhoto = null },
            onSaveModifiedAttachment = { updatedAttachment ->
                onAddAttachment(updatedAttachment)
                photoRefreshVersion++
                fullScreenPhoto = updatedAttachment
            },
            onDeleteAttachment = { attId ->
                onDeleteAttachment(attId)
                fullScreenPhoto = null
            },
            onAnalyzePhotoWithGemini = onAnalyzePhotoWithGemini
        )
    }

    val resolvedAccent = if (accentColor == Color(0xFF0D47A1)) MaterialTheme.colorScheme.primary else accentColor
    val buttonContentColor = if (resolvedAccent == MaterialTheme.colorScheme.primary) MaterialTheme.colorScheme.onPrimary else Color.White

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, CardioTheme.colors.cardBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = resolvedAccent.copy(alpha = 0.14f),
                    shape = CircleShape,
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.AddAPhoto,
                            contentDescription = null,
                            tint = resolvedAccent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Spacer(Modifier.width(10.dp))
                Text(
                    text = title,
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(6.dp))
                Surface(
                    color = resolvedAccent.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Text(
                        text = "${matchingPhotos.size} photo(s)",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = resolvedAccent,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }
            }

            OutlinedTextField(
                value = customPhotoTitle,
                onValueChange = { customPhotoTitle = it },
                label = { Text("Légende (optionnel)", fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        runCatching {
                            val file = MedicalPhotoStorage.createNewPhotoFile(context, categoryPrefix)
                            pendingCameraFile = file
                            val uri = FileProvider.getUriForFile(
                                context,
                                "${context.packageName}.fileprovider",
                                file
                            )
                            cameraLauncher.launch(uri)
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 46.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = resolvedAccent,
                        contentColor = buttonContentColor
                    ),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
                ) {
                    Icon(Icons.Default.AddAPhoto, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        "Caméra HD (+1)",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                OutlinedButton(
                    onClick = { multiGalleryLauncher.launch("image/*") },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 46.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.2.dp, resolvedAccent),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
                ) {
                    Icon(Icons.Default.Image, contentDescription = null, tint = resolvedAccent, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        "Galerie (Multi)",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = resolvedAccent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (matchingPhotos.isEmpty()) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, CardioTheme.colors.cardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Aucune photo enregistrée",
                        fontSize = 12.sp,
                        color = CardioTheme.colors.subtleText,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    matchingPhotos.forEach { item ->
                        val file = MedicalPhotoStorage.resolveAttachmentFile(context, item.internalFilePath)
                        val thumb = remember(file.absolutePath, photoRefreshVersion, item.title) {
                            MedicalPhotoStorage.loadScaledBitmap(file, 640)
                        }

                        Card(
                            modifier = Modifier
                                .width(205.dp)
                                .clickable { fullScreenPhoto = item },
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
                            border = BorderStroke(1.dp, Color(0xFF334155))
                        ) {
                            Column {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(122.dp)
                                        .background(Color(0xFF020617)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (thumb != null) {
                                        Image(
                                            bitmap = thumb,
                                            contentDescription = item.title,
                                            modifier = Modifier.fillMaxSize(),
                                            contentScale = ContentScale.Crop
                                        )
                                    } else {
                                        Icon(
                                            Icons.Default.Image,
                                            contentDescription = null,
                                            tint = Color(0xFF64748B),
                                            modifier = Modifier.size(32.dp)
                                        )
                                    }
                                    Row(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(6.dp),
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Surface(
                                            color = Color.Black.copy(alpha = 0.68f),
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    Icons.Default.Edit,
                                                    contentDescription = "Modifier",
                                                    tint = Color(0xFF38BDF8),
                                                    modifier = Modifier.size(13.dp)
                                                )
                                                Spacer(Modifier.width(3.dp))
                                                Text(
                                                    "Modifier / HD",
                                                    color = Color.White,
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                }
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(
                                            Brush.verticalGradient(
                                                listOf(Color(0xFF0F172A), Color(0xFF1E293B))
                                            )
                                        )
                                        .padding(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = item.title,
                                        color = Color.White,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = photoDateFmt.format(Date(item.createdAtEpochMillis)),
                                        color = Color(0xFF94A3B8),
                                        fontSize = 10.5.sp,
                                        maxLines = 1
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Surface(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clickable { fullScreenPhoto = item },
                                            color = Color(0xFF0D9488),
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Text(
                                                text = "✏️ Éditer / Galerie",
                                                color = Color.White,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                maxLines = 1,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                                            )
                                        }
                                        if (onAnalyzePhotoWithGemini != null && file.exists()) {
                                            Surface(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .clickable { onAnalyzePhotoWithGemini(file) },
                                                color = Color(0xFFE11D48),
                                                shape = RoundedCornerShape(8.dp)
                                            ) {
                                                Text(
                                                    text = "🤖 IA Gemini",
                                                    color = Color.White,
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    maxLines = 1,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MedicalPhotoEditorStudioDialog(
    attachment: LocalAttachment,
    refreshKey: Int,
    onDismiss: () -> Unit,
    onSaveModifiedAttachment: (LocalAttachment) -> Unit,
    onDeleteAttachment: (String) -> Unit,
    onAnalyzePhotoWithGemini: ((File) -> Unit)? = null
) {
    val context = LocalContext.current
    val file = remember(attachment.internalFilePath, refreshKey) {
        MedicalPhotoStorage.resolveAttachmentFile(context, attachment.internalFilePath)
    }

    var editedTitle by remember(attachment) { mutableStateOf(attachment.title) }
    var editedCategory by remember(attachment) { mutableStateOf(attachment.category) }
    var rotationDegrees by remember { mutableIntStateOf(0) }
    var flipHorizontal by remember { mutableStateOf(false) }
    var selectedFilter by remember { mutableStateOf(MedicalPhotoFilterMode.ORIGINAL) }

    // Interactive Zoom/Pan vs Annotation Pen
    var isAnnotationMode by remember { mutableStateOf(false) }
    var zoomScale by remember { mutableFloatStateOf(1f) }
    var panOffset by remember { mutableStateOf(Offset.Zero) }

    val strokes = remember { mutableStateListOf<NormalizedAnnotationStroke>() }
    val currentStrokePoints = remember { mutableStateListOf<Pair<Float, Float>>() }
    var selectedPenColor by remember { mutableStateOf(Color(0xFFEF4444)) } // Red alert pen default
    var canvasBoxSize by remember { mutableStateOf(IntSize(1, 1)) }
    var showEditControls by remember { mutableStateOf(true) }

    // Replace photo from gallery launcher
    val replaceGalleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            val copied = MedicalPhotoStorage.copyUriToInternalStorage(context, uri, editedCategory)
            if (copied != null) {
                val updated = attachment.copy(
                    title = editedTitle.trim().ifBlank { attachment.title },
                    category = editedCategory,
                    internalFilePath = "attachments/${copied.name}"
                )
                onSaveModifiedAttachment(updated)
                Toast.makeText(context, "Image remplacée en haute résolution !", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val baseBitmap = remember(file.absolutePath, refreshKey) {
        MedicalPhotoStorage.loadRawBitmap(file, 3200)
    }

    val previewBitmap = remember(baseBitmap, rotationDegrees, flipHorizontal, selectedFilter) {
        baseBitmap?.let { bmp ->
            MedicalPhotoStorage.applyTransformationsToBitmap(
                source = bmp,
                rotationDegrees = rotationDegrees,
                flipHorizontal = flipHorizontal,
                filterMode = selectedFilter,
                strokes = emptyList()
            )
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            shape = RoundedCornerShape(20.dp),
            color = Color(0xFF050D1A)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Top Header Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(CardioTheme.colors.headerGradientStart)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = editedTitle.ifBlank { attachment.title },
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${photoDateFmt.format(Date(attachment.createdAtEpochMillis))} • Catégorie: $editedCategory • Zoom ${"%.1f".format(zoomScale)}x",
                            color = Color(0xFF93C5FD),
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                        // Save to Phone Gallery Button
                        Button(
                            onClick = {
                                val src = baseBitmap
                                if (src != null) {
                                    val finalBmp = MedicalPhotoStorage.applyTransformationsToBitmap(
                                        source = src,
                                        rotationDegrees = rotationDegrees,
                                        flipHorizontal = flipHorizontal,
                                        filterMode = selectedFilter,
                                        strokes = strokes.toList()
                                    )
                                    val ok = MedicalPhotoStorage.saveBitmapToPhoneGallery(
                                        context = context,
                                        bitmap = finalBmp,
                                        title = editedTitle.ifBlank { attachment.title }
                                    )
                                    if (ok) {
                                        Toast.makeText(context, "✅ Photo HD enregistrée dans la Galerie (Album Pictures/CardioWard) !", Toast.LENGTH_LONG).show()
                                    } else {
                                        Toast.makeText(context, "Erreur lors de l'enregistrement dans la galerie.", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF059669)),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Galerie HD", fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold)
                        }

                        // Share HD Button
                        OutlinedButton(
                            onClick = {
                                MedicalPhotoStorage.sharePhotoFileHd(
                                    context = context,
                                    file = file,
                                    title = editedTitle.ifBlank { attachment.title }
                                )
                            },
                            border = BorderStroke(1.dp, Color(0xFF60A5FA)),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Default.Share, contentDescription = "Partager", tint = Color(0xFF93C5FD), modifier = Modifier.size(15.dp))
                        }

                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Default.Close, contentDescription = "Fermer", tint = Color.White)
                        }
                    }
                }

                // Interactive Image Canvas (Pinch-to-Zoom OR Finger Annotation)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .background(Color(0xFF020617))
                        .padding(6.dp)
                        .onSizeChanged { canvasBoxSize = it },
                    contentAlignment = Alignment.Center
                ) {
                    if (previewBitmap != null) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(12.dp))
                                .pointerInput(isAnnotationMode) {
                                    if (!isAnnotationMode) {
                                        detectTransformGestures { _, pan, zoom, _ ->
                                            val newScale = (zoomScale * zoom).coerceIn(1f, 6f)
                                            zoomScale = newScale
                                            if (newScale > 1f) {
                                                panOffset += pan
                                            } else {
                                                panOffset = Offset.Zero
                                            }
                                        }
                                    } else {
                                        detectDragGestures(
                                            onDragStart = { startOffset ->
                                                currentStrokePoints.clear()
                                                val nx = (startOffset.x / canvasBoxSize.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                                                val ny = (startOffset.y / canvasBoxSize.height.coerceAtLeast(1)).coerceIn(0f, 1f)
                                                currentStrokePoints.add(nx to ny)
                                            },
                                            onDrag = { change, _ ->
                                                change.consume()
                                                val pos = change.position
                                                val nx = (pos.x / canvasBoxSize.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                                                val ny = (pos.y / canvasBoxSize.height.coerceAtLeast(1)).coerceIn(0f, 1f)
                                                currentStrokePoints.add(nx to ny)
                                            },
                                            onDragEnd = {
                                                if (currentStrokePoints.size >= 2) {
                                                    strokes.add(
                                                        NormalizedAnnotationStroke(
                                                            points = currentStrokePoints.toList(),
                                                            colorArgb = selectedPenColor.toArgb()
                                                        )
                                                    )
                                                }
                                                currentStrokePoints.clear()
                                            }
                                        )
                                    }
                                }
                        ) {
                            Image(
                                bitmap = previewBitmap.asImageBitmap(),
                                contentDescription = editedTitle,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .graphicsLayer(
                                        scaleX = zoomScale,
                                        scaleY = zoomScale,
                                        translationX = panOffset.x,
                                        translationY = panOffset.y
                                    ),
                                contentScale = ContentScale.Fit
                            )

                            // Overlay Vector Annotations
                            Canvas(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .graphicsLayer(
                                        scaleX = zoomScale,
                                        scaleY = zoomScale,
                                        translationX = panOffset.x,
                                        translationY = panOffset.y
                                    )
                            ) {
                                val w = size.width
                                val h = size.height
                                strokes.forEach { s ->
                                    if (s.points.size >= 2) {
                                        val path = Path().apply {
                                            moveTo(s.points.first().first * w, s.points.first().second * h)
                                            for (i in 1 until s.points.size) {
                                                lineTo(s.points[i].first * w, s.points[i].second * h)
                                            }
                                        }
                                        drawPath(
                                            path = path,
                                            color = Color(s.colorArgb),
                                            style = Stroke(width = 6f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                                        )
                                    }
                                }
                                if (currentStrokePoints.size >= 2) {
                                    val livePath = Path().apply {
                                        moveTo(currentStrokePoints.first().first * w, currentStrokePoints.first().second * h)
                                        for (i in 1 until currentStrokePoints.size) {
                                            lineTo(currentStrokePoints[i].first * w, currentStrokePoints[i].second * h)
                                        }
                                    }
                                    drawPath(
                                        path = livePath,
                                        color = selectedPenColor,
                                        style = Stroke(width = 6f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                                    )
                                }
                            }
                        }
                    } else {
                        Text("Image introuvable sur le stockage local.", color = Color(0xFF94A3B8), fontSize = 14.sp)
                    }

                    // Floating Zoom / Mode Quick Bar inside Viewport
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 6.dp)
                            .background(Color(0xDD0F172A), RoundedCornerShape(20.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isAnnotationMode) "🖊️ Mode Annotation" else "🔍 Mode Zoom",
                            color = Color(0xFF38BDF8),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.clickable { isAnnotationMode = !isAnnotationMode }
                        )
                        Text("•", color = Color.Gray)
                        Text(
                            text = "Zoom -",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.clickable {
                                zoomScale = (zoomScale - 0.5f).coerceAtLeast(1f)
                                if (zoomScale == 1f) panOffset = Offset.Zero
                            }
                        )
                        Text(
                            text = "100%",
                            color = Color(0xFFFBBF24),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.clickable {
                                zoomScale = 1f
                                panOffset = Offset.Zero
                            }
                        )
                        Text(
                            text = "Zoom +",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.clickable {
                                zoomScale = (zoomScale + 0.75f).coerceAtMost(6f)
                            }
                        )
                        Text("•", color = Color.Gray)
                        Text(
                            text = if (showEditControls) "Masquer Outils ▼" else "Outils Édition ▲",
                            color = Color(0xFFA7F3D0),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.clickable { showEditControls = !showEditControls }
                        )
                    }
                }

                // Studio Modification Controls Panel
                if (showEditControls) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 310.dp)
                            .background(Color(0xFF0F172A))
                            .verticalScroll(rememberScrollState())
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Row 1: Rotation, Flip & Annotation Toggle
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            FilterChip(
                                selected = false,
                                onClick = { rotationDegrees = (rotationDegrees - 90) % 360 },
                                label = { Text("↺ Pivoter -90°", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = Color.White) },
                                colors = FilterChipDefaults.filterChipColors(containerColor = Color(0xFF1E293B))
                            )
                            FilterChip(
                                selected = false,
                                onClick = { rotationDegrees = (rotationDegrees + 90) % 360 },
                                label = { Text("↻ Pivoter +90°", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = Color.White) },
                                colors = FilterChipDefaults.filterChipColors(containerColor = Color(0xFF1E293B))
                            )
                            FilterChip(
                                selected = flipHorizontal,
                                onClick = { flipHorizontal = !flipHorizontal },
                                label = { Text("⇄ Miroir", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = Color.White) },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = Color(0xFF1E293B),
                                    selectedContainerColor = Color(0xFF2563EB)
                                )
                            )
                            FilterChip(
                                selected = isAnnotationMode,
                                onClick = { isAnnotationMode = !isAnnotationMode },
                                label = {
                                    Text(
                                        if (isAnnotationMode) "🖊️ Annoter (Actif)" else "🖊️ Annoter / Entourer",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = Color(0xFF1E293B),
                                    selectedContainerColor = Color(0xFFDC2626)
                                )
                            )
                            FilterChip(
                                selected = false,
                                onClick = { replaceGalleryLauncher.launch("image/*") },
                                label = { Text("🔄 Remplacer Photo", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF93C5FD)) },
                                colors = FilterChipDefaults.filterChipColors(containerColor = Color(0xFF1E293B))
                            )
                        }

                        // Annotation Pen Color & Undo Row (visible when annotating or when strokes exist)
                        if (isAnnotationMode || strokes.isNotEmpty()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Couleur trait :", color = Color(0xFFCBD5E1), fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                                listOf(
                                    Color(0xFFEF4444) to "Rouge",
                                    Color(0xFFFACC15) to "Jaune",
                                    Color(0xFF38BDF8) to "Bleu",
                                    Color(0xFF22C55E) to "Vert"
                                ).forEach { (col, name) ->
                                    Surface(
                                        modifier = Modifier
                                            .clickable { selectedPenColor = col; isAnnotationMode = true },
                                        color = col.copy(alpha = if (selectedPenColor == col) 1f else 0.35f),
                                        border = BorderStroke(if (selectedPenColor == col) 2.dp else 0.dp, Color.White),
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = name,
                                            color = Color.Black,
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                                Spacer(Modifier.weight(1f))
                                if (strokes.isNotEmpty()) {
                                    TextButton(onClick = { strokes.removeLastOrNull() }) {
                                        Text("↩️ Annuler", color = Color(0xFFFCA5A5), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                    TextButton(onClick = { strokes.clear() }) {
                                        Text("🧹 Effacer", color = Color(0xFFFCA5A5), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        // Row 2: Medical Readability Filters (ECG Contrast, B&W Scan, Brighten, Negative)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            MedicalPhotoFilterMode.entries.forEach { mode ->
                                val selected = selectedFilter == mode
                                FilterChip(
                                    selected = selected,
                                    onClick = { selectedFilter = mode },
                                    label = {
                                        Text(
                                            mode.label,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (selected) Color.White else Color(0xFFCBD5E1)
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        containerColor = Color(0xFF1E293B),
                                        selectedContainerColor = Color(0xFF0284C7)
                                    )
                                )
                            }
                        }

                        // Row 3: Editable Title & Category Selector
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = editedTitle,
                                onValueChange = { editedTitle = it },
                                label = { Text("Modifier le titre / légende de la photo", fontSize = 11.5.sp) },
                                singleLine = true,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    focusedBorderColor = Color(0xFF2DD4BF),
                                    unfocusedBorderColor = Color(0xFF475569),
                                    focusedLabelColor = Color(0xFF2DD4BF),
                                    unfocusedLabelColor = Color(0xFF94A3B8),
                                    cursorColor = Color(0xFF2DD4BF)
                                )
                            )
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Rubrique :", color = Color(0xFF94A3B8), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            listOf(
                                MedicalPhotoStorage.CATEGORY_ECG_PHOTO to "⚡ ECG 12 Dérivations",
                                MedicalPhotoStorage.CATEGORY_LAB_PHOTO to "🧪 Biologie",
                                MedicalPhotoStorage.CATEGORY_ECHO_PHOTO to "🫀 Écho",
                                MedicalPhotoStorage.CATEGORY_DOC_PHOTO to "📄 Document / Ordonnance"
                            ).forEach { (catCode, catLabel) ->
                                val isSel = editedCategory.startsWith(catCode, ignoreCase = true)
                                FilterChip(
                                    selected = isSel,
                                    onClick = { editedCategory = catCode },
                                    label = {
                                        Text(
                                            catLabel,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSel) Color.White else Color(0xFFCBD5E1)
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        containerColor = Color(0xFF1E293B),
                                        selectedContainerColor = Color(0xFF4F46E5)
                                    )
                                )
                            }
                        }

                        HorizontalDivider(color = Color(0xFF334155))

                        // Row 4: Save Modifications, Analyze with Gemini Local, Delete
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    val src = baseBitmap
                                    if (src != null) {
                                        val hasPixelChanges = rotationDegrees % 360 != 0 ||
                                            flipHorizontal ||
                                            selectedFilter != MedicalPhotoFilterMode.ORIGINAL ||
                                            strokes.isNotEmpty()
                                        if (hasPixelChanges) {
                                            val finalBmp = MedicalPhotoStorage.applyTransformationsToBitmap(
                                                source = src,
                                                rotationDegrees = rotationDegrees,
                                                flipHorizontal = flipHorizontal,
                                                filterMode = selectedFilter,
                                                strokes = strokes.toList()
                                            )
                                            MedicalPhotoStorage.saveBitmapToInternalFile(finalBmp, file)
                                            rotationDegrees = 0
                                            flipHorizontal = false
                                            selectedFilter = MedicalPhotoFilterMode.ORIGINAL
                                            strokes.clear()
                                        }
                                    }
                                    val updatedAtt = attachment.copy(
                                        title = editedTitle.trim().ifBlank { attachment.title },
                                        category = editedCategory,
                                        dataUrl = null // Re-encoded fresh in HD on next Windows sync
                                    )
                                    onSaveModifiedAttachment(updatedAtt)
                                    Toast.makeText(context, "✅ Modifications enregistrées en haute résolution !", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier.weight(1.3f),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A)),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Enregistrer Modifs HD", fontWeight = FontWeight.ExtraBold, fontSize = 12.sp, maxLines = 1)
                            }

                            if (onAnalyzePhotoWithGemini != null && file.exists()) {
                                Button(
                                    onClick = {
                                        // Save any pending visual filter/rotation first so Gemini gets the enhanced image!
                                        val src = baseBitmap
                                        if (src != null && (rotationDegrees % 360 != 0 || flipHorizontal || selectedFilter != MedicalPhotoFilterMode.ORIGINAL)) {
                                            val finalBmp = MedicalPhotoStorage.applyTransformationsToBitmap(
                                                source = src,
                                                rotationDegrees = rotationDegrees,
                                                flipHorizontal = flipHorizontal,
                                                filterMode = selectedFilter,
                                                strokes = strokes.toList()
                                            )
                                            MedicalPhotoStorage.saveBitmapToInternalFile(finalBmp, file)
                                        }
                                        onDismiss()
                                        onAnalyzePhotoWithGemini(file)
                                    },
                                    modifier = Modifier.weight(1.1f),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7C3AED)),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("IA Gemini", fontWeight = FontWeight.ExtraBold, fontSize = 12.sp, maxLines = 1)
                                }
                            }

                            OutlinedButton(
                                onClick = { onDeleteAttachment(attachment.id) },
                                border = BorderStroke(1.dp, Color(0xFFEF4444)),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = "Supprimer", tint = Color(0xFFEF4444), modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}
