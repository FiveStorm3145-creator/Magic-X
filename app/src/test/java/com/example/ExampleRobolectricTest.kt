package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.catalog.DefaultCatalog
import com.example.data.model.TasteProfile
import com.example.engine.RecommendationEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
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
    assertEquals("MagicX", appName)
  }

  @Test
  fun `recommendation engine generates daily mix with high scores`() {
    val engine = RecommendationEngine()
    val profile = TasteProfile(
      favoriteGenres = setOf("Synthwave", "Cyberpunk"),
      preferredMoods = setOf("Late Night", "Workout")
    )
    val tracks = DefaultCatalog.initialTracks.map { it.toTrack() }
    val mix = engine.getDailyMix(tracks, profile)

    assertTrue("Daily mix should not be empty", mix.isNotEmpty())
    val topScore = mix.first().matchScore
    assertTrue("Top match score should be >= 80, was $topScore", topScore >= 80)
  }

  @Test
  fun `default catalog has no pre-downloaded offline tracks`() {
    val tracks = DefaultCatalog.initialTracks
    assertTrue("All tracks should start un-downloaded for user download", tracks.none { it.isDownloaded })
  }

  @Test
  fun `newpipe extractor manager initializes safely`() {
    com.example.extractor.NewPipeExtractorManager.init()
    assertTrue(true)
  }
}
