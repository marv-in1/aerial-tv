package com.shapeshed.aerial.ui

import android.content.res.Configuration
import android.view.KeyEvent
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp

internal enum class TvPlaybackAction {
    TogglePlayback,
    Play,
    Pause,
    Stop,
    Next,
    Previous,
}

internal fun isTelevisionUiMode(uiMode: Int): Boolean =
    uiMode and Configuration.UI_MODE_TYPE_MASK == Configuration.UI_MODE_TYPE_TELEVISION

internal fun tvPlaybackAction(keyCode: Int): TvPlaybackAction? = when (keyCode) {
    KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE,
    KeyEvent.KEYCODE_HEADSETHOOK,
    -> TvPlaybackAction.TogglePlayback

    KeyEvent.KEYCODE_MEDIA_PLAY -> TvPlaybackAction.Play

    KeyEvent.KEYCODE_MEDIA_PAUSE -> TvPlaybackAction.Pause

    KeyEvent.KEYCODE_MEDIA_STOP -> TvPlaybackAction.Stop

    KeyEvent.KEYCODE_MEDIA_NEXT,
    KeyEvent.KEYCODE_MEDIA_SKIP_FORWARD,
    -> TvPlaybackAction.Next

    KeyEvent.KEYCODE_MEDIA_PREVIOUS,
    KeyEvent.KEYCODE_MEDIA_SKIP_BACKWARD,
    -> TvPlaybackAction.Previous

    else -> null
}

internal fun Modifier.tvMediaKeys(enabled: Boolean, onAction: (TvPlaybackAction) -> Unit): Modifier =
    onPreviewKeyEvent { event ->
        val action = tvPlaybackAction(event.nativeKeyEvent.keyCode)
        if (!enabled || action == null) {
            false
        } else {
            when (event.type) {
                KeyEventType.KeyDown -> {
                    if (event.nativeKeyEvent.repeatCount == 0) onAction(action)
                    true
                }

                KeyEventType.KeyUp -> true

                else -> false
            }
        }
    }

@Composable
internal fun Modifier.tvFocusBorder(
    shape: Shape,
    enabled: Boolean = isTelevisionUiMode(LocalConfiguration.current.uiMode),
): Modifier {
    var focused by remember { mutableStateOf(false) }
    val color = MaterialTheme.colorScheme.primary
    val strokeWidth = 3.dp
    return this
        .onFocusChanged { focused = it.isFocused }
        .drawWithContent {
            drawContent()
            if (enabled && focused) {
                val path = when (val outline = shape.createOutline(size, layoutDirection, this)) {
                    is Outline.Rectangle -> Path().apply { addRect(outline.rect) }
                    is Outline.Rounded -> Path().apply { addRoundRect(outline.roundRect) }
                    is Outline.Generic -> outline.path
                }
                drawPath(
                    path = path,
                    color = color,
                    style = Stroke(width = strokeWidth.toPx()),
                )
            }
        }
}
