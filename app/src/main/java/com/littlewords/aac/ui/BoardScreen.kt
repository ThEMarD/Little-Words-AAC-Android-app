package com.littlewords.aac.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.traversalIndex
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.littlewords.aac.MainViewModel
import com.littlewords.aac.data.AacSymbol
import com.littlewords.aac.data.BoardCategory
import com.littlewords.aac.data.CATEGORY_MINE
import com.littlewords.aac.data.RecentSentence
import com.littlewords.aac.data.SymbolKind
import kotlin.math.roundToInt
import kotlin.math.sqrt

// Narrow panes above the one-column limit use a compact sentence bar
// (small pills, dense chips, and tighter buttons) so the controls fit.
private val CompactSentenceBarWidth = 320.dp

// Smallest font size the compact Recent sentences rows shrink to.
private val MinRowTextSize = 8.sp

@Composable
fun BoardScreen(viewModel: MainViewModel, onOpenParent: () -> Unit) {
    val symbols = viewModel.selectedSymbols()
    val paneSize = LocalPaneSize.current
    val widthDp = paneSize.width
    val heightDp = paneSize.height
    val isTablet = LocalConfiguration.current.smallestScreenWidthDp >= 600
    var showRecent by remember { mutableStateOf(false) }
    val openRecent: () -> Unit = { showRecent = true }
    // Short windows (landscape phones, 7-inch tablets and half-screen
    // split-screen) use the side panel, so the grid keeps at least two rows.
    val useSidePanel = heightDp < 640.dp
    // Very narrow panes (split-screen at its minimum width) use one column:
    // small header, sentence box, buttons, emoji chips and the card grid.
    val narrowPanel = widthDp < NarrowPaneWidth
    val compactTopBar = widthDp < CompactPaneWidth
    val compactSentenceBar = widthDp < CompactSentenceBarWidth
    // Narrow side panels shrink so the grid still gets at least two columns.
    val compactPanel = useSidePanel && widthDp < 700.dp
    // Tiny panes (split-screen at its minimum height) hide the brand row and
    // category rail, put the sentence box and lock in one row, and put the
    // buttons in one row.
    val tinyPanel = heightDp < 240.dp
    // Short panes below half-screen need tighter spacing.
    val densePanel = compactPanel && !tinyPanel && heightDp < 330.dp
    val panelWidth = when {
        tinyPanel -> (widthDp.value * 0.48f).coerceIn(170f, 240f).dp
        compactPanel -> (widthDp.value * 0.42f).coerceAtLeast(170f).dp
        else -> 300.dp
    }
    // Full board view fits all words on one screen. It is for tablets and for
    // the full-screen layout only.
    val fullBoardActive = isTablet && viewModel.settings.fullBoardView && !narrowPanel && !useSidePanel
    // AacApp sets a 0 dp minimum touch size for narrow panes.
    val minTouch = if (tinyPanel) 0.dp else LocalMinimumInteractiveComponentSize.current
    CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides minTouch) {
        if (narrowPanel) {
            NarrowBoard(
                viewModel = viewModel,
                symbols = symbols,
                onOpenParent = onOpenParent,
                onOpenRecent = openRecent
            )
        } else if (useSidePanel) {
            Row(modifier = Modifier.fillMaxSize().background(Oat)) {
                SentenceSidePanel(
                    viewModel = viewModel,
                    onOpenParent = onOpenParent,
                    onOpenRecent = openRecent,
                    compact = compactPanel,
                    dense = densePanel,
                    tiny = tinyPanel,
                    modifier = Modifier
                        .width(panelWidth)
                        .fillMaxHeight()
                )
                BoardBody(
                    viewModel = viewModel,
                    symbols = symbols,
                    onOpenParent = onOpenParent,
                    compact = compactPanel,
                    dense = densePanel,
                    tiny = tinyPanel,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                )
            }
        } else {
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = Oat,
                topBar = {
                    BoardTopBar(
                        onOpenParent = onOpenParent,
                        showFullBoardToggle = isTablet,
                        fullBoardView = fullBoardActive,
                        compact = compactTopBar,
                        onToggleFullBoard = { viewModel.setFullBoardView(!viewModel.settings.fullBoardView) }
                    )
                },
                bottomBar = {
                    SentenceBar(
                        sentence = viewModel.sentence,
                        isSpeaking = viewModel.speech.isSpeaking,
                        canUndo = viewModel.canUndo,
                        onUndo = viewModel::undo,
                        onOpenRecent = openRecent,
                        onRemove = viewModel::removeWordAt,
                        onBackspace = viewModel::backspace,
                        onClear = viewModel::clearSentence,
                        onSpeak = viewModel::speakSentence,
                        onStop = viewModel::stopSpeech,
                        compact = compactSentenceBar
                    )
                }
            ) { innerPadding ->
                if (fullBoardActive) {
                    FullBoardGrid(
                        symbols = viewModel.allSymbols(),
                        onSymbolTapped = viewModel::onSymbolTapped,
                        modifier = Modifier
                            .padding(innerPadding)
                            .fillMaxSize()
                    )
                } else {
                    BoardBody(
                        viewModel = viewModel,
                        symbols = symbols,
                        onOpenParent = onOpenParent,
                        compact = false,
                        modifier = Modifier
                            .padding(innerPadding)
                            .fillMaxSize()
                    )
                }
            }
        }
    }
    if (showRecent) {
        RecentSentencesDialog(
            viewModel = viewModel,
            onDismiss = { showRecent = false },
            compact = compactSentenceBar
        )
    }
}

