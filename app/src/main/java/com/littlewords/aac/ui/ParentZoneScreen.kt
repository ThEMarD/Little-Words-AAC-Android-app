package com.littlewords.aac.ui

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.littlewords.aac.MainViewModel
import com.littlewords.aac.data.AacSymbol
import com.littlewords.aac.data.AppSettings
import com.littlewords.aac.data.BackupPreview
import com.littlewords.aac.data.BackupStats
import com.littlewords.aac.data.BoardCategory
import com.littlewords.aac.data.BoardContent
import com.littlewords.aac.data.CATEGORY_ALL
import com.littlewords.aac.data.CATEGORY_MINE
import com.littlewords.aac.data.SymbolKind
import com.littlewords.aac.speech.VoiceOption
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

// The Grown-ups dialogs switch to a compact layout in narrow or short panes,
// and at large text scales, so the title stays on one line and the body can
// scroll instead of clipping.
@Composable
private fun useCompactDialog(): Boolean {
    val size = LocalPaneSize.current
    val fontScale = LocalDensity.current.fontScale
    return size.width < CompactPaneWidth || size.height < 520.dp || fontScale >= 1.5f
}

@Composable
private fun CompactAlertDialog(
    onDismissRequest: () -> Unit,
    title: String,
    titleModifier: Modifier = Modifier,
    confirmButton: @Composable () -> Unit,
    dismissButton: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val compact = useCompactDialog()
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.42f))
                    .pointerInput(Unit) { detectTapGestures { onDismissRequest() } }
            )
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .imePadding()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(if (compact) 12.dp else 24.dp),
                contentAlignment = Alignment.Center
            ) {
                val maxCardHeight = maxHeight
                Surface(
                    shape = RoundedCornerShape(if (compact) 18.dp else 28.dp),
                    color = Ivory,
                    shadowElevation = 8.dp,
                    modifier = Modifier
                        .widthIn(max = 420.dp)
                        .fillMaxWidth()
                        .heightIn(max = maxCardHeight)
                        .pointerInput(Unit) { detectTapGestures { } }
                ) {
                    Column(
                        modifier = Modifier.padding(if (compact) 14.dp else 24.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .then(titleModifier)
                                .semantics { heading() }
                        ) {
                            FitText(
                                text = title,
                                maxFontSize = 22.sp,
                                minFontSize = 8.sp,
                                maxLines = 1,
                                style = TextStyle(
                                    fontFamily = Nunito,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Ink
                                )
                            )
                        }
                        Spacer(Modifier.height(if (compact) 8.dp else 14.dp))
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f, fill = false),
                            verticalArrangement = Arrangement.spacedBy(if (compact) 8.dp else 10.dp),
                            content = content
                        )
                        Spacer(Modifier.height(if (compact) 8.dp else 14.dp))
                        if (compact) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                dismissButton?.invoke()
                                confirmButton()
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (dismissButton != null) {
                                    dismissButton()
                                    Spacer(Modifier.width(8.dp))
                                }
                                confirmButton()
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GateDialog(onCancel: () -> Unit, onUnlock: () -> Unit) {
    val a = remember { (3..9).random() }
    val b = remember { (2..8).random() }
    var answer by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }
    // The gate keeps the normal dialog on phones and only shrinks in the
    // narrowest split-screen pane.
    val compact = LocalPaneSize.current.width < NarrowPaneWidth
    val view = LocalView.current
    val errorText = "That is not right. Try again."
    val submit = {
        if (answer.toIntOrNull() == a + b) {
            onUnlock()
        } else {
            showError = true
            view.announceForAccessibility(errorText)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.42f))
                .pointerInput(Unit) { detectTapGestures { onCancel() } }
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .statusBarsPadding()
                .padding(if (compact) 8.dp else 24.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = RoundedCornerShape(if (compact) 18.dp else 28.dp),
                color = Ivory,
                shadowElevation = 8.dp,
                modifier = Modifier
                    .widthIn(max = 420.dp)
                    .fillMaxWidth()
                    .pointerInput(Unit) { detectTapGestures { } }
            ) {
                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .padding(if (compact) 12.dp else 24.dp),
                    verticalArrangement = Arrangement.spacedBy(if (compact) 8.dp else 12.dp)
                ) {
                    Text(
                        text = "Grown-ups only",
                        fontFamily = Nunito,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = if (compact) 14.sp else 22.sp,
                        color = Ink,
                        modifier = Modifier.semantics { heading() }
                    )
                    Text(
                        text = "To open the parent settings, answer this question.",
                        fontFamily = Nunito,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = if (compact) 12.sp else 15.sp,
                        color = InkSoft
                    )
                    Text(
                        text = "What is $a + $b?",
                        fontFamily = Nunito,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = if (compact) 20.sp else 26.sp,
                        color = Ink
                    )
                    OutlinedTextField(
                        value = answer,
                        onValueChange = { input ->
                            answer = input.filter { it.isDigit() }.take(4)
                            showError = false
                        },
                        singleLine = true,
                        isError = showError,
                        placeholder = { Text(if (compact) "Answer" else "Your answer") },
                        textStyle = TextStyle(fontSize = if (compact) 13.sp else 16.sp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Sage,
                            unfocusedBorderColor = Line,
                            focusedLabelColor = Sage,
                            cursorColor = Sage
                        )
                    )
                    if (showError) {
                        Text(
                            text = errorText,
                            fontFamily = Nunito,
                            fontWeight = FontWeight.Bold,
                            fontSize = if (compact) 12.sp else 14.sp,
                            color = Terracotta
                        )
                    }
                    if (compact) {
                        Button(
                            onClick = submit,
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(vertical = 6.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Sage, contentColor = Ivory),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(text = "Enter", fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                        }
                        TextButton(
                            onClick = onCancel,
                            contentPadding = PaddingValues(vertical = 4.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(text = "Cancel", fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = InkSoft)
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(onClick = onCancel) {
                                Text(text = "Cancel", fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = InkSoft)
                            }
                            Spacer(Modifier.width(8.dp))
                            Button(
                                onClick = submit,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Sage, contentColor = Ivory)
                            ) {
                                Text(text = "Enter", fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ParentZoneScreen(viewModel: MainViewModel, onClose: () -> Unit) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var editorOpen by remember { mutableStateOf(false) }
    var editingWord by remember { mutableStateOf<AacSymbol?>(null) }
    var wordToDelete by remember { mutableStateOf<AacSymbol?>(null) }
    var showVoicePicker by remember { mutableStateOf(false) }
    var showBoardWords by remember { mutableStateOf(false) }
    val compact = LocalPaneSize.current.width < CompactPaneWidth

    Scaffold(
        containerColor = Oat,
        topBar = { ParentTopBar(onClose = onClose, compact = compact) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(horizontal = if (compact) 8.dp else 16.dp)
        ) {
            ParentTabs(
                selectedTab = tab,
                onSelect = { tab = it },
                compact = compact
            )
            Spacer(Modifier.height(if (compact) 6.dp else 10.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                when (tab) {
                    0 -> VoiceTab(
                        viewModel = viewModel,
                        onOpenVoicePicker = { showVoicePicker = true },
                        onOpenBoardWords = { showBoardWords = true },
                        compact = compact
                    )
                    1 -> MyWordsTab(
                        words = viewModel.customWords,
                        categoryTitles = viewModel.customCategories.associate { it.id to it.title },
                        onAdd = {
                            editingWord = null
                            editorOpen = true
                        },
                        onEdit = { word ->
                            editingWord = word
                            editorOpen = true
                        },
                        onDelete = { word -> wordToDelete = word },
                        compact = compact
                    )
                    else -> CategoriesTab(viewModel = viewModel)
                }
            }
        }
    }

    if (editorOpen) {
        WordEditorSheet(
            initial = editingWord,
            categories = viewModel.customCategories,
            onDismiss = {
                editorOpen = false
                editingWord = null
            },
            onSave = { input -> viewModel.saveCustomWord(input) },
            onPickPhoto = { uri, onResult -> viewModel.importPhoto(uri, onResult) },
            onDiscardPhoto = { path -> viewModel.discardPhoto(path) }
        )
    }

    wordToDelete?.let { word ->
        val dialogCompact = useCompactDialog()
        val buttonModifier = if (dialogCompact) Modifier.fillMaxWidth() else Modifier
        val buttonPadding = if (dialogCompact) PaddingValues(vertical = 4.dp, horizontal = 12.dp) else ButtonDefaults.TextButtonContentPadding
        CompactAlertDialog(
            onDismissRequest = { wordToDelete = null },
            title = "Remove this word?",
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteCustomWord(word.id)
                        wordToDelete = null
                    },
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = buttonPadding,
                    colors = ButtonDefaults.buttonColors(containerColor = Terracotta, contentColor = Ivory),
                    modifier = buttonModifier
                ) {
                    Text(text = "Remove", fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = if (dialogCompact) 14.sp else 16.sp)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { wordToDelete = null },
                    contentPadding = buttonPadding,
                    modifier = buttonModifier
                ) {
                    Text(text = "Keep it", fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = if (dialogCompact) 14.sp else 16.sp, color = InkSoft)
                }
            }
        ) {
            Column(modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
                Text(
                    text = "\"${word.label}\" will be removed from My words.",
                    fontFamily = Nunito,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = if (dialogCompact) 14.sp else 15.sp,
                    color = InkSoft
                )
            }
        }
    }

    if (showVoicePicker) {
        VoicePickerDialog(
            voices = viewModel.speech.voices,
            current = viewModel.settings.voiceName,
            onSelect = { name ->
                viewModel.setVoice(name)
                showVoicePicker = false
            },
            onDismiss = { showVoicePicker = false }
        )
    }

    if (showBoardWords) {
        BoardWordsDialog(viewModel = viewModel, onDismiss = { showBoardWords = false })
    }
}

@Composable
private fun ParentTopBar(onClose: () -> Unit, compact: Boolean) {
    val largeText = compact && LocalDensity.current.fontScale >= 1.5f
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Oat)
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = if (compact) 0.dp else 8.dp,
                    end = if (compact) 8.dp else 16.dp,
                    top = if (largeText) 0.dp else if (compact) 2.dp else 8.dp,
                    bottom = if (largeText) 0.dp else if (compact) 2.dp else 8.dp
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onClose) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back to the board",
                    tint = Ink,
                    modifier = if (compact) Modifier.size(22.dp) else Modifier
                )
            }
            if (!compact) Spacer(Modifier.width(4.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Grown-ups",
                    fontFamily = Nunito,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = if (largeText) 13.sp else if (compact) 16.sp else 20.sp,
                    color = Ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!compact) {
                    Text(
                        text = "Set up words, voice, and board",
                        fontFamily = Nunito,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        color = InkSoft
                    )
                }
            }
        }
    }
}

