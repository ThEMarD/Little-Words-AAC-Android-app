package com.littlewords.aac.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.littlewords.aac.data.AacSymbol
import com.littlewords.aac.data.BoardCategory
import com.littlewords.aac.data.CATEGORY_MINE
import com.littlewords.aac.data.CustomWordInput
import com.littlewords.aac.data.SymbolKind

private val EmojiOptions = listOf(
    "⭐", "👵", "👴", "👶", "🧒", "👩", "👨", "🐶", "🐱", "🐰",
    "🧸", "🍎", "🍼", "🚗", "🎵", "🏊", "🌈", "💛", "🏫", "🛝"
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun WordEditorSheet(
    initial: AacSymbol?,
    categories: List<BoardCategory>,
    onDismiss: () -> Unit,
    onSave: (CustomWordInput) -> Unit,
    onPickPhoto: (Uri, (String?) -> Unit) -> Unit,
    onDiscardPhoto: (String?) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val originalPhoto = remember { initial?.photoPath }

    var label by rememberSaveable { mutableStateOf(initial?.label ?: "") }
    var spoken by rememberSaveable {
        mutableStateOf(if (initial != null && initial.spoken != initial.label) initial.spoken else "")
    }
    var emoji by rememberSaveable { mutableStateOf(initial?.emoji ?: "⭐") }
    var speakNow by rememberSaveable { mutableStateOf(initial?.kind == SymbolKind.Phrase) }
    val categoryOptions = remember(categories) {
        listOf(BoardCategory(CATEGORY_MINE, "My words", "⭐")) + categories
    }
    var categoryId by rememberSaveable {
        mutableStateOf(
            initial?.categoryId?.takeIf { id -> categoryOptions.any { it.id == id } }
                ?: CATEGORY_MINE
        )
    }
    var photoPath by remember { mutableStateOf(initial?.photoPath) }
    var newPhotoAdded by remember { mutableStateOf(false) }
    var importing by remember { mutableStateOf(false) }

    val discardNewPhoto = {
        val path = photoPath
        if (newPhotoAdded && path != null && path != originalPhoto) {
            onDiscardPhoto(path)
        }
    }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            importing = true
            onPickPhoto(uri) { path ->
                importing = false
                if (path != null) {
                    val previous = photoPath
                    if (newPhotoAdded && previous != null && previous != originalPhoto) {
                        onDiscardPhoto(previous)
                    }
                    photoPath = path
                    newPhotoAdded = true
                }
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = {
            discardNewPhoto()
            onDismiss()
        },
        sheetState = sheetState,
        containerColor = Ivory,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        dragHandle = { BottomSheetDefaults.DragHandle(color = Line) }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .navigationBarsPadding()
                .padding(start = 20.dp, end = 20.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = if (initial == null) "Add a word" else "Edit word",
                style = MaterialTheme.typography.headlineSmall,
                color = Ink,
                modifier = Modifier.semantics { heading() }
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(VioletSoft),
                    contentAlignment = Alignment.Center
                ) {
                    SymbolVisual(
                        symbol = AacSymbol(
                            id = "preview",
                            label = label.ifBlank { "Preview" },
                            emoji = emoji,
                            categoryId = CATEGORY_MINE,
                            photoPath = photoPath
                        ),
                        emojiSize = 40,
                        corner = 22.dp,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = label.trim().ifEmpty { "Your word" },
                        style = MaterialTheme.typography.titleLarge,
                        color = if (label.isBlank()) InkSoft else Ink,
                        modifier = Modifier.clearAndSetSemantics { }
                    )
                    Text(
                        text = if (speakNow) "Speaks right away when tapped" else "Adds to the sentence",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSoft
                    )
                }
            }

            OutlinedTextField(
                value = label,
                onValueChange = { if (it.length <= 24) label = it },
                label = { Text("Word or name") },
                placeholder = { Text("e.g. Grandma, Bluey, Swing") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Sage,
                    unfocusedBorderColor = Line,
                    focusedLabelColor = Sage,
                    cursorColor = Sage,
                    focusedContainerColor = Ivory,
                    unfocusedContainerColor = Ivory
                )
            )

            OutlinedTextField(
                value = spoken,
                onValueChange = { if (it.length <= 48) spoken = it },
                label = { Text("What it says (optional)") },
                placeholder = { Text("Leave empty to say the same word") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Sage,
                    unfocusedBorderColor = Line,
                    focusedLabelColor = Sage,
                    cursorColor = Sage,
                    focusedContainerColor = Ivory,
                    unfocusedContainerColor = Ivory
                )
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Picture",
                    style = MaterialTheme.typography.titleSmall,
                    color = Ink,
                    modifier = Modifier.semantics { heading() }
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(EmojiOptions, key = { it }) { option ->
                        val selected = photoPath == null && emoji == option
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (selected) SageSoft else Oat,
                            border = BorderStroke(
                                width = if (selected) 2.dp else 1.dp,
                                color = if (selected) Sage else Line
                            ),
                            modifier = Modifier
                                .semantics { contentDescription = emojiLabel(option) }
                                .selectable(
                                    selected = selected,
                                    onClick = {
                                        if (photoPath != null) {
                                            discardNewPhoto()
                                            photoPath = null
                                        }
                                        emoji = option
                                    },
                                    role = Role.RadioButton
                                )
                        ) {
                            Box(
                                modifier = Modifier.size(50.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = option,
                                    fontSize = 24.sp,
                                    modifier = Modifier.clearAndSetSemantics { }
                                )
                            }
                        }
                    }
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = {
                            photoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        enabled = !importing,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.5.dp, Line),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        if (importing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = Sage
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(text = "Adding photo…", fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Ink)
                        } else {
                            Text(
                                text = if (photoPath != null) "Change photo" else "Choose a photo",
                                fontFamily = Nunito,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = Ink
                            )
                        }
                    }
                    if (photoPath != null) {
                        TextButton(onClick = {
                            discardNewPhoto()
                            photoPath = null
                        }) {
                            Text(
                                text = "Remove photo",
                                fontFamily = Nunito,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = Terracotta
                            )
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Category",
                    style = MaterialTheme.typography.titleSmall,
                    color = Ink,
                    modifier = Modifier.semantics { heading() }
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    categoryOptions.forEach { option ->
                        val selected = option.id == categoryId
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (selected) SageSoft else Oat,
                            border = BorderStroke(
                                width = if (selected) 2.dp else 1.dp,
                                color = if (selected) Sage else Line
                            ),
                            modifier = Modifier
                                .semantics { contentDescription = option.title }
                                .selectable(
                                    selected = selected,
                                    onClick = { categoryId = option.id },
                                    role = Role.RadioButton
                                )
                        ) {
                            Text(
                                text = "${option.emoji} ${option.title}",
                                fontFamily = Nunito,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = Ink,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .clearAndSetSemantics { }
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "When it is tapped",
                    style = MaterialTheme.typography.titleSmall,
                    color = Ink,
                    modifier = Modifier.semantics { heading() }
                )
                ModeOption(
                    title = "Add to sentence",
                    body = "Builds a message, like the other picture words.",
                    selected = !speakNow,
                    onClick = { speakNow = false }
                )
                ModeOption(
                    title = "Speak right away",
                    body = "For quick phrases. Says it as soon as it is tapped.",
                    selected = speakNow,
                    onClick = { speakNow = true }
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedButton(
                    onClick = {
                        discardNewPhoto()
                        onDismiss()
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.5.dp, Line)
                ) {
                    Text(
                        text = "Cancel",
                        fontFamily = Nunito,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        color = InkSoft
                    )
                }
                Button(
                    onClick = {
                        val cleanLabel = label.trim()
                        onSave(
                            CustomWordInput(
                                id = initial?.id,
                                label = cleanLabel,
                                spoken = spoken.trim().ifEmpty { cleanLabel },
                                emoji = emoji,
                                photoPath = photoPath,
                                speakImmediately = speakNow,
                                categoryId = categoryId
                            )
                        )
                        onDismiss()
                    },
                    enabled = label.isNotBlank() && !importing,
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Sage,
                        contentColor = Ivory,
                        disabledContainerColor = Line,
                        disabledContentColor = InkSoft
                    )
                ) {
                    Text(
                        text = "Save word",
                        fontFamily = Nunito,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 17.sp
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
        }
    }
}

@Composable
private fun ModeOption(
    title: String,
    body: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (selected) SageSoft else Oat,
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) Sage else Line
        ),
        modifier = Modifier
            .fillMaxWidth()
            .selectable(
                selected = selected,
                onClick = onClick,
                role = Role.RadioButton
            )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RadioButton(
                selected = selected,
                onClick = null,
                colors = RadioButtonDefaults.colors(selectedColor = Sage)
            )
            Spacer(Modifier.width(4.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = Ink
                )
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSoft
                )
            }
        }
    }
}
