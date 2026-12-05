package com.ayush.birthdaysurprise.ui.screens

import android.content.Context
import android.graphics.BitmapFactory
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.zIndex
import com.ayush.birthdaysurprise.model.MemoryPhoto
import com.ayush.birthdaysurprise.ui.theme.RosePalette
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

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
    var maxZ by remember { mutableFloatStateOf(photos.size + 10f) }

    val offsets = remember(photos) {
        mutableStateMapOf<Int, Offset>().apply {
            photos.forEachIndexed { idx, p ->
                val ox = ((idx % 3) - 1) * 10f
                val oy = ((idx % 4) - 1.5f) * 8f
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

    fun scatterAll() {
        photos.forEachIndexed { idx, photo ->
            val angle = (idx.toFloat() / photos.size) * 2.0 * PI - PI / 2.0
            val ring = if (idx % 2 == 0) 1f else 0.6f
            val sx = (cos(angle) * 220f * ring).toFloat()
            val sy = (sin(angle) * 240f * ring).toFloat()
            offsets[photo.id] = Offset(sx, sy)
        }
        offsets[INTRO_NOTE_ID] = Offset(-190f, -260f)
        onPhotoSwiped()
    }

    fun restackAll() {
        photos.forEachIndexed { idx, p ->
            offsets[p.id] = Offset(((idx % 3) - 1) * 10f, ((idx % 4) - 1.5f) * 8f)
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
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "Our Sweetest Moments",
                style = MaterialTheme.typography.headlineMedium,
                color = RosePalette.BerryPrimary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Pull & place every Polaroid anywhere on your screen",
                style = MaterialTheme.typography.bodyMedium,
                color = RosePalette.InkMuted,
                textAlign = TextAlign.Center
            )
        }

        // Full-Screen Free-Drag Polaroid Collage Table
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentAlignment = Alignment.Center
        ) {
            photos.forEach { photo ->
                val currentOffset = offsets[photo.id] ?: Offset.Zero
                val z = zOrders[photo.id] ?: 1f

                PolaroidFrameCard(
                    photo = photo,
                    modifier = Modifier
                        .zIndex(z)
                        .width(256.dp)
                        .offset {
                            IntOffset(currentOffset.x.roundToInt(), currentOffset.y.roundToInt())
                        }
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
                shape = RoundedCornerShape(20.dp),
                color = RosePalette.CreamPaper,
                border = BorderStroke(1.5.dp, RosePalette.AntiqueGold.copy(alpha = 0.65f)),
                shadowElevation = 10.dp,
                modifier = Modifier
                    .zIndex(introZ)
                    .width(264.dp)
                    .height(332.dp)
                    .offset {
                        IntOffset(introOffset.x.roundToInt(), introOffset.y.roundToInt())
                    }
                    .rotate(-1.4f)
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
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .background(Color(0xFFFCE7F3), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.OpenWith,
                            contentDescription = null,
                            tint = RosePalette.BerryPrimary
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Drag the pictures",
                            style = MaterialTheme.typography.headlineMedium.copy(fontStyle = FontStyle.Italic),
                            color = RosePalette.BerryPrimary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Move this note aside, then pull each memory underneath and place them anywhere on your screen.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = RosePalette.InkMuted,
                            textAlign = TextAlign.Center
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Favorite,
                            contentDescription = null,
                            tint = RosePalette.BerryPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Grab & place anywhere",
                            style = MaterialTheme.typography.labelMedium,
                            color = RosePalette.AntiqueGold
                        )
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { scatterAll() },
                    border = BorderStroke(1.dp, RosePalette.AntiqueGold.copy(alpha = 0.6f)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = RosePalette.AntiqueGold,
                        modifier = Modifier.padding(end = 6.dp)
                    )
                    Text("Scatter All", color = RosePalette.InkPrimary)
                }
                OutlinedButton(
                    onClick = { restackAll() },
                    border = BorderStroke(1.dp, RosePalette.HairlineRose),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Replay,
                        contentDescription = null,
                        tint = RosePalette.InkMuted,
                        modifier = Modifier.padding(end = 6.dp)
                    )
                    Text("Restack", color = RosePalette.InkMuted)
                }
            }

            Button(
                onClick = onContinue,
                colors = ButtonDefaults.buttonColors(containerColor = RosePalette.BerryPrimary),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                Text("Continue to love letter", style = MaterialTheme.typography.labelLarge)
            }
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
                PolaroidFrameCard(photo = photo, modifier = Modifier.fillMaxWidth())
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
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val bitmap by rememberAssetImageBitmap(context = context, assetPath = photo.assetPath)

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = RosePalette.CreamPaper,
        border = BorderStroke(1.dp, RosePalette.HairlineRose),
        shadowElevation = 8.dp,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(0.88f)
                    .clip(RoundedCornerShape(10.dp))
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
                        style = MaterialTheme.typography.bodyMedium,
                        color = RosePalette.InkMuted,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = photo.caption,
                style = MaterialTheme.typography.headlineSmall.copy(fontStyle = FontStyle.Italic),
                color = RosePalette.BerryPrimary,
                textAlign = TextAlign.Center
            )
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
