package com.shapeshed.aerial.ui

import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.unit.dp
import com.shapeshed.aerial.R
import com.shapeshed.aerial.data.FavoritesSort
import com.shapeshed.aerial.data.Station
import com.shapeshed.aerial.ui.theme.AerialTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class TvRemoteControlTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun nowPlayingInitialFocusAcceptsDpadCenter() {
        var dismissed = false
        setNowPlaying(onDismiss = { dismissed = true })
        val close = composeRule.onNodeWithContentDescription(text(R.string.close_player))

        close.assertIsFocused()
        close.performKeyInput { pressKey(Key.DirectionCenter) }

        composeRule.runOnIdle { assertTrue(dismissed) }
    }

    @Test
    fun stopButtonAcceptsDpadCenter() {
        var stopped = false
        setNowPlaying(onStop = { stopped = true })
        val stop = composeRule.onNodeWithContentDescription(text(R.string.stop))

        stop.requestFocus()
        stop.assertIsFocused()
        stop.performKeyInput { pressKey(Key.DirectionCenter) }

        composeRule.runOnIdle { assertTrue(stopped) }
    }

    @Test
    fun stationOptionsButtonAcceptsDpadCenter() {
        val station = Station(id = 1, name = "Radio One", streamUrl = "https://example.test/one")
        var selected: Station? = null
        composeRule.setContent {
            AerialTheme(dynamicColor = false) {
                FavoritesTabContent(
                    stations = listOf(station),
                    currentStation = null,
                    isPlaying = false,
                    isBuffering = false,
                    homeViewMode = HomeViewMode.Cards,
                    favoritesSort = FavoritesSort.AZ,
                    gridState = rememberLazyGridState(),
                    onScrollToTop = {},
                    bottomPadding = 0.dp,
                    onPlay = {},
                    onRemoveFavorite = {},
                    onHomeViewModeChange = {},
                    onSortSelect = {},
                    onStationLongPress = { selected = it },
                    isTv = true,
                )
            }
        }
        val options = composeRule.onNodeWithTag("station-options-${station.id}")

        options.performScrollTo()
        options.requestFocus()
        options.assertIsFocused()
        options.performKeyInput { pressKey(Key.DirectionCenter) }

        composeRule.runOnIdle { assertSame(station, selected) }
    }

    @Test
    fun mediaPlayPauseKeyEmitsOnePlaybackAction() {
        val actions = mutableListOf<TvPlaybackAction>()
        composeRule.setContent {
            AerialTheme(dynamicColor = false) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .tvMediaKeys(enabled = true) { actions += it },
                ) {
                    Button(
                        onClick = {},
                        modifier = Modifier.testTag("remote-focus"),
                    ) {
                        Text("Remote")
                    }
                }
            }
        }
        composeRule.onNodeWithTag("remote-focus").requestFocus()

        composeRule.runOnUiThread {
            composeRule.activity.dispatchKeyEvent(
                KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE),
            )
            composeRule.activity.dispatchKeyEvent(
                KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE),
            )
        }

        composeRule.runOnIdle {
            assertEquals(listOf(TvPlaybackAction.TogglePlayback), actions)
        }
    }

    private fun setNowPlaying(onDismiss: () -> Unit = {}, onStop: () -> Unit = {}) {
        composeRule.setContent {
            AerialTheme(dynamicColor = false) {
                NowPlayingScreen(
                    station = Station(
                        id = 1,
                        name = "Radio One",
                        streamUrl = "https://example.test/one",
                    ),
                    isPlaying = true,
                    isBuffering = false,
                    currentTrackTitle = null,
                    currentTrackArtist = null,
                    currentBitrateKbps = null,
                    showStreamBitrate = false,
                    sleepTimer = null,
                    swipeStations = emptyList(),
                    onPlayStation = {},
                    onPreviousStation = {},
                    onNextStation = {},
                    onToggle = {},
                    onToggleFavorite = {},
                    onSetSleepTimer = {},
                    onCancelSleepTimer = {},
                    onDismiss = onDismiss,
                    onStop = onStop,
                    isTv = true,
                )
            }
        }
    }

    private fun text(resourceId: Int) = composeRule.activity.getString(resourceId)
}
