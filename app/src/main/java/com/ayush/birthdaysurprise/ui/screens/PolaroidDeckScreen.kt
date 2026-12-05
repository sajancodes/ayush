package com.ayush.birthdaysurprise.ui.screens

import android.content.Context
import android.graphics.BitmapFactory
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.OpenWith
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material.icons.rounded.ZoomOut
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.zIndex
import com.ayush.birthdaysurprise.model.MemoryPhoto
import com.ayush.birthdaysurprise.ui.theme.RosePalette
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.ceil
import kotlin.math.roundToInt

private const val INTRO_NOTE_ID = -1

@Composable
fun PolaroidDeckScreen(
    photos: List<MemoryPhoto>,
    onPhotoSwiped: () -> Unit,
    onContinue: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (photos.isEmpty()) return

    var zoomedPhoto by remember { mutableStateOf<MemoryPhoto?>(null) }
    var boardScale by remember { mutableFloatStateOf(0.92f) }
    val animatedScale by animateFloatAsState(targetValue = boardScale, label = "boardScale")
    var maxZ by remember { mutableFloatStateOf(photos.size + 10f) }

    val offsets = remember(photos) {
        mutableStateMapOf<Int, Offset>().apply {
            photos.forEachIndexed { idx, p ->
                val ox = ((idx % 3) - 1) * 8f
                val oy = ((idx % 4) - 1.5f) * 6f
                put(p.id, Offset(ox, oy))
            }
            put(INTRO_NOTE_ID, Offset.Zero)
        }
    }

    val zOrders = remember(photos) {
        mutableStateMapOf<Int, Float>().apply {
            photos.forEachIndexed { idx, p ->
                put(p.id, (photos.size - idx).toFloat())
            }
            put(INTRO_NOTE_ID, photos.size + 8f)
        }
    }

    fun bringToFront(id: Int) {
        maxZ += 1f
        zOrders[id] = maxZ
    }

    fun restackAll() {
        photos.forEachIndexed { idx, p ->
            offsets[p.id] = Offset(((idx % 3) - 1) * 8f, ((idx % 4) - 1.5f) * 6f)
            zOrders[p.id] = (photos.size - idx).toFloat()
        }
        maxZ += 12f
        offsets[INTRO_NOTE_ID] = Offset.Zero
        zOrders[INTRO_NOTE_ID] = maxZ
        onPhotoSwiped()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 10.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "Our Sweetest Moments",
                style = MaterialTheme.typography.headlineSmall,
                color = RosePalette.BerryPrimary,
                textAlign = TextAlign.Center
            )
            Text(
                text = "Drag & arrange every photo anywhere on your screen",
                style = MaterialTheme.typography.labelMedium,
                color = RosePalette.InkMuted,
                textAlign = TextAlign.Center
            )
        }

        // Spacious Zoomed-Out Free-Drag Polaroid Table for Mobile Screens
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentAlignment = Alignment.Center
        ) {
            val density = LocalDensity.current
            val boardWidthPx = with(density) { maxWidth.toPx() }
            val boardHeightPx = with(density) { maxHeight.toPx() }

            fun scatterToFit() {
                val halfW = (boardWidthPx / 2f - 140f).coerceAtLeast(110f)
                val halfH = (boardHeightPx / 2f - 165f).coerceAtLeast(140f)
                val cols = 3
                val rows = ceil(photos.size / cols.toFloat()).toInt().coerceAtLeast(1)

                photos.forEachIndexed { idx, photo ->
                    val col = idx % cols
                    val row = idx / cols
                    val nx = col.toFloat() / (cols - 1) - 0.5f
                    val ny = if (rows > 1) row.toFloat() / (rows - 1) - 0.5f else 0f
                    val jx = ((idx * 17) % 21) - 10f
                    val jy = ((idx * 23) % 21) - 10f
                    offsets[photo.id] = Offset(nx * halfW * 1.85f + jx, ny * halfH * 1.72f + jy)
                }
                offsets[INTRO_NOTE_ID] = Offset(-halfW * 0.85f, -halfH * 0.85f)
                onPhotoSwiped()
            }

            photos.forEach { photo ->
                val currentOffset = offsets[photo.id] ?: Offset.Zero
                val z = zOrders[photo.id] ?: 1f

                PolaroidFrameCard(
                    photo = photo,
                    compact = true,
                    modifier = Modifier
                        .zIndex(z)
                        .width(134.dp)
                        .offset {
                            IntOffset(currentOffset.x.roundToInt(), currentOffset.y.roundToInt())
                        }
                        .scale(animatedScale)
                        .rotate(photo.tiltDegrees)
                        .pointerInput(photo.id) {
                            detectDragGestures(
                                onDragStart = {
                                    bringToFront(photo.id)
                                    onPhotoSwiped()
                                },
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    val prev = offsets[photo.id] ?: Offset.Zero
                                    offsets[photo.id] = prev + dragAmount
                                }
                            )
                        }
                        .clickable {
                            bringToFront(photo.id)
                            zoomedPhoto = photo
                        }
                )
            }

            // First Front Note Card ON TOP before the pictures: "Drag the pictures"
            val introOffset = offsets[INTRO_NOTE_ID] ?: Offset.Zero
            val introZ = zOrders[INTRO_NOTE_ID] ?: (photos.size + 8f)
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = RosePalette.CreamPaper,
                border = BorderStroke(1.5.dp, RosePalette.AntiqueGold.copy(alpha = 0.65f)),
                shadowElevation = 8.dp,
                modifier = Modifier
                    .zIndex(introZ)
                    .width(140.dp)
                    .height(178.dp)
                    .offset {
                        IntOffset(introOffset.x.roundToInt(), introOffset.y.roundToInt())
                    }
                    .scale(animatedScale)
                    .rotate(-1.6f)
                    .pointerInput(INTRO_NOTE_ID) {
                        detectDragGestures(
                            onDragStart = {
                                bringToFront(INTRO_NOTE_ID)
                                onPhotoSwiped()
                            },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                val prev = offsets[INTRO_NOTE_ID] ?: Offset.Zero
                                offsets[INTRO_NOTE_ID] = prev + dragAmount
                            }
                        )
                    }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .background(Color(0xFFFCE7F3), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.OpenWith,
                            contentDescription = null,
                            tint = RosePalette.BerryPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Drag the pictures",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontStyle = FontStyle.Italic,
                                fontSize = 17.sp,
                                lineHeight = 20.sp
                            ),
                            color = RosePalette.BerryPrimary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Move this note aside & place every photo anywhere.",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, lineHeight = 13.sp),
                            color = RosePalette.InkMuted,
                            textAlign = TextAlign.Center
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Favorite,
                            contentDescription = null,
                            tint = RosePalette.BerryPrimary,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = "Grab & drag",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = RosePalette.AntiqueGold
                        )
                    }
                }
            }

            // Scatter / Restack / Zoom controls pinned above dragged cards
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .zIndex(9999f)
                    .fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = { scatterToFit() },
                        border = BorderStroke(1.dp, RosePalette.AntiqueGold.copy(alpha = 0.6f)),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = RosePalette.AntiqueGold,
                            modifier = Modifier
                                .size(16.dp)
                                .padding(end = 4.dp)
                        )
                        Text("Scatter", style = MaterialTheme.typography.labelMedium, color = RosePalette.InkPrimary)
                    }
                    OutlinedButton(
                        onClick = { restackAll() },
                        border = BorderStroke(1.dp, RosePalette.HairlineRose),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Replay,
                            contentDescription = null,
                            tint = RosePalette.InkMuted,
                            modifier = Modifier
                                .size(16.dp)
                                .padding(end = 4.dp)
                        )
                        Text("Restack", style = MaterialTheme.typography.labelMedium, color = RosePalette.InkMuted)
                    }
                    Surface(
                        onClick = { boardScale = (boardScale - 0.14f).coerceAtLeast(0.65f) },
                        shape = RoundedCornerShape(12.dp),
                        color = RosePalette.CreamPaper.copy(alpha = 0.92f),
                        border = BorderStroke(1.dp, RosePalette.HairlineRose),
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.ZoomOut,
                                contentDescription = "Zoom out photos",
                                tint = RosePalette.InkMuted,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Surface(
                        onClick = { boardScale = (boardScale + 0.14f).coerceAtMost(1.2f) },
                        shape = RoundedCornerShape(12.dp),
                        color = RosePalette.CreamPaper.copy(alpha = 0.92f),
                        border = BorderStroke(1.dp, RosePalette.HairlineRose),
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.ZoomIn,
                                contentDescription = "Zoom in photos",
                                tint = RosePalette.InkMuted,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        Button(
            onClick = onContinue,
            colors = ButtonDefaults.buttonColors(containerColor = RosePalette.BerryPrimary),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 4.dp)
                .height(48.dp)
        ) {
            Text("Continue to love letter", style = MaterialTheme.typography.labelLarge)
        }
    }

    zoomedPhoto?.let { photo ->
        Dialog(
            onDismissRequest = { zoomedPhoto = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xD9200C18))
                    .clickable { zoomedPhoto = null }
                    .padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                PolaroidFrameCard(photo = photo, compact = false, modifier = Modifier.fillMaxWidth())
                IconButton(
                    onClick = { zoomedPhoto = null },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 16.dp)
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close photo", tint = Color.White)
                }
            }
        }
    }
}