@Composable
private fun ParentTabs(selectedTab: Int, onSelect: (Int) -> Unit, compact: Boolean) {
    val largeText = compact && LocalDensity.current.fontScale >= 1.5f
    if (compact && largeText) {
        // At large text sizes the stacked tabs take most of a short pane.
        // Lay them out in one row so the tab content has more room.
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFFEFE8DA))
                .padding(2.dp)
        ) {
            TabButton(
                label = "Voice & board",
                selected = selectedTab == 0,
                onClick = { onSelect(0) },
                modifier = Modifier.weight(1f),
                compact = true
            )
            Spacer(Modifier.width(2.dp))
            TabButton(
                label = "My words",
                selected = selectedTab == 1,
                onClick = { onSelect(1) },
                modifier = Modifier.weight(0.8f),
                compact = true
            )
            Spacer(Modifier.width(2.dp))
            TabButton(
                label = "My Categories",
                selected = selectedTab == 2,
                onClick = { onSelect(2) },
                modifier = Modifier.weight(1.5f),
                compact = true
            )
        }
    } else if (compact) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFFEFE8DA))
                .padding(3.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            TabButton(
                label = "Voice & board",
                selected = selectedTab == 0,
                onClick = { onSelect(0) },
                modifier = Modifier.fillMaxWidth(),
                compact = true
            )
            TabButton(
                label = "My words",
                selected = selectedTab == 1,
                onClick = { onSelect(1) },
                modifier = Modifier.fillMaxWidth(),
                compact = true
            )
            TabButton(
                label = "My Categories",
                selected = selectedTab == 2,
                onClick = { onSelect(2) },
                modifier = Modifier.fillMaxWidth(),
                compact = true
            )
        }
    } else {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(Color(0xFFEFE8DA))
                .padding(4.dp)
        ) {
            TabButton(
                label = "Voice & board",
                selected = selectedTab == 0,
                onClick = { onSelect(0) },
                modifier = Modifier.weight(1f)
            )
            TabButton(
                label = "My words",
                selected = selectedTab == 1,
                onClick = { onSelect(1) },
                modifier = Modifier.weight(1f)
            )
            TabButton(
                label = "My Categories",
                selected = selectedTab == 2,
                onClick = { onSelect(2) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun TabButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val largeText = compact && LocalDensity.current.fontScale >= 1.5f
    Surface(
        modifier = modifier.selectable(
            selected = selected,
            onClick = onClick,
            role = Role.Tab
        ),
        shape = RoundedCornerShape(if (largeText) 12.dp else 14.dp),
        color = if (selected) Ivory else Color.Transparent,
        shadowElevation = if (selected) 1.dp else 0.dp
    ) {
        Box(
            modifier = Modifier.padding(vertical = if (largeText) 4.dp else if (compact) 6.dp else 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                fontFamily = Nunito,
                fontWeight = FontWeight.Bold,
                fontSize = if (largeText) 9.sp else if (compact) 13.sp else 15.sp,
                color = if (selected) Sage else InkSoft
            )
        }
    }
}

@Composable
private fun MyWordsTab(
    words: List<AacSymbol>,
    categoryTitles: Map<String, String>,
    onAdd: () -> Unit,
    onEdit: (AacSymbol) -> Unit,
    onDelete: (AacSymbol) -> Unit,
    compact: Boolean
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(if (compact) 8.dp else 10.dp)
    ) {
        item {
            if (compact) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Your own words",
                        fontFamily = Nunito,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp,
                        color = Ink,
                        modifier = Modifier.semantics { heading() }
                    )
                    Button(
                        onClick = onAdd,
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(containerColor = Sage, contentColor = Ivory),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(text = "Add a word", fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                    }
                }
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Your own words",
                        style = androidx.compose.material3.MaterialTheme.typography.titleLarge,
                        color = Ink,
                        modifier = Modifier
                            .weight(1f)
                            .semantics { heading() }
                    )
                    Button(
                        onClick = onAdd,
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(containerColor = Sage, contentColor = Ivory),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(text = "Add a word", fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                    }
                }
            }
        }
        item {
            Text(
                text = "Add family names, pets, or favourite things. Use an emoji or a photo from this device.",
                fontFamily = Nunito,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp,
                color = InkSoft
            )
        }
        if (words.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = Ivory,
                    border = BorderStroke(1.dp, Line),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "⭐",
                            fontSize = 34.sp,
                            modifier = Modifier.clearAndSetSemantics { }
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(text = "No words yet", style = androidx.compose.material3.MaterialTheme.typography.titleMedium, color = Ink)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Start with a family name, a pet, or a favourite food.",
                            fontFamily = Nunito,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            color = InkSoft,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(words, key = { it.id }) { word ->
                CustomWordRow(
                    word = word,
                    categoryTitle = categoryTitles[word.categoryId],
                    onEdit = { onEdit(word) },
                    onDelete = { onDelete(word) }
                )
            }
        }
    }
}

