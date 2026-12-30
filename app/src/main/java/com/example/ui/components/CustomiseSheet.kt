package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.BirthdayConfig
import com.example.ui.theme.AllRomanticPalettes
import com.example.ui.theme.AppPalette
import com.example.ui.theme.PlayfairDisplay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomiseSheet(
    config: BirthdayConfig,
    onDismiss: () -> Unit,
    onPreviewPalette: (String) -> Unit,
    onSave: (
        recipientName: String,
        senderSignOff: String,
        greetingNote: String,
        paletteId: String,
        letterBody: String,
        balloonMessages: List<String>,
    ) -> Unit,
) {
    val palette = AppPalette
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var name by remember(config.recipientName) { mutableStateOf(config.recipientName) }
    var signOff by remember(config.senderSignOff) { mutableStateOf(config.senderSignOff) }
    var greeting by remember(config.greetingNote) { mutableStateOf(config.greetingNote) }
    var selectedPalette by remember(config.paletteId) { mutableStateOf(config.paletteId) }
    var letterBody by remember(config.letterBody) { mutableStateOf(config.letterBody) }
    val balloons = remember(config.balloonMessages) {
        mutableStateListOf<String>().apply {
            addAll(List(6) { i -> config.balloonMessages.getOrElse(i) { BirthdayConfig.defaultBalloonMessages[i] } })
        }
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = palette.softGold,
        unfocusedBorderColor = palette.lavender.copy(alpha = 0.35f),
        focusedLabelColor = palette.softGold,
        unfocusedLabelColor = palette.creamMuted,
        focusedTextColor = palette.cream,
        unfocusedTextColor = palette.cream,
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.wineSurface,
        contentColor = palette.cream,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.customise_title),
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFamily = PlayfairDisplay,
                        fontSize = 24.sp,
                    ),
                    color = palette.cream,
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_customise_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close personalise panel",
                        tint = palette.creamMuted,
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // Theme Color Palette Picker
                Text(
                    text = "Colour Theme",
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.softGold,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    AllRomanticPalettes.forEach { option ->
                        val isSelected = selectedPalette == option.id
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable {
                                    selectedPalette = option.id
                                    onPreviewPalette(option.id)
                                }
                                .testTag("palette_${option.id}"),
                            shape = RoundedCornerShape(16.dp),
                            color = option.deepWine,
                            border = BorderStroke(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) palette.softGold else palette.cream.copy(alpha = 0.2f),
                            ),
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .size(14.dp)
                                            .clip(CircleShape)
                                            .background(option.rosePink)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(14.dp)
                                            .clip(CircleShape)
                                            .background(option.lavender)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(14.dp)
                                            .clip(CircleShape)
                                            .background(option.softGold)
                                    )
                                }
                                Text(
                                    text = option.label.split(" ").first(),
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontSize = 11.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    ),
                                    color = option.cream,
                                    maxLines = 1,
                                )
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = "Selected theme",
                                        tint = option.softGold,
                                        modifier = Modifier.size(14.dp),
                                    )
                                } else {
                                    Spacer(modifier = Modifier.height(14.dp))
                                }
                            }
                        }
                    }
                }

                // Recipient & Sign-Off
                Text(
                    text = "Details",
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.softGold,
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Recipient Name") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("customise_name_input"),
                )
                OutlinedTextField(
                    value = signOff,
                    onValueChange = { signOff = it },
                    label = { Text("Your Sign-Off") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("customise_signoff_input"),
                )
                OutlinedTextField(
                    value = greeting,
                    onValueChange = { greeting = it },
                    label = { Text("Announcement Greeting") },
                    minLines = 3,
                    maxLines = 5,
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("customise_greeting_input"),
                )

                // Letter Editor
                Text(
                    text = "Birthday Letter",
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.softGold,
                )
                OutlinedTextField(
                    value = letterBody,
                    onValueChange = { letterBody = it },
                    label = { Text("Letter Message") },
                    minLines = 5,
                    maxLines = 9,
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("customise_letter_input"),
                )

                // Balloon Notes Editor
                Text(
                    text = "Balloon Surprise Notes",
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.softGold,
                )
                for (i in 0 until 6) {
                    OutlinedTextField(
                        value = balloons[i],
                        onValueChange = { balloons[i] = it },
                        label = { Text("Balloon ${i + 1} Message") },
                        minLines = 1,
                        maxLines = 3,
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(0.dp, palette.deepWine.copy(alpha = 0f), RoundedCornerShape(4.dp))
                            .testTag("customise_balloon_${i}_input"),
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))
            }

            Button(
                onClick = {
                    onSave(name, signOff, greeting, selectedPalette, letterBody, balloons.toList())
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.softGold,
                    contentColor = palette.deepWine,
                ),
                shape = RoundedCornerShape(999.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 14.dp)
                    .height(52.dp)
                    .testTag("save_customise_button"),
            ) {
                Text(
                    text = stringResource(R.string.action_save),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                )
            }
        }
    }
}