@Composable
fun PolaroidFrameCard(
    photo: MemoryPhoto,
    compact: Boolean = false,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val bitmap by rememberAssetImageBitmap(context = context, assetPath = photo.assetPath)

    Surface(
        shape = RoundedCornerShape(if (compact) 12.dp else 18.dp),
        color = RosePalette.CreamPaper,
        border = BorderStroke(1.dp, RosePalette.HairlineRose),
        shadowElevation = if (compact) 6.dp else 8.dp,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(if (compact) 6.dp else 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(0.92f)
                    .clip(RoundedCornerShape(if (compact) 8.dp else 10.dp))
                    .background(Color(0xFFFCE7F3)),
                contentAlignment = Alignment.Center
            ) {
                val loaded = bitmap
                if (loaded != null) {
                    Image(
                        bitmap = loaded,
                        contentDescription = photo.caption,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Text(
                        text = photo.caption,
                        style = MaterialTheme.typography.labelSmall,
                        color = RosePalette.InkMuted,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(8.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(if (compact) 5.dp else 12.dp))

            Text(
                text = photo.caption,
                style = if (compact) {
                    MaterialTheme.typography.labelMedium.copy(
                        fontStyle = FontStyle.Italic,
                        fontSize = 11.sp
                    )
                } else {
                    MaterialTheme.typography.headlineSmall.copy(fontStyle = FontStyle.Italic)
                },
                color = RosePalette.BerryPrimary,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!compact) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = photo.subCaption,
                    style = MaterialTheme.typography.labelMedium,
                    color = RosePalette.InkMuted,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun rememberAssetImageBitmap(context: Context, assetPath: String) = produceState<ImageBitmap?>(
    initialValue = null,
    key1 = assetPath
) {
    value = withContext(Dispatchers.IO) {
        runCatching {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.assets.open(assetPath).use { BitmapFactory.decodeStream(it, null, bounds) }

            val maxDim = 1080
            var sampleSize = 1
            while (bounds.outWidth / sampleSize > maxDim || bounds.outHeight / sampleSize > maxDim) {
                sampleSize *= 2
            }

            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            context.assets.open(assetPath).use {
                BitmapFactory.decodeStream(it, null, decodeOpts)?.asImageBitmap()
            }
        }.getOrNull()
    }
}