@Composable
private fun CustomWordRow(
    word: AacSymbol,
    categoryTitle: String?,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = Ivory,
        border = BorderStroke(1.dp, Line),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(VioletSoft),
                contentAlignment = Alignment.Center
            ) {
                SymbolVisual(
                    symbol = word,
                    emojiSize = 28,
                    corner = 16.dp,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = word.label,
                    style = androidx.compose.material3.MaterialTheme.typography.titleMedium,
                    color = Ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val behavior = when {
                    word.kind == SymbolKind.Phrase -> "Speaks right away"
                    word.spoken != word.label -> "Says: ${word.spoken}"
                    word.photoPath != null -> "Photo · adds to sentence"
                    else -> "Adds to sentence"
                }
                Text(
                    text = if (categoryTitle != null) "In $categoryTitle · $behavior" else behavior,
                    fontFamily = Nunito,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    color = InkSoft,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(onClick = onEdit, modifier = Modifier.size(42.dp)) {
                Icon(
                    imageVector = Icons.Filled.Edit,
                    contentDescription = "Edit ${word.label}",
                    tint = Sage,
                    modifier = Modifier.size(20.dp)
                )
            }
            IconButton(onClick = onDelete, modifier = Modifier.size(42.dp)) {
                Icon(
                    imageVector = Icons.Filled.Delete,
                    contentDescription = "Remove ${word.label}",
                    tint = Terracotta,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun CategoriesTab(viewModel: MainViewModel) {
    var editorOpen by remember { mutableStateOf(false) }
    var editingCategory by remember { mutableStateOf<BoardCategory?>(null) }
    var wordsCategoryId by remember { mutableStateOf<String?>(null) }
    var deleteCategory by remember { mutableStateOf<BoardCategory?>(null) }
    val categories = viewModel.customCategories
    val compact = LocalPaneSize.current.width < CompactPaneWidth

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(if (compact) 8.dp else 10.dp)
    ) {
        item {
            if (compact) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Your own categories",
                        fontFamily = Nunito,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp,
                        color = Ink,
                        modifier = Modifier.semantics { heading() }
                    )
                    Button(
                        onClick = {
                            editingCategory = null
                            editorOpen = true
                        },
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(containerColor = Sage, contentColor = Ivory),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(text = "Add a category", fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                    }
                }
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Your own categories",
                        style = androidx.compose.material3.MaterialTheme.typography.titleLarge,
                        color = Ink,
                        modifier = Modifier
                            .weight(1f)
                            .semantics { heading() }
                    )
                    Button(
                        onClick = {
                            editingCategory = null
                            editorOpen = true
                        },
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(containerColor = Sage, contentColor = Ivory),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(text = "Add a category", fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                    }
                }
            }
        }
        item {
            Text(
                text = "Make a category for a place, a person, or a routine. Move words into it, then use the arrows to change its order on the board.",
                fontFamily = Nunito,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp,
                color = InkSoft
            )
        }
        if (categories.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = Ivory,
                    border = BorderStroke(1.dp, Line),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "📁",
                            fontSize = 34.sp,
                            modifier = Modifier.clearAndSetSemantics { }
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(text = "No categories yet", style = androidx.compose.material3.MaterialTheme.typography.titleMedium, color = Ink)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Start with School, Family, or a favourite place.",
                            fontFamily = Nunito,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            color = InkSoft,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            itemsIndexed(categories, key = { _, category -> category.id }) { index, category ->
                CategoryRow(
                    category = category,
                    wordCount = viewModel.wordsInCategory(category.id).size,
                    compact = compact,
                    canMoveUp = index > 0,
                    canMoveDown = index < categories.lastIndex,
                    onMoveUp = { viewModel.moveCustomCategory(category.id, up = true) },
                    onMoveDown = { viewModel.moveCustomCategory(category.id, up = false) },
                    onChooseWords = { wordsCategoryId = category.id },
                    onEdit = {
                        editingCategory = category
                        editorOpen = true
                    },
                    onDelete = { deleteCategory = category }
                )
            }
        }
    }

    if (editorOpen) {
        CategoryEditorDialog(
            initial = editingCategory,
            existingTitles = categories.filter { it.id != editingCategory?.id }.map { it.title },
            onDismiss = {
                editorOpen = false
                editingCategory = null
            },
            onSave = { title, emoji ->
                viewModel.saveCustomCategory(editingCategory?.id, title, emoji)
                editorOpen = false
                editingCategory = null
            }
        )
    }

    wordsCategoryId?.let { categoryId ->
        CategoryWordsDialog(
            viewModel = viewModel,
            categoryId = categoryId,
            onDismiss = { wordsCategoryId = null }
        )
    }

    deleteCategory?.let { category ->
        val dialogCompact = useCompactDialog()
        val buttonModifier = if (dialogCompact) Modifier.fillMaxWidth() else Modifier
        val buttonPadding = if (dialogCompact) PaddingValues(vertical = 4.dp, horizontal = 12.dp) else ButtonDefaults.TextButtonContentPadding
        CompactAlertDialog(
            onDismissRequest = { deleteCategory = null },
            title = "Delete this category?",
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteCustomCategory(category.id)
                        deleteCategory = null
                    },
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = buttonPadding,
                    colors = ButtonDefaults.buttonColors(containerColor = Terracotta, contentColor = Ivory),
                    modifier = buttonModifier
                ) {
                    Text(text = "Delete", fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = if (dialogCompact) 14.sp else 16.sp)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { deleteCategory = null },
                    contentPadding = buttonPadding,
                    modifier = buttonModifier
                ) {
                    Text(text = "Keep it", fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = if (dialogCompact) 14.sp else 16.sp, color = InkSoft)
                }
            }
        ) {
            Column(modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
                Text(
                    text = "\"${category.title}\" will be removed. Its words go back to their old categories.",
                    fontFamily = Nunito,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = if (dialogCompact) 14.sp else 15.sp,
                    color = InkSoft
                )
            }
        }
    }
}

