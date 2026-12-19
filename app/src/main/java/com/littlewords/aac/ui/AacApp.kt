package com.littlewords.aac.ui

import android.graphics.Rect
import android.os.Build
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.littlewords.aac.MainViewModel
import com.littlewords.aac.Screen

internal val LocalPaneSize = staticCompositionLocalOf { DpSize(0.dp, 0.dp) }
internal val NarrowPaneWidth = 280.dp

// Panes below this width use compact layouts (Grown-ups tabs, rows, and
// board top bar) so labels do not wrap in medium split-screen panes.
internal val CompactPaneWidth = 380.dp

// In split-screen at its minimum size, the system can give the app a window
// larger than the visible pane and crop it. Track each axis of the visible
// part, and remember a cropped size when a focused window moves back on screen.
private data class PaneAxis(
    val visible: Int = 0,
    val offset: Int = 0,
    val clippedWindow: Int = -1,
    val clippedVisible: Int = -1
) {
    fun next(
        windowStart: Int,
        windowSize: Int,
        visibleStart: Int,
        visibleSize: Int,
        clipped: Boolean,
        focused: Boolean
    ): PaneAxis = when {
        clipped -> PaneAxis(visibleSize, visibleStart - windowStart, clippedWindow = windowSize, clippedVisible = visibleSize)
        focused && windowSize == clippedWindow -> copy(visible = clippedVisible, offset = 0)
        else -> PaneAxis(windowSize, 0)
    }
}

internal class PaneMetrics {
    private var width = PaneAxis()
    private var height = PaneAxis()
    val visibleWidthPx get() = width.visible
    val visibleHeightPx get() = height.visible
    val offsetXPx get() = width.offset
    val offsetYPx get() = height.offset

    fun update(window: Rect, display: Rect, focused: Boolean) {
        val visible = Rect(window)
        val intersects = visible.intersect(display)
        val clipped = intersects && visible != window
        width = width.next(
            windowStart = window.left,
            windowSize = window.width(),
            visibleStart = visible.left,
            visibleSize = visible.width(),
            clipped = clipped && (visible.left != window.left || visible.right != window.right),
            focused = focused
        )
        height = height.next(
            windowStart = window.top,
            windowSize = window.height(),
            visibleStart = visible.top,
            visibleSize = visible.height(),
            clipped = clipped && (visible.top != window.top || visible.bottom != window.bottom),
            focused = focused
        )
    }
}

@Composable
fun AacApp(viewModel: MainViewModel) {
    val density = LocalDensity.current
    val windowInfo = LocalWindowInfo.current
    val view = LocalView.current
    val windowSize = windowInfo.containerSize
    val pane = remember { PaneMetrics() }
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        val wm = view.context.getSystemService(WindowManager::class.java)
        pane.update(
            wm.currentWindowMetrics.bounds,
            wm.maximumWindowMetrics.bounds,
            windowInfo.isWindowFocused
        )
    } else {
        val full = Rect(0, 0, windowSize.width, windowSize.height)
        pane.update(full, full, true)
    }
    val widthDp = with(density) { pane.visibleWidthPx.toDp() }
    val heightDp = with(density) { pane.visibleHeightPx.toDp() }
    val offsetXDp = with(density) { pane.offsetXPx.toDp() }
    val offsetYDp = with(density) { pane.offsetYPx.toDp() }
    val narrow = widthDp < NarrowPaneWidth

    BackHandler(enabled = viewModel.showGate || viewModel.screen == Screen.Parent) {
        when {
            viewModel.showGate -> viewModel.dismissGate()
            viewModel.screen == Screen.Parent -> viewModel.closeParent()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Oat)
    ) {
        Box(
            modifier = Modifier
                .width(widthDp)
                .height(heightDp)
                .offset(x = offsetXDp, y = offsetYDp)
        ) {
            CompositionLocalProvider(
                LocalPaneSize provides DpSize(widthDp, heightDp),
                LocalMinimumInteractiveComponentSize provides
                    if (narrow) 0.dp else LocalMinimumInteractiveComponentSize.current
            ) {
                Box(
                    modifier = if (viewModel.showGate) {
                        Modifier
                            .fillMaxSize()
                            .clearAndSetSemantics { }
                    } else {
                        Modifier.fillMaxSize()
                    }
                ) {
                    when (viewModel.screen) {
                        Screen.Welcome -> WelcomeScreen(onStart = viewModel::finishWelcome)
                        Screen.Board -> BoardScreen(
                            viewModel = viewModel,
                            onOpenParent = viewModel::openGate
                        )
                        Screen.Parent -> ParentZoneScreen(
                            viewModel = viewModel,
                            onClose = viewModel::closeParent
                        )
                    }
                }

                if (viewModel.showGate) {
                    GateDialog(
                        onCancel = viewModel::dismissGate,
                        onUnlock = viewModel::unlockParent
                    )
                }
            }
        }
    }
}
