package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.R
import com.example.data.MemoryItem
import com.example.ui.components.FloatingHeartsAndPetalsOverlay
import com.example.ui.components.GlassPillButton
import com.example.ui.components.GlowingGoldButton
import com.example.ui.theme.AppPalette
import com.example.ui.theme.DancingScript
import com.example.ui.theme.PlayfairDisplay
import com.example.ui.theme.PolaroidInk
import com.example.ui.theme.PolaroidPaper
import java.io.File

@Composable
fun MemoriesScreen(
    memories: List<MemoryItem>,
    selectedMemoryId: String?,
    onSelectMemory: (String?) -> Unit,
    onAddPhoto: (uri: Uri, caption: String, dateLabel: String) -> Unit,
    onUpdateMemory: (id: String, caption: String, dateLabel: String) -> Unit,
    onDeleteMemory: (id: String) -> Unit,
    onContinue: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = AppPalette
    var pendingUri by remember { mutableStateOf<Uri?>(null) }
    var newCaption by remember { mutableStateOf("") }
    var newDate by remember { mutableStateOf("") }

    // Zero-permission Android Photo Picker
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            pendingUri = uri
            newCaption = ""
            newDate = ""
        }
    }

    val launchPicker = {
        photoPickerLauncher.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
    }

    Box(modifier = modifier.fillMaxSize()) {
        FloatingHeartsAndPetalsOverlay(includePetals = false, includeHearts = true, densityCount = 16)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
                .align(Alignment.Center)
                .navigationBarsPadding()
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.height(70.dp))

            Text(
                text = stringResource(R.string.memories_title),
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontFamily = PlayfairDisplay,
                    fontSize = 31.sp,
                ),
                color = palette.cream,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.memories_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = palette.creamMuted.copy(alpha = 0.82f),
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(14.dp))

            // Responsive Polaroid Grid (adapts naturally from phones to tablets)
            if (memories.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = palette.wineSurface.copy(alpha = 0.6f),
                        border = BorderStroke(1.dp, palette.softGold.copy(alpha = 0.25f)),
                        modifier = Modifier.padding(24.dp),
                    ) {
                        Column(
                            modifier = Modifier.padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.FavoriteBorder,
                                contentDescription = null,
                                tint = palette.blushPink,
                                modifier = Modifier.size(40.dp),
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "Add your favorite photos together to create a Polaroid keepsake wall.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.cream,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 156.dp),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(top = 12.dp, bottom = 16.dp, start = 6.dp, end = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(22.dp),
                ) {
                    items(memories, key = { it.id }) { item ->
                        AnimatedVisibility(
                            visible = true,
                            enter = fadeIn(tween(420)) + scaleIn(spring(dampingRatio = 0.72f), initialScale = 0.9f),
                        ) {
                            PolaroidCard(
                                item = item,
                                onClick = { onSelectMemory(item.id) },
                            )
                        }
                    }
                    // Dashed-feel Add Polaroid card right inside the wall
                    item(key = "add_polaroid_slot") {
                        AddPolaroidTile(onClick = launchPicker)
                    }
                }
            }

            // Bottom Actions
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(top = 8.dp, bottom = 18.dp),
            ) {
                GlassPillButton(
                    text = stringResource(R.string.memories_add),
                    leadingIcon = Icons.Rounded.AddPhotoAlternate,
                    onClick = launchPicker,
                    testTag = "add_photo_button",
                )
                GlowingGoldButton(
                    text = "Read Letter",
                    leadingIcon = Icons.AutoMirrored.Rounded.ArrowForward,
                    onClick = onContinue,
                    testTag = "memories_continue_button",
                )
            }
        }
    }

    // Dialog after picking a photo to enter caption & date
    if (pendingUri != null) {
        val uriToSave = pendingUri!!
        AlertDialog(
            onDismissRequest = { pendingUri = null },
            containerColor = palette.wineSurface,
            titleContentColor = palette.cream,
            title = {
                Text(
                    text = "Frame This Memory",
                    style = MaterialTheme.typography.headlineMedium.copy(fontFamily = PlayfairDisplay),
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    AsyncImage(
                        model = uriToSave,
                        contentDescription = "Selected photo preview",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(4f / 3f)
                            .clip(RoundedCornerShape(14.dp)),
                    )
                    OutlinedTextField(
                        value = newCaption,
                        onValueChange = { newCaption = it },
                        label = { Text("Caption") },
                        placeholder = { Text("e.g., Best coffee date ever") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = palette.softGold,
                            unfocusedBorderColor = palette.lavender.copy(alpha = 0.45f),
                            focusedLabelColor = palette.softGold,
                            unfocusedLabelColor = palette.creamMuted,
                            focusedTextColor = palette.cream,
                            unfocusedTextColor = palette.cream,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("new_memory_caption_input"),
                    )
                    OutlinedTextField(
                        value = newDate,
                        onValueChange = { newDate = it },
                        label = { Text("Date or Moment") },
                        placeholder = { Text("e.g., December 2026") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = palette.softGold,
                            unfocusedBorderColor = palette.lavender.copy(alpha = 0.45f),
                            focusedLabelColor = palette.softGold,
                            unfocusedLabelColor = palette.creamMuted,
                            focusedTextColor = palette.cream,
                            unfocusedTextColor = palette.cream,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("new_memory_date_input"),
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onAddPhoto(uriToSave, newCaption, newDate)
                        pendingUri = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.softGold,
                        contentColor = palette.deepWine,
                    ),
                    modifier = Modifier.testTag("save_new_memory_button"),
                ) {
                    Text("Save Polaroid")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingUri = null }) {
                    Text("Cancel", color = palette.creamMuted)
                }
            },
        )
    }

    // Lightbox modal to inspect, edit caption/date, or delete a memory
    val selectedMemory = memories.firstOrNull { it.id == selectedMemoryId }
    if (selectedMemory != null) {
        MemoryLightboxDialog(
            item = selectedMemory,
            onDismiss = { onSelectMemory(null) },
            onSave = { caption, dateLabel ->
                onUpdateMemory(selectedMemory.id, caption, dateLabel)
                onSelectMemory(null)
            },
            onDelete = { onDeleteMemory(selectedMemory.id) },
        )
    }
}