@Composable
private fun CategoryRow(
    category: BoardCategory,
    wordCount: Int,
    compact: Boolean,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onChooseWords: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Surface(
        onClick = onChooseWords,
        shape = RoundedCornerShape(22.dp),
        color = Ivory,
        border = BorderStroke(1.dp, Line),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(if (compact) 10.dp else 12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(if (compact) 44.dp else 54.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(paletteFor(category.id).background),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = category.emoji,
                        fontSize = if (compact) 24.sp else 28.sp,
                        modifier = Modifier.clearAndSetSemantics { }
                    )
                }
                Spacer(Modifier.width(if (compact) 10.dp else 12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = category.title,
                        style = androidx.compose.material3.MaterialTheme.typography.titleMedium,
                        color = Ink
                    )
                    Text(
                        text = "$wordCount ${if (wordCount == 1) "word" else "words"} · Tap to choose words",
                        fontFamily = Nunito,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = if (compact) 12.sp else 13.sp,
                        color = InkSoft
                    )
                }
                if (!compact) {
                    Column(verticalArrangement = Arrangement.Center) {
                        CategoryMoveButton(up = true, enabled = canMoveUp, title = category.title, onClick = onMoveUp)
                        CategoryMoveButton(up = false, enabled = canMoveDown, title = category.title, onClick = onMoveDown)
                    }
                    IconButton(onClick = onEdit, modifier = Modifier.size(48.dp)) {
                        Icon(
                            imageVector = Icons.Filled.Edit,
                            contentDescription = "Edit ${category.title}",
                            tint = Sage,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(48.dp)) {
                        Icon(
                            imageVector = Icons.Filled.Delete,
                            contentDescription = "Delete ${category.title}",
                            tint = Terracotta,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
            if (compact) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onEdit, modifier = Modifier.size(48.dp)) {
                        Icon(
                            imageVector = Icons.Filled.Edit,
                            contentDescription = "Edit ${category.title}",
                            tint = Sage,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(48.dp)) {
                        Icon(
                            imageVector = Icons.Filled.Delete,
                            contentDescription = "Delete ${category.title}",
                            tint = Terracotta,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CategoryMoveButton(
                        up = true,
                        enabled = canMoveUp,
                        title = category.title,
                        onClick = onMoveUp,
                        expanded = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    CategoryMoveButton(
                        up = false,
                        enabled = canMoveDown,
                        title = category.title,
                        onClick = onMoveDown,
                        expanded = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoryMoveButton(
    up: Boolean,
    enabled: Boolean,
    title: String,
    onClick: () -> Unit,
    expanded: Boolean = false,
    modifier: Modifier = Modifier
) {
    val label = "Move $title ${if (up) "up" else "down"}"
    if (expanded) {
        Surface(
            onClick = onClick,
            enabled = enabled,
            shape = RoundedCornerShape(12.dp),
            color = if (enabled) SageSoft else Oat,
            border = BorderStroke(1.dp, Line),
            modifier = modifier
                .heightIn(min = 48.dp)
                .semantics { contentDescription = label }
        ) {
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 6.dp)
            ) {
                Icon(
                    imageVector = if (up) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                    contentDescription = null,
                    tint = if (enabled) Sage else InkSoft.copy(alpha = 0.4f),
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(2.dp))
                Text(
                    text = if (up) "Move up" else "Move down",
                    fontFamily = Nunito,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = if (enabled) Sage else InkSoft.copy(alpha = 0.4f),
                    modifier = Modifier.clearAndSetSemantics { }
                )
            }
        }
    } else {
        IconButton(onClick = onClick, enabled = enabled, modifier = Modifier.size(48.dp)) {
            Icon(
                imageVector = if (up) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                contentDescription = label,
                tint = if (enabled) Sage else Line,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

private val CategoryEmojiOptions = listOf(
    "📁", "🏫", "👪", "🏠", "🍎", "🚗", "🛝", "🛏️", "📚", "🎵", "🐶", "⭐"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CategoryEditorDialog(
    initial: BoardCategory?,
    existingTitles: List<String>,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit
) {
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var emoji by remember { mutableStateOf(initial?.emoji ?: CategoryEmojiOptions.first()) }
    val trimmed = title.trim()
    val duplicate = existingTitles.any { it.equals(trimmed, ignoreCase = true) }
    val valid = trimmed.isNotEmpty() && !duplicate
    val options = remember(initial) {
        if (initial != null && initial.emoji !in CategoryEmojiOptions) listOf(initial.emoji) + CategoryEmojiOptions
        else CategoryEmojiOptions
    }
    val dialogCompact = useCompactDialog()
    val buttonModifier = if (dialogCompact) Modifier.fillMaxWidth() else Modifier
    val buttonPadding = if (dialogCompact) PaddingValues(vertical = 4.dp, horizontal = 12.dp) else ButtonDefaults.TextButtonContentPadding
    CompactAlertDialog(
        onDismissRequest = onDismiss,
        title = if (initial == null) "New category" else "Edit category",
        confirmButton = {
            Button(
                onClick = { onSave(trimmed, emoji) },
                enabled = valid,
                shape = RoundedCornerShape(14.dp),
                contentPadding = buttonPadding,
                colors = ButtonDefaults.buttonColors(containerColor = Sage, contentColor = Ivory),
                modifier = buttonModifier
            ) {
                Text(text = "Save", fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = if (dialogCompact) 14.sp else 16.sp)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                contentPadding = buttonPadding,
                modifier = buttonModifier
            ) {
                Text(text = "Cancel", fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = if (dialogCompact) 14.sp else 16.sp, color = InkSoft)
            }
        }
    ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Category name",
                    fontFamily = Nunito,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (dialogCompact) 13.sp else 14.sp,
                    color = Ink
                )
                OutlinedTextField(
                    value = title,
                    onValueChange = { if (it.length <= 24) title = it },
                    placeholder = { Text("e.g. School, Family") },
                    singleLine = true,
                    textStyle = TextStyle(fontSize = if (dialogCompact) 15.sp else 16.sp),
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
                Text(
                    text = "Picture",
                    fontFamily = Nunito,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (dialogCompact) 13.sp else 14.sp,
                    color = Ink,
                    modifier = Modifier.semantics { heading() }
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    options.forEach { option ->
                        val selected = option == emoji
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) SageSoft else Oat,
                            border = BorderStroke(
                                width = if (selected) 2.dp else 1.dp,
                                color = if (selected) Sage else Line
                            ),
                            modifier = Modifier
                                .semantics { contentDescription = emojiLabel(option) }
                                .selectable(
                                    selected = selected,
                                    onClick = { emoji = option },
                                    role = Role.RadioButton
                                )
                        ) {
                            Box(
                                modifier = Modifier.size(44.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = option,
                                    fontSize = 21.sp,
                                    modifier = Modifier.clearAndSetSemantics { }
                                )
                            }
                        }
                    }
                }
                if (duplicate) {
                    Text(
                        text = "That name is already used.",
                        fontFamily = Nunito,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = Terracotta
                    )
                }
            }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CategoryWordsDialog(viewModel: MainViewModel, categoryId: String, onDismiss: () -> Unit) {
    val category = viewModel.customCategories.firstOrNull { it.id == categoryId } ?: return
    var picking by remember { mutableStateOf(false) }
    val words = viewModel.wordsInCategory(categoryId)
    val candidates = viewModel.allWords().filter { it.categoryId != categoryId }
    val mine = BoardContent.categories.first { it.id == CATEGORY_MINE }
    val groups = (BoardContent.categories.filter { it.id != CATEGORY_ALL && it.id != CATEGORY_MINE } +
        viewModel.customCategories + mine).mapNotNull { cat ->
        val items = candidates.filter { it.categoryId == cat.id }
        if (items.isEmpty()) null else cat to items
    }

    val dialogCompact = useCompactDialog()
    val buttonModifier = if (dialogCompact) Modifier.fillMaxWidth() else Modifier
    val buttonPadding = if (dialogCompact) PaddingValues(vertical = 4.dp, horizontal = 12.dp) else ButtonDefaults.TextButtonContentPadding
    CompactAlertDialog(
        onDismissRequest = onDismiss,
        title = if (picking) "Add words" else category.title,
        titleModifier = Modifier.clearAndSetSemantics {
            contentDescription = if (picking) "Add words to ${category.title}" else category.title
        },
        confirmButton = {
            if (picking) {
                TextButton(
                    onClick = { picking = false },
                    contentPadding = buttonPadding,
                    modifier = buttonModifier
                ) {
                    Text(
                        text = "Back",
                        fontFamily = Nunito,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (dialogCompact) 14.sp else 16.sp,
                        color = InkSoft
                    )
                }
            } else {
                TextButton(
                    onClick = { picking = true },
                    contentPadding = buttonPadding,
                    modifier = buttonModifier
                ) {
                    Text(
                        text = "Add words",
                        fontFamily = Nunito,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (dialogCompact) 14.sp else 16.sp,
                        color = Sage
                    )
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                contentPadding = buttonPadding,
                modifier = buttonModifier
            ) {
                Text(text = "Close", fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = if (dialogCompact) 14.sp else 16.sp, color = InkSoft)
            }
        }
    ) {
            if (!picking) {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().weight(1f, fill = false),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        Text(
                            text = if (words.isEmpty()) {
                                "No words in this category yet."
                            } else {
                                "Tap a word to move it back to its old category."
                            },
                            fontFamily = Nunito,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = if (dialogCompact) 13.sp else 14.sp,
                            color = InkSoft
                        )
                    }
                    if (words.isNotEmpty()) {
                        item {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                words.forEach { word ->
                                    Surface(
                                        onClick = { viewModel.resetWordCategory(word.id) },
                                        shape = RoundedCornerShape(50),
                                        color = Ivory,
                                        border = BorderStroke(1.dp, Line)
                                    ) {
                                        Text(
                                            text = "${word.emoji} ${word.label}",
                                            fontFamily = Nunito,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 12.sp,
                                            color = Ink,
                                            modifier = Modifier
                                                .clearAndSetSemantics { contentDescription = word.label }
                                                .padding(horizontal = 9.dp, vertical = 5.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } else if (groups.isEmpty()) {
                Text(
                    text = "All words are already in ${category.emoji} ${category.title}.",
                    fontFamily = Nunito,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = if (dialogCompact) 13.sp else 14.sp,
                    color = InkSoft,
                    modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState())
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().weight(1f, fill = false),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Text(
                            text = "Add to ${category.emoji} ${category.title}:",
                            fontFamily = Nunito,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = if (dialogCompact) 13.sp else 14.sp,
                            color = InkSoft
                        )
                    }
                    groups.forEach { (cat, items) ->
                        item(key = "header_${cat.id}") {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = cat.emoji,
                                    fontSize = 16.sp,
                                    modifier = Modifier.clearAndSetSemantics { }
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = cat.title,
                                    fontFamily = Nunito,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = Ink
                                )
                            }
                        }
                        item(key = "words_${cat.id}") {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                items.forEach { word ->
                                    Surface(
                                        onClick = { viewModel.assignWordToCategory(word.id, categoryId) },
                                        shape = RoundedCornerShape(50),
                                        color = Ivory,
                                        border = BorderStroke(1.dp, Line)
                                    ) {
                                        Text(
                                            text = "${word.emoji} ${word.label}",
                                            fontFamily = Nunito,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 12.sp,
                                            color = Ink,
                                            modifier = Modifier
                                                .clearAndSetSemantics { contentDescription = word.label }
                                                .padding(horizontal = 9.dp, vertical = 5.dp)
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

@Composable
private fun VoiceTab(
    viewModel: MainViewModel,
    onOpenVoicePicker: () -> Unit,
    onOpenBoardWords: () -> Unit,
    compact: Boolean
) {
    val settings = viewModel.settings
    val speech = viewModel.speech
    val smallButtonPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(if (compact) 8.dp else 12.dp)
    ) {
        item {
            SettingsCard(title = "How the voice sounds", emoji = "🔊", compact = compact) {
                if (speech.unavailable) {
                    Text(
                        text = "The voice is not ready on this device. Check that a text-to-speech engine is installed and enabled in the device settings.",
                        fontFamily = Nunito,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = Terracotta
                    )
                }
                SliderRow(
                    label = "Speed",
                    leftHint = "Slower",
                    rightHint = "Faster",
                    value = settings.speechRate,
                    range = 0.5f..1.4f,
                    onChange = viewModel::setSpeechRate
                )
                SliderRow(
                    label = "Pitch",
                    leftHint = "Lower",
                    rightHint = "Higher",
                    value = settings.speechPitch,
                    range = 0.7f..1.3f,
                    onChange = viewModel::setSpeechPitch
                )
                val voiceLabel = settings.voiceName?.let { name ->
                    speech.voices.firstOrNull { it.name == name }?.let { "${it.label} · ${it.sublabel}" } ?: name
                } ?: "Device default voice"
                Text(
                    text = "Voice: $voiceLabel",
                    fontFamily = Nunito,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    color = InkSoft,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (compact) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(
                            onClick = onOpenVoicePicker,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.5.dp, Line),
                            contentPadding = smallButtonPadding,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(text = "Choose voice", fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Ink)
                        }
                        Button(
                            onClick = viewModel::speakTest,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Sage, contentColor = Ivory),
                            contentPadding = smallButtonPadding,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(text = "Test voice", fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = onOpenVoicePicker,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.5.dp, Line),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text(text = "Choose voice", fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Ink)
                        }
                        Button(
                            onClick = viewModel::speakTest,
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Sage, contentColor = Ivory),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text(text = "Test voice", fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                    }
                }
                TextButton(
                    onClick = viewModel::resetVoiceSettings,
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text(
                        text = "Reset voice settings to default",
                        fontFamily = Nunito,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (compact) 12.sp else 14.sp,
                        color = Sage
                    )
                }
            }
        }
        item {
            SettingsCard(title = "On the board", emoji = "🧩", compact = compact) {
                SwitchRow(
                    title = "Speak each word as it is tapped",
                    subtitle = "Helpful for early learners. Turn off to let your child build a whole sentence first.",
                    checked = settings.autoSpeakEachWord,
                    onChange = viewModel::setAutoSpeakEachWord,
                    compact = compact
                )
                HorizontalDivider(color = Line)
                SwitchRow(
                    title = "Bigger buttons",
                    subtitle = "Shows fewer, larger picture cards on each row.",
                    checked = settings.bigButtons,
                    onChange = viewModel::setBigButtons,
                    compact = compact
                )
            }
        }
        item {
            SettingsCard(title = "Board words", emoji = "🗂️", compact = compact) {
                val shownBuiltIn = shownBuiltInCount(settings)
                Text(
                    text = "Hide words or whole categories your child does not need. Hidden words do not show on the board or in Full board view.",
                    fontFamily = Nunito,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = if (compact) 12.sp else 15.sp,
                    color = InkSoft
                )
                Text(
                    text = "$shownBuiltIn of ${BoardContent.all.size} built-in words and phrases show on the board.",
                    fontFamily = Nunito,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = if (compact) 12.sp else 13.sp,
                    color = InkSoft
                )
                OutlinedButton(
                    onClick = onOpenBoardWords,
                    shape = RoundedCornerShape(if (compact) 12.dp else 16.dp),
                    border = BorderStroke(1.5.dp, Line),
                    contentPadding = if (compact) smallButtonPadding else PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    modifier = if (compact) Modifier.fillMaxWidth() else Modifier
                ) {
                    Text(
                        text = "Choose board words",
                        fontFamily = Nunito,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (compact) 12.sp else 14.sp,
                        color = Ink
                    )
                }
            }
        }
        item {
            BackupCard(viewModel = viewModel, compact = compact)
        }
        item {
            SettingsCard(title = "Privacy", emoji = "🔒", compact = compact) {
                val uriHandler = LocalUriHandler.current
                Text(
                    text = "Everything stays on this device. Learning Words has no accounts, no ads, and no internet access.",
                    fontFamily = Nunito,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = if (compact) 12.sp else 15.sp,
                    color = InkSoft
                )
                TextButton(
                    onClick = { uriHandler.openUri("https://github.com/ThEMarD/Little-Words-AAC-Android-app/blob/main/PRIVACY.md") },
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text(
                        text = "Read the privacy policy",
                        fontFamily = Nunito,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (compact) 12.sp else 15.sp,
                        color = Sage
                    )
                }
            }
        }
        item {
            SettingsCard(title = "About", emoji = "💬", compact = compact) {
                val uriHandler = LocalUriHandler.current
                Text(
                    text = "Learning Words 1.0\n160 picture words and 22 quick phrases are built in.",
                    fontFamily = Nunito,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = if (compact) 12.sp else 15.sp,
                    color = InkSoft
                )
                Text(
                    text = "You can show the first welcome screen again at any time.",
                    fontFamily = Nunito,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = if (compact) 12.sp else 15.sp,
                    color = InkSoft
                )
                TextButton(
                    onClick = { viewModel.showWelcomeAgain() },
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text(
                        text = "Show the welcome screen again",
                        fontFamily = Nunito,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (compact) 12.sp else 15.sp,
                        color = Sage
                    )
                }
                Text(
                    text = "Copyright (C) 2026 Marc Bourgoin\nFree software under the GNU General Public License, version 3. You can run, study, share, and modify it. This program comes with no warranty.",
                    fontFamily = Nunito,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = if (compact) 12.sp else 15.sp,
                    color = InkSoft
                )
                TextButton(
                    onClick = { uriHandler.openUri("https://www.gnu.org/licenses/gpl-3.0.html") },
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text(
                        text = "Read the full license (GPL v3)",
                        fontFamily = Nunito,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (compact) 12.sp else 15.sp,
                        color = Sage
                    )
                }
                Text(
                    text = "I made this app for parents with a child that has autistic spectrum disorder like I have, but educators and speech therapists are more than welcome to also use it if it helps! I have no plans to earn money from the app. If you want to say thank you with a donation, here is my PayPal:",
                    fontFamily = Nunito,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = if (compact) 12.sp else 15.sp,
                    color = InkSoft
                )
                TextButton(
                    onClick = { uriHandler.openUri("https://paypal.me/ThEMarD85") },
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text(
                        text = "paypal.me/ThEMarD85",
                        fontFamily = Nunito,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (compact) 12.sp else 15.sp,
                        color = Sage
                    )
                }
                Text(
                    text = buildAnnotatedString {
                        append("If you have any feedback on this app, please feel free to email me at ")
                        withLink(
                            LinkAnnotation.Url(
                                url = "mailto:marcbourgoin85@gmail.com",
                                styles = TextLinkStyles(
                                    style = SpanStyle(color = Sage, fontWeight = FontWeight.Bold)
                                )
                            )
                        ) {
                            append("marcbourgoin85@gmail.com")
                        }
                    },
                    fontFamily = Nunito,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = if (compact) 12.sp else 15.sp,
                    color = InkSoft
                )
            }
        }
    }
}

private const val BACKUP_REMINDER_DAYS = 30
private const val BACKUP_REMINDER_INTERVAL_MS = BACKUP_REMINDER_DAYS * 24L * 60 * 60 * 1000

private data class PendingRestore(val uri: Uri, val preview: BackupPreview)

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BackupCard(viewModel: MainViewModel, compact: Boolean) {
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }
    var pendingRestore by remember { mutableStateOf<PendingRestore?>(null) }
    val context = LocalContext.current
    val smallPadding = PaddingValues(horizontal = if (compact) 8.dp else 14.dp, vertical = if (compact) 6.dp else 8.dp)
    val textSize = if (compact) 12.sp else 14.sp
    val buttonShape = RoundedCornerShape(if (compact) 12.dp else 16.dp)

    fun showResult(result: Result<BackupStats>, success: (BackupStats) -> String, failure: String) {
        busy = false
        isError = result.isFailure
        message = result.fold(success) { failure }
    }

    fun startDownloadsSave() {
        busy = true
        message = ""
        viewModel.exportBackupToDownloads { result ->
            showResult(result, { "Backup saved to Downloads: ${it.wordCount} words and ${it.photoCount} photos." }, "Could not save the backup to Downloads. Please try again.")
        }
    }

    val downloadsPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startDownloadsSave()
        } else {
            isError = true
            message = "Allow storage access to save to Downloads, or use Save backup."
        }
    }
    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/zip")
    ) { uri ->
        if (uri != null) {
            busy = true
            message = ""
            viewModel.exportBackup(uri) { result ->
                showResult(result, { "Backup saved: ${it.wordCount} words and ${it.photoCount} photos." }, "Could not save the backup. Please try again.")
            }
        }
    }
    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            busy = true
            message = ""
            viewModel.previewBackup(uri) { result ->
                busy = false
                result.onSuccess { pendingRestore = PendingRestore(uri, it) }
                    .onFailure {
                        isError = true
                        message = "Could not read this file. Choose a Learning Words backup file."
                    }
            }
        }
    }

    val lastBackup = viewModel.lastBackupTime
    val reminder = when {
        lastBackup == null -> "No backup saved yet."
        System.currentTimeMillis() - lastBackup >= BACKUP_REMINDER_INTERVAL_MS ->
            "Your last backup was more than $BACKUP_REMINDER_DAYS days ago."
        else -> null
    }?.let { "$it Save a backup so you do not lose your words and settings if you uninstall the app." }

    SettingsCard(title = "Backup", emoji = "💾", compact = compact) {
        Text(
            text = "Save your settings, categories, your own words, and their photos to a backup file. Restore the file on this tablet or a new one. Save to Downloads keeps a copy in the Downloads folder with one tap.",
            fontFamily = Nunito,
            fontWeight = FontWeight.SemiBold,
            fontSize = if (compact) 12.sp else 15.sp,
            color = InkSoft
        )
        if (reminder != null) {
            Surface(
                shape = RoundedCornerShape(if (compact) 10.dp else 12.dp),
                color = HoneySoft,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = reminder,
                    fontFamily = Nunito,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = textSize,
                    color = HoneyInk,
                    modifier = Modifier.padding(
                        horizontal = if (compact) 8.dp else 12.dp,
                        vertical = if (compact) 6.dp else 8.dp
                    )
                )
            }
        }
        if (message.isNotEmpty()) {
            Text(
                text = message,
                fontFamily = Nunito,
                fontWeight = FontWeight.SemiBold,
                fontSize = textSize,
                color = if (isError) Terracotta else Sage
            )
        }
        val saveDownloadsButton: @Composable (Modifier) -> Unit = { modifier ->
            Button(
                onClick = {
                    val canWrite = Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q ||
                        ContextCompat.checkSelfPermission(context, Manifest.permission.WRITE_EXTERNAL_STORAGE) ==
                        PackageManager.PERMISSION_GRANTED
                    if (canWrite) {
                        startDownloadsSave()
                    } else {
                        downloadsPermissionLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
                    }
                },
                enabled = !busy,
                shape = buttonShape,
                colors = ButtonDefaults.buttonColors(containerColor = Sage, contentColor = Ivory),
                contentPadding = smallPadding,
                modifier = modifier
            ) {
                Text(text = "Save to Downloads", fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = textSize)
            }
        }
        val saveButton: @Composable (Modifier) -> Unit = { modifier ->
            OutlinedButton(
                onClick = { exportLauncher.launch("learning-words-backup.zip") },
                enabled = !busy,
                shape = buttonShape,
                border = BorderStroke(1.5.dp, Line),
                contentPadding = smallPadding,
                modifier = modifier
            ) {
                Text(text = "Save backup", fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = textSize, color = Ink)
            }
        }
        val restoreButton: @Composable (Modifier) -> Unit = { modifier ->
            OutlinedButton(
                onClick = { importLauncher.launch(arrayOf("application/zip", "application/x-zip-compressed", "application/octet-stream")) },
                enabled = !busy,
                shape = buttonShape,
                border = BorderStroke(1.5.dp, Line),
                contentPadding = smallPadding,
                modifier = modifier
            ) {
                Text(text = "Restore backup", fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = textSize, color = Ink)
            }
        }
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(if (compact) 6.dp else 8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            val buttonModifier = if (compact) Modifier.fillMaxWidth() else Modifier
            saveDownloadsButton(buttonModifier)
            saveButton(buttonModifier)
            restoreButton(buttonModifier)
        }
    }

    pendingRestore?.let { request ->
        val preview = request.preview
        val currentPhotos = viewModel.customWords.count { it.photoPath != null }
        val dialogCompact = useCompactDialog()
        val buttonModifier = if (dialogCompact) Modifier.fillMaxWidth() else Modifier
        val buttonPadding = if (dialogCompact) PaddingValues(vertical = 4.dp, horizontal = 12.dp) else ButtonDefaults.TextButtonContentPadding
        val bodySize = if (dialogCompact) 14.sp else 15.sp
        CompactAlertDialog(
            onDismissRequest = { pendingRestore = null },
            title = "Restore from backup?",
            confirmButton = {
                Button(
                    onClick = {
                        pendingRestore = null
                        busy = true
                        message = ""
                        viewModel.importBackup(request.uri) { result ->
                            showResult(result, { "Backup restored: ${it.wordCount} words and ${it.photoCount} photos." }, "Could not read this file. Choose a Learning Words backup file.")
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = buttonPadding,
                    colors = ButtonDefaults.buttonColors(containerColor = Sage, contentColor = Ivory),
                    modifier = buttonModifier
                ) {
                    Text(text = "Restore", fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = if (dialogCompact) 14.sp else 16.sp)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { pendingRestore = null },
                    contentPadding = buttonPadding,
                    modifier = buttonModifier
                ) {
                    Text(text = "Cancel", fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = if (dialogCompact) 14.sp else 16.sp, color = InkSoft)
                }
            }
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "This file has ${preview.wordCount} words, ${preview.photoCount} photos, and ${preview.categoryCount} categories.",
                    fontFamily = Nunito,
                    fontWeight = FontWeight.Bold,
                    fontSize = bodySize,
                    color = Ink
                )
                Text(
                    text = "Your board has ${viewModel.customWords.size} words and $currentPhotos photos now.",
                    fontFamily = Nunito,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = bodySize,
                    color = InkSoft
                )
                Text(
                    text = "Restoring replaces your current words, photos, and voice and board settings. This cannot be undone.",
                    fontFamily = Nunito,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = bodySize,
                    color = InkSoft
                )
            }
        }
    }
}

@Composable
private fun SettingsCard(
    title: String,
    emoji: String,
    compact: Boolean,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        shape = RoundedCornerShape(if (compact) 14.dp else 24.dp),
        color = Ivory,
        border = BorderStroke(1.dp, Line),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(if (compact) 10.dp else 16.dp),
            verticalArrangement = Arrangement.spacedBy(if (compact) 8.dp else 10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clearAndSetSemantics {
                    contentDescription = title
                    heading()
                }
            ) {
                Text(
                    text = emoji,
                    fontSize = if (compact) 15.sp else 18.sp
                )
                Spacer(Modifier.width(if (compact) 4.dp else 8.dp))
                Text(
                    text = title,
                    fontFamily = if (compact) Nunito else null,
                    fontWeight = if (compact) FontWeight.ExtraBold else null,
                    fontSize = if (compact) 14.sp else androidx.compose.material3.MaterialTheme.typography.titleMedium.fontSize,
                    color = Ink
                )
            }
            content()
        }
    }
}

@Composable
private fun SliderRow(
    label: String,
    leftHint: String,
    rightHint: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onChange: (Float) -> Unit
) {
    Column {
        Text(
            text = label,
            fontFamily = Nunito,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            color = Ink,
            modifier = Modifier.clearAndSetSemantics { }
        )
        Slider(
            value = value.coerceIn(range.start, range.endInclusive),
            onValueChange = onChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = Sage,
                activeTrackColor = Sage,
                inactiveTrackColor = Line
            ),
            modifier = Modifier.semantics { contentDescription = label }
        )
        Row {
            Text(
                text = leftHint,
                fontFamily = Nunito,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.sp,
                color = InkSoft,
                modifier = Modifier
                    .weight(1f)
                    .clearAndSetSemantics { }
            )
            Text(
                text = rightHint,
                fontFamily = Nunito,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.sp,
                color = InkSoft,
                modifier = Modifier.clearAndSetSemantics { }
            )
        }
    }
}

private fun shownBuiltInCount(settings: AppSettings): Int =
    BoardContent.all.count { !settings.hides(it) }

@Composable
private fun sageSwitchColors() = SwitchDefaults.colors(
    checkedThumbColor = Ivory,
    checkedTrackColor = Sage,
    uncheckedThumbColor = Ivory,
    uncheckedTrackColor = Color(0xFFDCD3C2),
    uncheckedBorderColor = Line
)

@Composable
private fun SwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onChange: (Boolean) -> Unit,
    compact: Boolean
) {
    if (compact) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .toggleable(
                    value = checked,
                    role = Role.Switch,
                    onValueChange = onChange
                )
                .padding(vertical = 4.dp)
        ) {
            Text(
                text = title,
                fontFamily = Nunito,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = Ink
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = subtitle,
                fontFamily = Nunito,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.sp,
                color = InkSoft
            )
            Spacer(Modifier.height(4.dp))
            Switch(
                checked = checked,
                onCheckedChange = null,
                colors = sageSwitchColors()
            )
        }
    } else {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .toggleable(
                    value = checked,
                    role = Role.Switch,
                    onValueChange = onChange
                )
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontFamily = Nunito,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = Ink
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    fontFamily = Nunito,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    color = InkSoft
                )
            }
            Spacer(Modifier.width(10.dp))
            Switch(
                checked = checked,
                onCheckedChange = null,
                colors = sageSwitchColors()
            )
        }
    }
}

@Composable
private fun VoicePickerDialog(
    voices: List<VoiceOption>,
    current: String?,
    onSelect: (String?) -> Unit,
    onDismiss: () -> Unit
) {
    val dialogCompact = useCompactDialog()
    val buttonModifier = if (dialogCompact) Modifier.fillMaxWidth() else Modifier
    val buttonPadding = if (dialogCompact) PaddingValues(vertical = 4.dp, horizontal = 12.dp) else ButtonDefaults.TextButtonContentPadding
    CompactAlertDialog(
        onDismissRequest = onDismiss,
        title = "Choose a voice",
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                contentPadding = buttonPadding,
                modifier = buttonModifier
            ) {
                Text(text = "Close", fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = if (dialogCompact) 14.sp else 16.sp, color = InkSoft)
            }
        }
    ) {
        if (voices.isEmpty()) {
            Text(
                text = "No other English voices were found on this device. You can install more voices in the device's text-to-speech settings.",
                fontFamily = Nunito,
                fontWeight = FontWeight.SemiBold,
                fontSize = if (dialogCompact) 14.sp else 15.sp,
                color = InkSoft,
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState())
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxWidth().weight(1f, fill = false),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                item {
                    VoiceRow(
                        label = "Device default voice",
                        sublabel = "Best choice for most families",
                        selected = current == null,
                        onClick = { onSelect(null) }
                    )
                }
                items(voices, key = { it.name }) { voice ->
                    VoiceRow(
                        label = voice.label,
                        sublabel = voice.sublabel,
                        selected = current == voice.name,
                        onClick = { onSelect(voice.name) }
                    )
                }
            }
        }
    }
}

@Composable
private fun VoiceRow(
    label: String,
    sublabel: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .selectable(
                selected = selected,
                onClick = onClick,
                role = Role.RadioButton
            )
            .padding(vertical = 8.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(
            selected = selected,
            onClick = null,
            colors = RadioButtonDefaults.colors(selectedColor = Sage)
        )
        Spacer(Modifier.width(8.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                fontFamily = Nunito,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = Ink
            )
            Text(
                text = sublabel,
                fontFamily = Nunito,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                color = InkSoft
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BoardWordsDialog(viewModel: MainViewModel, onDismiss: () -> Unit) {
    val settings = viewModel.settings
    val hiddenCategories = settings.hiddenCategories
    val hiddenWords = settings.hiddenWords
    val shown = shownBuiltInCount(settings)
    val dialogCompact = useCompactDialog()
    val buttonModifier = if (dialogCompact) Modifier.fillMaxWidth() else Modifier
    val buttonPadding = if (dialogCompact) PaddingValues(vertical = 4.dp, horizontal = 12.dp) else ButtonDefaults.TextButtonContentPadding
    CompactAlertDialog(
        onDismissRequest = onDismiss,
        title = "Choose board words",
        confirmButton = {
            if (hiddenCategories.isNotEmpty() || hiddenWords.isNotEmpty()) {
                TextButton(
                    onClick = viewModel::showAllBoardWords,
                    contentPadding = buttonPadding,
                    modifier = buttonModifier
                ) {
                    Text(
                        text = "Show all words",
                        fontFamily = Nunito,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (dialogCompact) 14.sp else 16.sp,
                        color = Sage
                    )
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                contentPadding = buttonPadding,
                modifier = buttonModifier
            ) {
                Text(text = "Close", fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = if (dialogCompact) 14.sp else 16.sp, color = InkSoft)
            }
        }
    ) {
            LazyColumn(
                modifier = Modifier.fillMaxWidth().weight(1f, fill = false),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Text(
                        text = "$shown of ${BoardContent.all.size} built-in words and phrases show on the board. Turn a category off to hide all its words, or tap a word to hide just that word.",
                        fontFamily = Nunito,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = if (dialogCompact) 12.sp else 13.sp,
                        color = InkSoft
                    )
                }
                items(BoardContent.hideableCategories, key = { it.id }) { category ->
                        val categoryHidden = category.id in hiddenCategories
                        val words = BoardContent.symbolsFor(category.id)
                        val categoryShown = if (categoryHidden) 0 else words.count { it.id !in hiddenWords }
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(Oat)
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .toggleable(
                                        value = !categoryHidden,
                                        role = Role.Switch,
                                        onValueChange = { checked ->
                                            viewModel.setCategoryHidden(category.id, !checked)
                                        }
                                    ),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = category.emoji,
                                    fontSize = 18.sp,
                                    modifier = Modifier.clearAndSetSemantics { }
                                )
                                Spacer(Modifier.width(6.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = category.title,
                                        fontFamily = Nunito,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = Ink
                                    )
                                    Text(
                                        text = "$categoryShown of ${words.size} shown",
                                        fontFamily = Nunito,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 12.sp,
                                        color = InkSoft
                                    )
                                }
                                Switch(
                                    checked = !categoryHidden,
                                    onCheckedChange = null,
                                    colors = sageSwitchColors()
                                )
                            }
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                words.forEach { word ->
                                    val hidden = word.id in hiddenWords
                                    Surface(
                                        onClick = { viewModel.setWordHidden(word.id, !hidden) },
                                        enabled = !categoryHidden,
                                        shape = RoundedCornerShape(50),
                                        color = if (hidden) Oat else Ivory,
                                        border = BorderStroke(1.dp, Line),
                                        modifier = Modifier.alpha(if (categoryHidden || hidden) 0.45f else 1f)
                                    ) {
                                        Text(
                                            text = "${word.emoji} ${word.label}",
                                            fontFamily = Nunito,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 12.sp,
                                            color = if (hidden) InkSoft else Ink,
                                            textDecoration = if (hidden) TextDecoration.LineThrough else null,
                                            modifier = Modifier
                                                .clearAndSetSemantics { contentDescription = word.label }
                                                .padding(horizontal = 9.dp, vertical = 5.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
            }
    }
}
