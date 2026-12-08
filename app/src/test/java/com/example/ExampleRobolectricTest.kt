package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Cozy Desk", appName)
  }

  @Test
  fun `saveCodec persists Pro Plan fields`() {
    val expiresAt = 1_700_086_400_000L
    val initial = CozySaveState(
      adSettings = AdSettings(
        proPlanAdsWatched = 7,
        proPlanExpiresAtMs = expiresAt
      )
    )
    val encoded = CozyJsonCodec.toJsonString(initial)
    val decoded = CozyJsonCodec.fromJsonString(encoded)
    assertEquals(7, decoded.adSettings.proPlanAdsWatched)
    assertEquals(expiresAt, decoded.adSettings.proPlanExpiresAtMs)
  }
}
