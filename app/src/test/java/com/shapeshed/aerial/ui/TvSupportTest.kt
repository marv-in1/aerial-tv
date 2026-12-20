package com.shapeshed.aerial.ui

import android.content.res.Configuration
import android.view.KeyEvent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TvSupportTest {
    @Test
    fun televisionUiModeOnlyMatchesTelevisionDevices() {
        assertTrue(isTelevisionUiMode(Configuration.UI_MODE_TYPE_TELEVISION))
        assertTrue(
            isTelevisionUiMode(
                Configuration.UI_MODE_TYPE_TELEVISION or Configuration.UI_MODE_NIGHT_YES,
            ),
        )
        assertFalse(isTelevisionUiMode(Configuration.UI_MODE_TYPE_NORMAL))
        assertFalse(isTelevisionUiMode(Configuration.UI_MODE_TYPE_DESK))
    }

    @Test
    fun mediaKeysMapToPlaybackActions() {
        assertEquals(
            TvPlaybackAction.TogglePlayback,
            tvPlaybackAction(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE),
        )
        assertEquals(
            TvPlaybackAction.TogglePlayback,
            tvPlaybackAction(KeyEvent.KEYCODE_HEADSETHOOK),
        )
        assertEquals(TvPlaybackAction.Play, tvPlaybackAction(KeyEvent.KEYCODE_MEDIA_PLAY))
        assertEquals(TvPlaybackAction.Pause, tvPlaybackAction(KeyEvent.KEYCODE_MEDIA_PAUSE))
        assertEquals(TvPlaybackAction.Stop, tvPlaybackAction(KeyEvent.KEYCODE_MEDIA_STOP))
        assertEquals(TvPlaybackAction.Next, tvPlaybackAction(KeyEvent.KEYCODE_MEDIA_NEXT))
        assertEquals(TvPlaybackAction.Next, tvPlaybackAction(KeyEvent.KEYCODE_MEDIA_SKIP_FORWARD))
        assertEquals(TvPlaybackAction.Previous, tvPlaybackAction(KeyEvent.KEYCODE_MEDIA_PREVIOUS))
        assertEquals(
            TvPlaybackAction.Previous,
            tvPlaybackAction(KeyEvent.KEYCODE_MEDIA_SKIP_BACKWARD),
        )
    }

    @Test
    fun navigationAndVolumeKeysAreLeftToTheSystem() {
        assertNull(tvPlaybackAction(KeyEvent.KEYCODE_DPAD_CENTER))
        assertNull(tvPlaybackAction(KeyEvent.KEYCODE_DPAD_LEFT))
        assertNull(tvPlaybackAction(KeyEvent.KEYCODE_BACK))
        assertNull(tvPlaybackAction(KeyEvent.KEYCODE_VOLUME_UP))
    }
}
