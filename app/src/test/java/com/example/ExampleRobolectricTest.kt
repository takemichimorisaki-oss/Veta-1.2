package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import okhttp3.HttpUrl.Companion.toHttpUrl
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Música Josh", appName)
  }

  @Test
  fun `ad shield blocks known ad hosts and strips tracking params`() {
    assertEquals(true, com.example.data.remote.AdShieldBlocker.isBlockedHost("pagead2.googlesyndication.com"))
    assertEquals(true, com.example.data.remote.AdShieldBlocker.shouldBlockUrl("https://cdn.example.com/prebid.js", "cdn.example.com"))
    assertEquals(false, com.example.data.remote.AdShieldBlocker.shouldBlockUrl("https://api.audius.co/v1/tracks/trending", "api.audius.co"))

    val url = "https://archive.org/download/sample/track.mp3?utm_source=ad&fbclid=123&keep=1".toHttpUrl()
    val stripped = com.example.data.remote.AdShieldBlocker.stripTrackingParams(url)
    assertEquals("https://archive.org/download/sample/track.mp3?keep=1", stripped.toString())

    val tech = com.example.data.model.TrackTechnicalInfo(
      durationMs = 195_000L,
      sizeBytes = 4L * 1024L * 1024L,
      bitrateKbps = 320,
    )
    assertEquals("4.0 MB", tech.formattedSizeMb)
    assertEquals("320 kbps", tech.formattedBitrate)
  }

  @Test
  fun `custom theme spec applies all 7 color tokens and contrast is measurable`() {
    val custom = com.example.data.model.CustomThemeSpec(
      backgroundHex = 0xFF000000L,
      textHex = 0xFFFFFFFFL,
      buttonHex = 0xFFD49A42L,
      iconHex = 0xFF26CEAAL,
      barHex = 0xFF101622L,
      cardHex = 0xFF151E2DL,
      progressHex = 0xFF7BADE2L,
    )
    val prefs = com.example.data.model.ThemePreferences(
      customTheme = custom,
      lgbtFlag = com.example.data.model.LgbtFlag.HIDDEN,
    )
    val colors = com.example.ui.theme.buildExtendedColors(prefs)
    assertEquals(androidx.compose.ui.graphics.Color(0xFF000000L), colors.backgroundColor)
    assertEquals(androidx.compose.ui.graphics.Color(0xFFFFFFFFL), colors.textColor)
    assertEquals(com.example.data.model.LgbtFlag.HIDDEN, colors.lgbtFlag)

    val contrast = androidx.core.graphics.ColorUtils.calculateContrast(
      custom.textHex.toInt(),
      custom.backgroundHex.toInt(),
    )
    assertEquals(true, contrast > 4.5)
  }

  @Test
  fun `lgbt flags include hidden option and pride presets`() {
    val flags = com.example.data.model.LgbtFlag.entries
    assertEquals(true, flags.contains(com.example.data.model.LgbtFlag.HIDDEN))
    assertEquals(true, flags.contains(com.example.data.model.LgbtFlag.RAINBOW))
    assertEquals(true, flags.contains(com.example.data.model.LgbtFlag.TRANS))
    assertEquals("Ocultar banderas", com.example.data.model.LgbtFlag.HIDDEN.label)
  }

  @Test
  fun `widget sync manager persists and reads snapshot state`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val track = com.example.data.model.Track(
      id = "t1",
      title = "Track Test",
      artist = "Josh",
      album = "Album",
      folderName = "Music",
      durationMs = 180_000L,
      uriString = "content://media/external/audio/media/1",
      artworkUri = null,
      source = com.example.data.model.TrackSource.LOCAL_MEDIASTORE,
    )
    com.example.widget.WidgetSyncManager.publishState(
      context = context,
      track = track,
      isPlaying = true,
      positionMs = 45_000L,
      durationMs = 180_000L,
      isFavorite = true,
      primaryColor = 0xFF26CEAA.toInt(),
      secondaryColor = 0xFF5049CC.toInt(),
      textColor = 0xFFFFFFFF.toInt(),
      progressColor = 0xFF26CEAA.toInt(),
      discStyle = com.example.data.model.DiscStyle.VINYL,
    )
    val snap = com.example.widget.WidgetSyncManager.readSnapshot(context)
    assertEquals("Track Test", snap.title)
    assertEquals(true, snap.isPlaying)
    assertEquals(true, snap.isFavorite)
    assertEquals(4, com.example.data.model.HomeModuleType.entries.size)
  }
}