@Composable
private fun NarrowBoard(
    viewModel: MainViewModel,
    symbols: List<AacSymbol>,
    onOpenParent: () -> Unit,
    onOpenRecent: () -> Unit
) {
    val hasWords = viewModel.sentence.isNotEmpty()
    val isSpeaking = viewModel.speech.isSpeaking
    val big = viewModel.settings.bigButtons
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Oat)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 4.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BrandMark(size = 24.dp)
            Spacer(Modifier.weight(1f))
            LockIconButton(onClick = onOpenParent, color = Ivory)
        }
        SentenceHistoryButtons(
            canUndo = viewModel.canUndo,
            onUndo = viewModel::undo,
            onOpenRecent = onOpenRecent,
            small = true,
            modifier = Modifier.align(Alignment.End)
        )
        SentenceBoxContent(
            sentence = viewModel.sentence,
            onRemove = viewModel::removeWordAt,
            compact = true,
            dense = true,
            tiny = true,
            modifier = Modifier
                .fillMaxWidth()
                .height(118.dp)
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            BackspaceButton(
                enabled = hasWords,
                onClick = viewModel::backspace,
                modifier = Modifier.weight(1f),
                tiny = true
            )
            ClearButton(
                enabled = hasWords,
                onClick = viewModel::clearSentence,
                modifier = Modifier.weight(1f),
                tiny = true
            )
        }
        SpeakButton(
            isSpeaking = isSpeaking,
            enabled = hasWords || isSpeaking,
            onSpeak = viewModel::speakSentence,
            onStop = viewModel::stopSpeech,
            modifier = Modifier.fillMaxWidth(),
            tiny = true
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (viewModel.showQuickCore) {
                QuickCoreButton(
                    active = viewModel.quickCoreActive,
                    returnCategory = viewModel.selectedCategory,
                    onClick = viewModel::toggleQuickCore,
                    iconOnly = true
                )
            }
            LazyRow(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                contentPadding = PaddingValues(vertical = 1.dp)
            ) {
                itemsIndexed(viewModel.categories, key = { _, category -> category.id }) { _, category ->
                    val isSelected = !viewModel.quickCoreActive && category.id == viewModel.selectedCategoryId
                    val palette = paletteFor(category.id)
                    Surface(
                        onClick = { viewModel.selectCategory(category.id) },
                        shape = RoundedCornerShape(50),
                        color = if (isSelected) palette.accent else Ivory,
                        contentColor = if (isSelected) Ivory else Ink,
                        border = if (isSelected) null else BorderStroke(1.dp, Line),
                        modifier = Modifier.semantics {
                            contentDescription = category.title
                            selected = isSelected
                        }
                    ) {
                        Box(
                            modifier = Modifier.size(36.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = category.emoji,
                                fontSize = 17.sp,
                                modifier = Modifier.clearAndSetSemantics { }
                            )
                        }
                    }
                }
            }
        }
        if (symbols.isEmpty()) {
            EmptyMyWords(
                onOpenParent = onOpenParent,
                myWords = !viewModel.quickCoreActive && viewModel.selectedCategoryId == CATEGORY_MINE,
                customCategory = !viewModel.quickCoreActive &&
                    viewModel.customCategories.any { it.id == viewModel.selectedCategoryId }
            )
        } else {
            val gridState = rememberLazyGridState()
            Box(modifier = Modifier.fillMaxSize()) {
                LazyVerticalGrid(
                    state = gridState,
                    columns = GridCells.Adaptive(minSize = if (big) 100.dp else 92.dp),
                    contentPadding = PaddingValues(start = 4.dp, top = 2.dp, end = 7.dp, bottom = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(symbols, key = { it.id }) { symbol ->
                        WordCard(
                            symbol = symbol,
                            palette = paletteFor(symbol.categoryId),
                            big = big,
                            tiny = true,
                            onClick = { viewModel.onSymbolTapped(symbol) }
                        )
                    }
                }
                VerticalScrollBar(
                    state = gridState,
                    inset = 1.dp,
                    thickness = 3.dp,
                    verticalInset = 2.dp,
                    modifier = Modifier.matchParentSize()
                )
            }
        }
    }
}