@Composable
private fun PolaroidCard(
    item: MemoryItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = AppPalette
    Box(
        modifier = modifier
            .rotate(item.rotationDeg)
            .padding(top = 8.dp),
        contentAlignment = Alignment.TopCenter,
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 10.dp,
                    shape = RoundedCornerShape(6.dp),
                    ambientColor = Color.Black.copy(alpha = 0.5f),
                    spotColor = palette.deepWine.copy(alpha = 0.65f),
                )
                .clip(RoundedCornerShape(6.dp))
                .clickable(onClick = onClick)
                .testTag("polaroid_card_${item.id}"),
            color = PolaroidPaper,
            shape = RoundedCornerShape(6.dp),
        ) {
            Column(
                modifier = Modifier.padding(start = 10.dp, end = 10.dp, top = 10.dp, bottom = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                MemoryPhotoImage(
                    item = item,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(3.dp)),
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = item.caption,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = DancingScript,
                        fontSize = 18.sp,
                        lineHeight = 21.sp,
                    ),
                    color = PolaroidInk,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = item.dateLabel.uppercase(),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = 10.sp,
                        letterSpacing = 1.2.sp,
                    ),
                    color = PolaroidInk.copy(alpha = 0.58f),
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                )
            }
        }

        // Translucent champagne washi tape accent at the top edge
        Box(
            modifier = Modifier
                .offset(y = (-6).dp)
                .width(54.dp)
                .height(16.dp)
                .rotate(-2f)
                .background(
                    palette.softGold.copy(alpha = 0.45f),
                    shape = RoundedCornerShape(2.dp),
                )
        )
    }
}

