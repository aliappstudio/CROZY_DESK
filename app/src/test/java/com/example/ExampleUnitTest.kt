package com.example

import org.junit.Assert.*
import org.junit.Test

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
class ExampleUnitTest {
  @Test
  fun proPlan_requiresTenAdsAndExpiresAfterOneDay() {
    val now = 1_700_000_000_000L
    val defaultAds = AdSettings()
    assertFalse(defaultAds.isProActive(now))
    assertEquals(0L, defaultAds.remainingProMillis(now))

    val partialProgress = AdSettings(proPlanAdsWatched = Constants.PRO_PLAN_ADS_REQUIRED - 1)
    assertFalse(partialProgress.isProActive(now))

    val activePro = AdSettings(
      proPlanAdsWatched = 0,
      proPlanExpiresAtMs = now + Constants.PRO_PLAN_DURATION_MS
    )
    assertTrue(activePro.isProActive(now))
    assertEquals(Constants.PRO_PLAN_DURATION_MS, activePro.remainingProMillis(now))
    assertFalse(activePro.isProActive(now + Constants.PRO_PLAN_DURATION_MS))
  }
}