@Composable
private fun LockIconButton(onClick: () -> Unit, color: Color, modifier: Modifier = Modifier) {
    Surface(
        onClick = onClick,
        modifier = modifier.semantics { contentDescription = "Grown-ups" },
        shape = RoundedCornerShape(50),
        color = color,
        border = BorderStroke(1.dp, Line)
    ) {
        Box(
            modifier = Modifier.size(36.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Lock,
                contentDescription = null,
                tint = InkSoft,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SentenceSidePanel(
    viewModel: MainViewModel,
    onOpenParent: () -> Unit,
    onOpenRecent: () -> Unit,
    compact: Boolean,
    dense: Boolean,
    tiny: Boolean,
    modifier: Modifier = Modifier
) {
    val sentence = viewModel.sentence
    val hasWords = sentence.isNotEmpty()
    val isSpeaking = viewModel.speech.isSpeaking

    Surface(
        modifier = modifier,
        color = Ivory,
        shadowElevation = 10.dp,
        shape = RoundedCornerShape(topEnd = 28.dp, bottomEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(
                    horizontal = if (tiny) 6.dp else if (compact) 10.dp else 14.dp,
                    vertical = if (tiny) 2.dp else if (dense) 8.dp else if (compact) 10.dp else 12.dp
                ),
            verticalArrangement = Arrangement.spacedBy(
                if (tiny) 3.dp else if (dense) 6.dp else if (compact) 8.dp else 10.dp
            )
        ) {
            if (!tiny) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BrandMark(size = 32.dp)
                    if (compact) {
                        Spacer(Modifier.weight(1f))
                    } else {
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Learning Words",
                            fontFamily = Nunito,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 17.sp,
                            color = Ink,
                            maxLines = 1,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Surface(
                        onClick = onOpenParent,
                        shape = RoundedCornerShape(50),
                        color = Oat,
                        border = BorderStroke(1.dp, Line)
                    ) {
                        Row(
                            modifier = Modifier.padding(
                                horizontal = if (compact) 8.dp else 10.dp,
                                vertical = if (compact) 6.dp else 7.dp
                            ),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Lock,
                                contentDescription = null,
                                tint = InkSoft,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Grown-ups",
                                fontFamily = Nunito,
                                fontWeight = FontWeight.Bold,
                                fontSize = if (compact) 12.sp else 13.sp,
                                color = Ink
                            )
                        }
                    }
                }
            }
            if (!dense && !tiny) {
                SentenceHeader(
                    isSpeaking = isSpeaking,
                    canUndo = viewModel.canUndo,
                    onUndo = viewModel::undo,
                    onOpenRecent = onOpenRecent,
                    compact = compact
                )
            } else {
                SentenceHistoryButtons(
                    canUndo = viewModel.canUndo,
                    onUndo = viewModel::undo,
                    onOpenRecent = onOpenRecent,
                    small = true,
                    modifier = Modifier.align(Alignment.End)
                )
            }
            if (tiny) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    SentenceBoxContent(
                        sentence = sentence,
                        onRemove = viewModel::removeWordAt,
                        compact = true,
                        dense = true,
                        tiny = true,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                    LockIconButton(onClick = onOpenParent, color = Oat)
                }
            } else {
                SentenceBoxContent(
                    sentence = sentence,
                    onRemove = viewModel::removeWordAt,
                    compact = compact,
                    dense = dense,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                )
            }
            if (tiny) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BackspaceButton(
                        enabled = hasWords,
                        onClick = viewModel::backspace,
                        modifier = Modifier.width(42.dp),
                        tiny = true
                    )
                    ClearButton(
                        enabled = hasWords,
                        onClick = viewModel::clearSentence,
                        modifier = Modifier.width(54.dp),
                        tiny = true
                    )
                    SpeakButton(
                        isSpeaking = isSpeaking,
                        enabled = hasWords || isSpeaking,
                        onSpeak = viewModel::speakSentence,
                        onStop = viewModel::stopSpeech,
                        modifier = Modifier.weight(1f),
                        tiny = true
                    )
                }
            } else if (compact) {
                Column(verticalArrangement = Arrangement.spacedBy(if (dense) 6.dp else 8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        BackspaceButton(
                            enabled = hasWords,
                            onClick = viewModel::backspace,
                            modifier = Modifier.weight(1f),
                            dense = dense
                        )
                        ClearButton(
                            enabled = hasWords,
                            onClick = viewModel::clearSentence,
                            modifier = Modifier.weight(1f),
                            dense = dense
                        )
                    }
                    SpeakButton(
                        isSpeaking = isSpeaking,
                        enabled = hasWords || isSpeaking,
                        onSpeak = viewModel::speakSentence,
                        onStop = viewModel::stopSpeech,
                        modifier = Modifier.fillMaxWidth(),
                        dense = dense
                    )
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BackspaceButton(
                        enabled = hasWords,
                        onClick = viewModel::backspace
                    )
                    ClearButton(
                        enabled = hasWords,
                        onClick = viewModel::clearSentence
                    )
                    SpeakButton(
                        isSpeaking = isSpeaking,
                        enabled = hasWords || isSpeaking,
                        onSpeak = viewModel::speakSentence,
                        onStop = viewModel::stopSpeech,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SentenceBoxContent(
    sentence: List<AacSymbol>,
    onRemove: (Int) -> Unit,
    compact: Boolean,
    dense: Boolean,
    modifier: Modifier = Modifier,
    tiny: Boolean = false
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(Oat)
    ) {
        if (sentence.isEmpty()) {
            Text(
                text = "Tap pictures to build a sentence.",
                fontFamily = Nunito,
                fontWeight = FontWeight.SemiBold,
                fontSize = if (tiny) 11.sp else 14.sp,
                color = InkSoft,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = if (tiny) 6.dp else 12.dp)
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(if (tiny) 2.dp else if (dense) 4.dp else if (compact) 6.dp else 8.dp)
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(if (dense) 4.dp else 6.dp),
                    verticalArrangement = Arrangement.spacedBy(if (dense) 4.dp else 6.dp)
                ) {
                    sentence.forEachIndexed { index, word ->
                        SentenceChip(
                            word = word,
                            onClick = { onRemove(index) },
                            compact = compact,
                            dense = dense
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FullBoardGrid(
    symbols: List<AacSymbol>,
    onSymbolTapped: (AacSymbol) -> Unit,
    modifier: Modifier = Modifier
) {
    if (symbols.isEmpty()) return
    val gap = 2.dp
    BoxWithConstraints(
        modifier = modifier.padding(horizontal = 4.dp, vertical = 2.dp)
    ) {
        val columns = sqrt(symbols.size * (maxWidth.value / maxHeight.value) / 1.55f)
            .roundToInt()
            .coerceIn(1, symbols.size)
        val rows = (symbols.size + columns - 1) / columns
        val cellHeight = (maxHeight - gap * (rows - 1)) / rows
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(gap)
        ) {
            symbols.chunked(columns).forEach { rowSymbols ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(gap)
                ) {
                    rowSymbols.forEach { symbol ->
                        FullBoardCard(
                            symbol = symbol,
                            palette = paletteFor(symbol.categoryId),
                            cellHeight = cellHeight,
                            onClick = { onSymbolTapped(symbol) },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                    }
                    repeat(columns - rowSymbols.size) {
                        Spacer(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FullBoardCard(
    symbol: AacSymbol,
    palette: CardPalette,
    cellHeight: Dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isPhrase = symbol.kind == SymbolKind.Phrase
    val emojiSize = (cellHeight.value * if (isPhrase) 0.32f else 0.42f).coerceIn(12f, 26f)
    val labelSize = (cellHeight.value * if (isPhrase) 0.18f else 0.19f).coerceIn(7f, 11f)
    val visualSize = (cellHeight.value * if (isPhrase) 0.40f else 0.50f).coerceIn(14f, 34f).dp

    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = palette.background,
        border = BorderStroke(
            width = 1.dp,
            color = palette.accent.copy(alpha = if (isPhrase) 0.55f else 0.22f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(1.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier.size(visualSize),
                contentAlignment = Alignment.Center
            ) {
                SymbolVisual(
                    symbol = symbol,
                    emojiSize = emojiSize.roundToInt(),
                    corner = 4.dp,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Text(
                text = symbol.label,
                style = TextStyle(
                    fontFamily = Nunito,
                    fontWeight = FontWeight.Bold,
                    fontSize = labelSize.sp,
                    lineHeight = (labelSize * 1.1f).sp,
                    platformStyle = PlatformTextStyle(includeFontPadding = false)
                ),
                color = Ink,
                textAlign = TextAlign.Center,
                maxLines = if (isPhrase) 2 else 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun VerticalScrollBar(
    state: LazyGridState,
    inset: Dp,
    thickness: Dp,
    verticalInset: Dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val info = state.layoutInfo
        val items = info.visibleItemsInfo
        val total = info.totalItemsCount
        if (items.isEmpty() || !state.canScrollForward && !state.canScrollBackward) return@Canvas
        val rowOffsets = items.map { it.offset.y }.distinct().sorted()
        val columns = items.groupingBy { it.offset.y }.eachCount().values.maxOrNull()?.coerceAtLeast(1) ?: 1
        val rows = (total + columns - 1) / columns
        val rowPitch = if (rowOffsets.size > 1) {
            rowOffsets.zipWithNext { a, b -> b - a }.minOrNull()?.coerceAtLeast(1) ?: 1
        } else {
            items.first().size.height.coerceAtLeast(1)
        }
        val visibleRows = (info.viewportSize.height / rowPitch.toFloat())
            .coerceIn(1f, rows.toFloat())
        val maxFirstRow = (rows - visibleRows).coerceAtLeast(1f)
        val firstRow = state.firstVisibleItemIndex / columns
        val rowOffset = (state.firstVisibleItemScrollOffset / rowPitch.toFloat()).coerceIn(0f, 1f)
        val progress = ((firstRow + rowOffset) / maxFirstRow).coerceIn(0f, 1f)
        val width = thickness.toPx()
        val x = size.width - inset.toPx() - width
        val top = verticalInset.toPx()
        val trackHeight = size.height - top - verticalInset.toPx()
        if (trackHeight <= 0f) return@Canvas
        val corner = CornerRadius(width / 2f, width / 2f)
        drawRoundRect(
            color = Sage.copy(alpha = 0.14f),
            topLeft = Offset(x, top),
            size = Size(width, trackHeight),
            cornerRadius = corner
        )
        val thumbHeight = (trackHeight * visibleRows / rows)
            .coerceAtLeast(minOf(24.dp.toPx(), trackHeight))
            .coerceAtMost(trackHeight)
        drawRoundRect(
            color = Sage.copy(alpha = 0.55f),
            topLeft = Offset(x, top + (trackHeight - thumbHeight) * progress),
            size = Size(width, thumbHeight),
            cornerRadius = corner
        )
    }
}

@Composable
private fun BoardBody(
    viewModel: MainViewModel,
    symbols: List<AacSymbol>,
    onOpenParent: () -> Unit,
    compact: Boolean,
    dense: Boolean = false,
    tiny: Boolean = false,
    modifier: Modifier = Modifier
) {
    val settings = viewModel.settings
    val speech = viewModel.speech

    Column(modifier = modifier) {
        if (speech.unavailable && !tiny) {
            Surface(
                onClick = { speech.retryIfUnavailable() },
                shape = RoundedCornerShape(16.dp),
                color = TerracottaSoft,
                modifier = Modifier
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "The voice is not ready on this device.",
                        fontFamily = Nunito,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = Terracotta,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "Try again",
                        fontFamily = Nunito,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp,
                        color = Terracotta
                    )
                }
            }
        }

        if (viewModel.showBackupTip && !tiny) {
            BackupTip(onDismiss = viewModel::dismissBackupTip)
        }

        if (!tiny) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = if (compact) 8.dp else 16.dp, top = 4.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(if (compact) 6.dp else 8.dp)
            ) {
                if (viewModel.showQuickCore) {
                    QuickCoreButton(
                        active = viewModel.quickCoreActive,
                        returnCategory = viewModel.selectedCategory,
                        onClick = viewModel::toggleQuickCore,
                        compact = compact
                    )
                }
                CategoryRail(
                    categories = viewModel.categories,
                    selectedId = if (viewModel.quickCoreActive) null else viewModel.selectedCategoryId,
                    onSelect = viewModel::selectCategory,
                    compact = compact,
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(end = if (compact) 8.dp else 16.dp)
                )
            }
        } else if (viewModel.quickCoreActive) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                QuickCoreButton(
                    active = true,
                    returnCategory = viewModel.selectedCategory,
                    onClick = viewModel::toggleQuickCore,
                    iconOnly = true
                )
            }
        }

        if (symbols.isEmpty()) {
            EmptyMyWords(
                onOpenParent = onOpenParent,
                myWords = !viewModel.quickCoreActive && viewModel.selectedCategoryId == CATEGORY_MINE,
                customCategory = !viewModel.quickCoreActive &&
                    viewModel.customCategories.any { it.id == viewModel.selectedCategoryId }
            )
        } else {
            val gridState = rememberLazyGridState()
            val edge = if (tiny) 6.dp else if (compact) 8.dp else 16.dp
            val gap = if (tiny) 6.dp else if (compact) 8.dp else 12.dp
            val minCell = when {
                tiny -> if (settings.bigButtons) 100.dp else 92.dp
                settings.bigButtons -> 148.dp
                compact -> 96.dp
                else -> 108.dp
            }
            Box(modifier = Modifier.fillMaxSize()) {
                LazyVerticalGrid(
                    state = gridState,
                    columns = GridCells.Adaptive(minSize = minCell),
                    contentPadding = PaddingValues(
                        start = edge,
                        end = edge,
                        top = if (tiny) 4.dp else 12.dp,
                        bottom = if (tiny) 4.dp else 20.dp
                    ),
                    horizontalArrangement = Arrangement.spacedBy(gap),
                    verticalArrangement = Arrangement.spacedBy(gap),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(symbols, key = { it.id }) { symbol ->
                        WordCard(
                            symbol = symbol,
                            palette = paletteFor(symbol.categoryId),
                            big = settings.bigButtons,
                            dense = dense,
                            tiny = tiny,
                            onClick = { viewModel.onSymbolTapped(symbol) }
                        )
                    }
                }
                VerticalScrollBar(
                    state = gridState,
                    inset = if (tiny) 1.dp else if (compact) 2.dp else 5.dp,
                    thickness = if (tiny) 3.dp else if (compact) 4.dp else 5.dp,
                    verticalInset = if (tiny) 2.dp else 8.dp,
                    modifier = Modifier.matchParentSize()
                )
            }
        }
    }
}

@Composable
private fun BackupTip(onDismiss: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = HoneySoft,
        modifier = Modifier
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "💾 Tip: Save a backup so you do not lose your words, photos, and settings. Open Grown-ups, then Voice & board, then Backup.",
                fontFamily = Nunito,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = HoneyInk,
                modifier = Modifier.weight(1f)
            )
            TextButton(onClick = onDismiss) {
                Text(
                    text = "Got it",
                    fontFamily = Nunito,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp,
                    color = HoneyInk
                )
            }
        }
    }
}

@Composable
private fun BoardTopBar(
    onOpenParent: () -> Unit,
    showFullBoardToggle: Boolean,
    fullBoardView: Boolean,
    compact: Boolean,
    onToggleFullBoard: () -> Unit
) {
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
                    start = if (compact) 8.dp else 16.dp,
                    end = if (compact) 8.dp else 16.dp,
                    top = if (compact) 6.dp else 10.dp,
                    bottom = if (compact) 6.dp else 8.dp
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BrandMark(size = if (compact) 32.dp else 40.dp)
            if (compact) {
                Spacer(Modifier.weight(1f))
            } else {
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Learning Words",
                        fontFamily = Nunito,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 20.sp,
                        color = Ink
                    )
                    Text(
                        text = "Tap a picture to talk",
                        fontFamily = Nunito,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        color = InkSoft
                    )
                }
            }
            if (showFullBoardToggle) {
                Surface(
                    onClick = onToggleFullBoard,
                    shape = RoundedCornerShape(50),
                    color = if (fullBoardView) Sage else Ivory,
                    border = if (fullBoardView) null else BorderStroke(1.dp, Line),
                    modifier = Modifier.semantics { selected = fullBoardView }
                ) {
                    Row(
                        modifier = Modifier.padding(
                            horizontal = if (compact) 10.dp else 12.dp,
                            vertical = if (compact) 8.dp else 9.dp
                        ),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 6.dp)
                    ) {
                        Text(
                            text = "🗂️",
                            fontSize = if (compact) 13.sp else 14.sp,
                            modifier = Modifier.clearAndSetSemantics { }
                        )
                        Text(
                            text = "Full board view",
                            fontFamily = Nunito,
                            fontWeight = FontWeight.Bold,
                            fontSize = if (compact) 13.sp else 14.sp,
                            color = if (fullBoardView) Ivory else Ink
                        )
                    }
                }
                Spacer(Modifier.width(if (compact) 6.dp else 8.dp))
            }
            Surface(
                onClick = onOpenParent,
                shape = RoundedCornerShape(50),
                color = Ivory,
                border = BorderStroke(1.dp, Line)
            ) {
                Row(
                    modifier = Modifier.padding(
                        horizontal = if (compact) 10.dp else 14.dp,
                        vertical = if (compact) 8.dp else 9.dp
                    ),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = null,
                        tint = InkSoft,
                        modifier = Modifier.size(if (compact) 12.dp else 15.dp)
                    )
                    Text(
                        text = "Grown-ups",
                        fontFamily = Nunito,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (compact) 12.sp else 14.sp,
                        color = Ink
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickCoreButton(
    active: Boolean,
    returnCategory: BoardCategory?,
    onClick: () -> Unit,
    compact: Boolean = false,
    iconOnly: Boolean = false
) {
    val returnTitle = returnCategory?.title ?: "board"
    val description = if (active) "Back to $returnTitle" else "Core words"
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = if (active) SageSoft else Ivory,
        border = BorderStroke(if (active) 1.5.dp else 1.dp, if (active) Sage else Line),
        modifier = Modifier.semantics { contentDescription = description }
    ) {
        if (iconOnly) {
            Box(
                modifier = Modifier.size(36.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (active) "↩" else "🗣️",
                    fontSize = 17.sp,
                    modifier = Modifier.clearAndSetSemantics { }
                )
            }
        } else {
            Text(
                text = if (active) "↩ Back to $returnTitle" else "🗣️ Core words",
                fontFamily = Nunito,
                fontWeight = FontWeight.Bold,
                fontSize = if (compact) 13.sp else 15.sp,
                color = if (active) Sage else Ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .clearAndSetSemantics { }
                    .padding(
                        horizontal = if (compact) 10.dp else 14.dp,
                        vertical = if (compact) 7.dp else 9.dp
                    )
            )
        }
    }
}

@Composable
private fun CategoryRail(
    categories: List<BoardCategory>,
    selectedId: String?,
    onSelect: (String) -> Unit,
    compact: Boolean,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues
) {
    LazyRow(
        modifier = modifier,
        contentPadding = contentPadding,
        horizontalArrangement = Arrangement.spacedBy(if (compact) 6.dp else 8.dp)
    ) {
        itemsIndexed(categories, key = { _, category -> category.id }) { _, category ->
            val selected = category.id == selectedId
            val palette = paletteFor(category.id)
            Surface(
                onClick = { onSelect(category.id) },
                shape = RoundedCornerShape(50),
                color = if (selected) palette.accent else Ivory,
                contentColor = if (selected) Ivory else Ink,
                border = if (selected) null else BorderStroke(1.dp, Line),
                modifier = Modifier.semantics { this.selected = selected }
            ) {
                Row(
                    modifier = Modifier.padding(
                        horizontal = if (compact) 10.dp else 15.dp,
                        vertical = if (compact) 7.dp else 9.dp
                    ),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 6.dp)
                ) {
                    Text(
                        text = category.emoji,
                        fontSize = if (compact) 13.sp else 15.sp,
                        modifier = Modifier.clearAndSetSemantics { }
                    )
                    Text(
                        text = category.title,
                        fontFamily = Nunito,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (compact) 13.sp else 15.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun WordCard(
    symbol: AacSymbol,
    palette: CardPalette,
    big: Boolean,
    dense: Boolean = false,
    tiny: Boolean = false,
    onClick: () -> Unit
) {
    val isPhrase = symbol.kind == SymbolKind.Phrase
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.95f else 1f, label = "cardPress")

    val aspect = when {
        tiny -> if (big) 1.0f else if (isPhrase) 0.84f else 0.92f
        big -> if (dense) 1.3f else 1.0f
        isPhrase -> 0.84f
        else -> 0.92f
    }
    val visualSize = if (tiny) (if (big) 42.dp else 36.dp) else if (big) 68.dp else 56.dp
    val emojiSize = if (tiny) (if (big) 30 else 26) else if (big) 44 else 38
    val labelSize = if (tiny) {
        when {
            isPhrase && big -> 13.sp
            isPhrase -> 12.sp
            big -> 14.sp
            else -> 13.sp
        }
    } else {
        when {
            isPhrase && big -> 15.sp
            isPhrase -> 13.sp
            big -> 19.sp
            else -> 16.sp
        }
    }
    val maxLines = if (tiny) 2 else if (isPhrase) 3 else 2

    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(aspect)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
        shape = RoundedCornerShape(if (big) 26.dp else 22.dp),
        color = palette.background,
        border = BorderStroke(
            width = if (isPhrase) 1.5.dp else 1.dp,
            color = palette.accent.copy(alpha = if (isPhrase) 0.5f else 0.2f)
        ),
        interactionSource = interaction
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    horizontal = if (tiny) 5.dp else 8.dp,
                    vertical = if (tiny) 4.dp else 8.dp
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier.size(visualSize),
                contentAlignment = Alignment.Center
            ) {
                SymbolVisual(
                    symbol = symbol,
                    emojiSize = emojiSize,
                    corner = 16.dp,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Spacer(Modifier.height(if (tiny) 3.dp else 6.dp))
            Text(
                text = symbol.label,
                fontFamily = Nunito,
                fontWeight = FontWeight.Bold,
                fontSize = labelSize,
                lineHeight = (labelSize.value * 1.15f).sp,
                color = Ink,
                textAlign = TextAlign.Center,
                maxLines = maxLines,
                overflow = TextOverflow.Ellipsis
            )
            if (isPhrase) {
                Spacer(Modifier.height(if (tiny) 2.dp else 3.dp))
                Text(
                    text = "Speaks now",
                    fontFamily = Nunito,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = if (tiny) 9.sp else 10.sp,
                    color = palette.accent,
                    modifier = Modifier.clearAndSetSemantics { }
                )
            }
        }
    }
}

@Composable
private fun EmptyMyWords(onOpenParent: () -> Unit, myWords: Boolean, customCategory: Boolean) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = when {
                    myWords -> "⭐"
                    customCategory -> "📁"
                    else -> "🙈"
                },
                fontSize = 48.sp,
                modifier = Modifier.clearAndSetSemantics { }
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = when {
                    myWords -> "Your own words live here"
                    customCategory -> "No words in this category"
                    else -> "No words on this board"
                },
                style = MaterialTheme.typography.headlineSmall,
                color = Ink,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = when {
                    myWords -> "Open Grown-ups to add a photo, a family name, or a favourite thing."
                    customCategory -> "Open Grown-ups to add words to it."
                    else -> "Open Grown-ups to turn words back on."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = InkSoft,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(18.dp))
            Button(
                onClick = onOpenParent,
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Sage, contentColor = Ivory),
                contentPadding = PaddingValues(horizontal = 22.dp, vertical = 12.dp)
            ) {
                Text(text = "Open Grown-ups", fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
            }
        }
    }
}

@Composable
private fun SentenceHeader(
    isSpeaking: Boolean,
    canUndo: Boolean,
    onUndo: () -> Unit,
    onOpenRecent: () -> Unit,
    compact: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (compact) {
            Spacer(Modifier.weight(1f))
        } else {
            Text(
                text = "YOUR SENTENCE",
                fontFamily = Nunito,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 11.sp,
                letterSpacing = 1.2.sp,
                color = InkSoft,
                modifier = Modifier.semantics { heading() }
            )
            Spacer(Modifier.weight(1f))
            if (isSpeaking) {
                Text(
                    text = "Speaking…",
                    fontFamily = Nunito,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = Terracotta
                )
            }
        }
        SentenceHistoryButtons(
            canUndo = canUndo,
            onUndo = onUndo,
            onOpenRecent = onOpenRecent,
            small = compact
        )
    }
}

@Composable
private fun SentenceHistoryButtons(
    canUndo: Boolean,
    onUndo: () -> Unit,
    onOpenRecent: () -> Unit,
    small: Boolean = false,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(if (small) 4.dp else 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        HistoryPill(
            text = "↶ Undo",
            spoken = "Undo",
            enabled = canUndo,
            onClick = onUndo,
            small = small,
            emphasized = true
        )
        HistoryPill(
            text = "🕘 Recent",
            spoken = "Recent",
            enabled = true,
            onClick = onOpenRecent,
            small = small,
            emphasized = false
        )
    }
}

@Composable
private fun HistoryPill(
    text: String,
    spoken: String,
    enabled: Boolean,
    onClick: () -> Unit,
    small: Boolean,
    emphasized: Boolean
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(50),
        color = when {
            !enabled -> Oat
            emphasized -> SageSoft
            else -> Ivory
        },
        border = if (emphasized && enabled) null else BorderStroke(1.dp, Line)
    ) {
        Text(
            text = text,
            fontFamily = Nunito,
            fontWeight = FontWeight.Bold,
            fontSize = if (small) 11.sp else 13.sp,
            color = when {
                !enabled -> InkSoft.copy(alpha = 0.4f)
                emphasized -> Sage
                else -> Ink
            },
            modifier = Modifier
                .clearAndSetSemantics { contentDescription = spoken }
                .padding(
                    horizontal = if (small) 7.dp else 10.dp,
                    vertical = if (small) 4.dp else 6.dp
                )
        )
    }
}

@Composable
private fun RecentSentencesDialog(viewModel: MainViewModel, onDismiss: () -> Unit, compact: Boolean) {
    if (compact) {
        CompactRecentSentencesDialog(viewModel, onDismiss)
        return
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Ivory,
        shape = RoundedCornerShape(28.dp),
        title = {
            Text(
                text = "Recent sentences",
                fontFamily = Nunito,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 22.sp,
                color = Ink,
                modifier = Modifier.semantics { heading() }
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = if (viewModel.recentSentences.isEmpty()) {
                        "No recent sentences yet."
                    } else {
                        "Tap a sentence to say it again."
                    },
                    fontFamily = Nunito,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = InkSoft
                )
                viewModel.recentSentences.forEach { recent ->
                    Surface(
                        onClick = {
                            viewModel.useRecentSentence(recent)
                            onDismiss()
                        },
                        shape = RoundedCornerShape(16.dp),
                        color = Oat,
                        border = BorderStroke(1.dp, Line),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = recent.words.joinToString(" ") { "${it.emoji} ${it.label}" },
                            fontFamily = Nunito,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = Ink,
                            modifier = Modifier
                                .clearAndSetSemantics {
                                    contentDescription = recent.words.joinToString(" ") { it.label }
                                }
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = "Close",
                    fontFamily = Nunito,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = InkSoft
                )
            }
        }
    )
}

// Narrow-pane dialog: wraps its content when it fits the pane. When the
// content is taller than the pane (for example at large system font sizes),
// it fills the pane and the sentence rows scroll. Row text shrinks only as far
// as needed to fit one row in the visible list area.
@Composable
private fun CompactRecentSentencesDialog(viewModel: MainViewModel, onDismiss: () -> Unit) {
    val recentSentences = viewModel.recentSentences
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        val interaction = remember { MutableInteractionSource() }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .semantics { paneTitle = "Recent sentences" }
        ) {
            // Dismiss layer behind the card. The card consumes taps inside its
            // own bounds, so only the dimmed area around it closes the dialog.
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clickable(
                        interactionSource = interaction,
                        indication = null,
                        role = Role.Button,
                        onClick = onDismiss
                    )
                    .semantics {
                        contentDescription = "Close dialog"
                        traversalIndex = 1f
                    }
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 8.dp)
            ) {
                SubcomposeLayout(modifier = Modifier.fillMaxSize()) { constraints ->
                    val width = constraints.maxWidth
                    val height = constraints.maxHeight
                    val wrapPlaceables = subcompose("wrap") {
                        CompactRecentSentencesCard(viewModel, recentSentences, onDismiss, fillHeight = false)
                    }.map { it.measure(Constraints(minWidth = width, maxWidth = width)) }
                    val wrapHeight = wrapPlaceables.maxOfOrNull { it.height } ?: 0
                    val fillsPane = wrapHeight > height
                    val placeables = if (fillsPane) {
                        subcompose("fill") {
                            CompactRecentSentencesCard(viewModel, recentSentences, onDismiss, fillHeight = true)
                        }.map { it.measure(Constraints.fixed(width, height)) }
                    } else {
                        wrapPlaceables
                    }
                    val contentHeight = if (fillsPane) height else wrapHeight
                    layout(width, height) {
                        val top = (height - contentHeight) / 2
                        placeables.forEach { it.placeRelative(0, top) }
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactRecentSentencesCard(
    viewModel: MainViewModel,
    recentSentences: List<RecentSentence>,
    onDismiss: () -> Unit,
    fillHeight: Boolean
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (fillHeight) Modifier.fillMaxHeight() else Modifier)
            .pointerInput(Unit) { detectTapGestures { } },
        shape = RoundedCornerShape(28.dp),
        color = Ivory
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (fillHeight) Modifier.fillMaxSize() else Modifier)
                .padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            FitText(
                text = "Recent sentences",
                maxFontSize = 20.sp,
                maxLines = 1,
                style = TextStyle(
                    fontFamily = Nunito,
                    fontWeight = FontWeight.ExtraBold,
                    color = Ink
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics(mergeDescendants = true) { heading() }
            )
            Spacer(Modifier.height(2.dp))
            FitText(
                text = if (recentSentences.isEmpty()) {
                    "No recent sentences yet."
                } else {
                    "Tap a sentence to say it again."
                },
                maxFontSize = 12.sp,
                maxLines = 2,
                style = TextStyle(
                    fontFamily = Nunito,
                    fontWeight = FontWeight.SemiBold,
                    color = InkSoft
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics(mergeDescendants = true) {}
            )
            Spacer(Modifier.height(8.dp))
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (fillHeight) Modifier.weight(1f) else Modifier)
            ) {
                val density = LocalDensity.current
                val textMeasurer = rememberTextMeasurer()
                val rowMaxHeight = maxHeight
                val rowHPadding = 10.dp
                val rowVPadding = 6.dp
                val rowTextWidth = with(density) {
                    (maxWidth - rowHPadding * 2).roundToPx().coerceAtLeast(1)
                }
                val rowStyle = TextStyle(
                    fontFamily = Nunito,
                    fontWeight = FontWeight.Bold,
                    color = Ink
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(
                            if (fillHeight) Modifier.verticalScroll(rememberScrollState()) else Modifier
                        ),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    recentSentences.forEach { recent ->
                        val text = recent.words.joinToString(" ") { "${it.emoji} ${it.label}" }
                        // Rows that fit at the smallest font shrink to the visible
                        // list area. Rows that are taller even at that font keep
                        // their full height, so the list scroll shows all the text.
                        val rowHeightCap = if (fillHeight) {
                            val minTextHeight = textMeasurer.measure(
                                text = text,
                                style = rowStyle.copy(fontSize = MinRowTextSize),
                                maxLines = Int.MAX_VALUE,
                                constraints = Constraints(maxWidth = rowTextWidth)
                            ).size.height
                            Modifier.heightIn(
                                max = maxOf(
                                    rowMaxHeight,
                                    with(density) { minTextHeight.toDp() } + rowVPadding * 2
                                )
                            )
                        } else {
                            Modifier
                        }
                        Surface(
                            onClick = {
                                viewModel.useRecentSentence(recent)
                                onDismiss()
                            },
                            shape = RoundedCornerShape(16.dp),
                            color = Oat,
                            border = BorderStroke(1.dp, Line),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            FitText(
                                text = text,
                                maxFontSize = 15.sp,
                                minFontSize = MinRowTextSize,
                                maxLines = Int.MAX_VALUE,
                                style = rowStyle,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .then(rowHeightCap)
                                    .clearAndSetSemantics {
                                        contentDescription = recent.words.joinToString(" ") { it.label }
                                    }
                                    .padding(horizontal = rowHPadding, vertical = rowVPadding)
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.CenterEnd
            ) {
                TextButton(onClick = onDismiss) {
                    Text(
                        text = "Close",
                        fontFamily = Nunito,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = InkSoft
                    )
                }
            }
        }
    }
}

// Draws text at maxFontSize and lets BasicText shrink it down to minFontSize
// until the wrapped text fits the available width, height, and line limit.
@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun FitText(
    text: String,
    maxFontSize: TextUnit,
    maxLines: Int,
    style: TextStyle,
    modifier: Modifier = Modifier,
    minFontSize: TextUnit = 8.sp
) {
    Box(modifier = modifier, contentAlignment = Alignment.CenterStart) {
        BasicText(
            text = text,
            style = style.copy(fontSize = maxFontSize),
            maxLines = maxLines,
            softWrap = true,
            autoSize = TextAutoSize.StepBased(
                minFontSize = minFontSize,
                maxFontSize = maxFontSize,
                stepSize = 0.5.sp
            )
        )
    }
}

@Composable
private fun SentenceBar(
    sentence: List<AacSymbol>,
    isSpeaking: Boolean,
    canUndo: Boolean,
    onUndo: () -> Unit,
    onOpenRecent: () -> Unit,
    onRemove: (Int) -> Unit,
    onBackspace: () -> Unit,
    onClear: () -> Unit,
    onSpeak: () -> Unit,
    onStop: () -> Unit,
    compact: Boolean
) {
    Surface(
        color = Ivory,
        shadowElevation = 14.dp,
        shape = RoundedCornerShape(
            topStart = if (compact) 20.dp else 28.dp,
            topEnd = if (compact) 20.dp else 28.dp
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(
                    start = if (compact) 8.dp else 16.dp,
                    end = if (compact) 8.dp else 16.dp,
                    top = if (compact) 8.dp else 12.dp,
                    bottom = if (compact) 8.dp else 12.dp
                )
        ) {
            SentenceHeader(
                isSpeaking = isSpeaking,
                canUndo = canUndo,
                onUndo = onUndo,
                onOpenRecent = onOpenRecent,
                compact = compact
            )
            Spacer(Modifier.height(if (compact) 4.dp else 6.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (compact) 48.dp else 56.dp)
            ) {
                if (sentence.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(if (compact) 14.dp else 18.dp))
                            .background(Oat),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Tap pictures to build a sentence.",
                            fontFamily = Nunito,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = if (compact) 13.sp else 15.sp,
                            color = InkSoft,
                            textAlign = TextAlign.Center,
                            modifier = if (compact) Modifier.padding(horizontal = 6.dp) else Modifier
                        )
                    }
                } else {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(if (compact) 6.dp else 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        itemsIndexed(sentence) { index, word ->
                            SentenceChip(
                                word = word,
                                onClick = { onRemove(index) },
                                dense = compact
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(if (compact) 6.dp else 10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(if (compact) 6.dp else 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BackspaceButton(
                    enabled = sentence.isNotEmpty(),
                    onClick = onBackspace,
                    dense = compact
                )
                ClearButton(
                    enabled = sentence.isNotEmpty(),
                    onClick = onClear,
                    dense = compact
                )
                if (!compact) Spacer(Modifier.weight(1f))
                SpeakButton(
                    isSpeaking = isSpeaking,
                    enabled = sentence.isNotEmpty() || isSpeaking,
                    onSpeak = onSpeak,
                    onStop = onStop,
                    modifier = if (compact) Modifier.weight(1f) else Modifier,
                    dense = compact
                )
            }
        }
    }
}

@Composable
private fun BackspaceButton(
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    dense: Boolean = false,
    tiny: Boolean = false
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .height(if (tiny) 38.dp else if (dense) 44.dp else 54.dp)
            .semantics { contentDescription = "Backspace" },
        shape = RoundedCornerShape(if (dense || tiny) 14.dp else 18.dp),
        contentPadding = PaddingValues(
            horizontal = if (tiny) 6.dp else if (dense) 10.dp else 14.dp
        ),
        border = BorderStroke(1.5.dp, Line)
    ) {
        Text(
            text = "⌫",
            modifier = Modifier.clearAndSetSemantics { },
            fontFamily = Nunito,
            fontWeight = FontWeight.Bold,
            fontSize = if (tiny) 18.sp else if (dense) 20.sp else 22.sp,
            color = if (enabled) Ink else InkSoft.copy(alpha = 0.4f)
        )
    }
}

@Composable
private fun ClearButton(
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    dense: Boolean = false,
    tiny: Boolean = false
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(if (tiny) 38.dp else if (dense) 44.dp else 54.dp),
        shape = RoundedCornerShape(if (dense || tiny) 14.dp else 18.dp),
        contentPadding = PaddingValues(
            horizontal = if (tiny) 6.dp else if (dense) 10.dp else 14.dp
        ),
        border = BorderStroke(1.5.dp, Line)
    ) {
        Text(
            text = "Clear",
            fontFamily = Nunito,
            fontWeight = FontWeight.Bold,
            fontSize = if (tiny) 14.sp else if (dense) 15.sp else 16.sp
        )
    }
}

@Composable
private fun SpeakButton(
    isSpeaking: Boolean,
    enabled: Boolean,
    onSpeak: () -> Unit,
    onStop: () -> Unit,
    modifier: Modifier = Modifier,
    dense: Boolean = false,
    tiny: Boolean = false
) {
    Button(
        onClick = if (isSpeaking) onStop else onSpeak,
        enabled = enabled,
        modifier = modifier.height(if (tiny) 38.dp else if (dense) 44.dp else 54.dp),
        shape = RoundedCornerShape(if (dense || tiny) 14.dp else 18.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isSpeaking) Terracotta else Sage,
            contentColor = Ivory,
            disabledContainerColor = Line,
            disabledContentColor = InkSoft
        ),
        contentPadding = PaddingValues(
            horizontal = if (tiny) 8.dp else if (dense) 14.dp else 18.dp
        )
    ) {
        val iconSize = if (tiny) 16.dp else if (dense || isSpeaking) 18.dp else 20.dp
        val labelSize = if (tiny) 15.sp else if (dense) 17.sp else 19.sp
        val gap = if (tiny) 3.dp else 4.dp
        if (isSpeaking) {
            Icon(
                imageVector = Icons.Filled.Close,
                contentDescription = null,
                modifier = Modifier.size(iconSize)
            )
            Spacer(Modifier.width(if (tiny) 4.dp else 6.dp))
            Text(
                text = "Stop",
                fontFamily = Nunito,
                fontWeight = FontWeight.ExtraBold,
                fontSize = labelSize,
                maxLines = 1
            )
        } else {
            Icon(
                imageVector = Icons.Filled.PlayArrow,
                contentDescription = null,
                modifier = Modifier.size(iconSize)
            )
            Spacer(Modifier.width(gap))
            Text(
                text = "Speak",
                fontFamily = Nunito,
                fontWeight = FontWeight.ExtraBold,
                fontSize = labelSize,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun SentenceChip(
    word: AacSymbol,
    onClick: () -> Unit,
    compact: Boolean = false,
    dense: Boolean = false
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = Oat,
        border = BorderStroke(1.dp, Line),
        contentColor = Ink
    ) {
        Row(
            modifier = Modifier
                .height(if (dense) 36.dp else if (compact) 42.dp else 46.dp)
                .padding(
                    start = if (compact) 8.dp else 12.dp,
                    end = if (compact) 6.dp else 10.dp
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 6.dp)
        ) {
            Text(
                text = word.emoji,
                fontSize = if (compact) 18.sp else 20.sp,
                modifier = Modifier.clearAndSetSemantics { }
            )
            Text(
                text = word.label,
                fontFamily = Nunito,
                fontWeight = FontWeight.Bold,
                fontSize = if (compact) 14.sp else 16.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                // In the compact panel the chip is bounded by the box width, so the
                // label can shrink and ellipsize. The bottom bar scrolls instead.
                modifier = (if (compact) Modifier.weight(1f, fill = false) else Modifier)
                    .clearAndSetSemantics { contentDescription = "Remove ${word.label}" }
            )
            Icon(
                imageVector = Icons.Filled.Close,
                contentDescription = null,
                tint = InkSoft,
                modifier = Modifier.size(if (compact) 12.dp else 14.dp)
            )
        }
    }
}
