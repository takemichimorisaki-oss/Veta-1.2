package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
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
  fun `ad shield blocks known ad hosts`() {
    assertEquals(true, com.example.data.remote.AdShieldBlocker.isBlockedHost("pagead2.googlesyndication.com"))
    assertEquals(false, com.example.data.remote.AdShieldBlocker.isBlockedHost("api.audius.co"))
  }
}