@Composable
private fun AddPolaroidTile(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = AppPalette
    Box(modifier = modifier.padding(top = 8.dp)) {
        Surface(
            onClick = onClick,
            shape = RoundedCornerShape(8.dp),
            color = palette.wineSurface.copy(alpha = 0.48f),
            border = BorderStroke(1.5.dp, palette.softGold.copy(alpha = 0.42f)),
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(0.84f)
                .testTag("add_polaroid_tile"),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.AddPhotoAlternate,
                    contentDescription = stringResource(R.string.cd_add_photo),
                    tint = palette.softGold,
                    modifier = Modifier.size(34.dp),
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Add a photo",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = DancingScript,
                        fontSize = 22.sp,
                    ),
                    color = palette.cream,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "From your gallery",
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp),
                    color = palette.creamMuted.copy(alpha = 0.72f),
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun MemoryPhotoImage(
    item: MemoryItem,
    modifier: Modifier = Modifier,
) {
    val drawableRes = when (item.bundledKey) {
        "sunset" -> R.drawable.img_memory_sunset
        "sparklers" -> R.drawable.img_memory_sparklers
        "flowers" -> R.drawable.img_memory_flowers
        else -> null
    }
    val model: Any? = when {
        item.localPath != null -> File(item.localPath)
        drawableRes != null -> drawableRes
        else -> R.drawable.img_memory_flowers
    }
    val previewPainter = if (LocalInspectionMode.current && drawableRes != null) {
        painterResource(drawableRes)
    } else null

    AsyncImage(
        model = model,
        contentDescription = item.caption,
        placeholder = previewPainter,
        error = previewPainter,
        contentScale = ContentScale.Crop,
        modifier = modifier,
    )
}

@Composable
private fun MemoryLightboxDialog(
    item: MemoryItem,
    onDismiss: () -> Unit,
    onSave: (caption: String, dateLabel: String) -> Unit,
    onDelete: () -> Unit,
) {
    val palette = AppPalette
    var caption by remember(item.id) { mutableStateOf(item.caption) }
    var dateLabel by remember(item.id) { mutableStateOf(item.dateLabel) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = PolaroidPaper,
            shadowElevation = 20.dp,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp)
                .padding(horizontal = 24.dp),
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.testTag("delete_memory_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Delete memory",
                            tint = Color(0xFFA0324F),
                        )
                    }
                    Text(
                        text = "Memory",
                        style = MaterialTheme.typography.titleLarge.copy(fontSize = 22.sp),
                        color = PolaroidInk,
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close memory",
                            tint = PolaroidInk,
                        )
                    }
                }
                MemoryPhotoImage(
                    item = item,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(8.dp)),
                )
                Spacer(modifier = Modifier.height(14.dp))
                OutlinedTextField(
                    value = caption,
                    onValueChange = { caption = it },
                    label = { Text("Caption") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = palette.wineMid,
                        unfocusedBorderColor = PolaroidInk.copy(alpha = 0.25f),
                        focusedLabelColor = palette.wineMid,
                        unfocusedLabelColor = PolaroidInk.copy(alpha = 0.65f),
                        focusedTextColor = PolaroidInk,
                        unfocusedTextColor = PolaroidInk,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = dateLabel,
                    onValueChange = { dateLabel = it },
                    label = { Text("Date / Label") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = palette.wineMid,
                        unfocusedBorderColor = PolaroidInk.copy(alpha = 0.25f),
                        focusedLabelColor = palette.wineMid,
                        unfocusedLabelColor = PolaroidInk.copy(alpha = 0.65f),
                        focusedTextColor = PolaroidInk,
                        unfocusedTextColor = PolaroidInk,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = { onSave(caption, dateLabel) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.wineMid,
                        contentColor = palette.cream,
                    ),
                    shape = RoundedCornerShape(999.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                ) {
                    Text("Save Caption")
                }
            }
        }
    }
}
