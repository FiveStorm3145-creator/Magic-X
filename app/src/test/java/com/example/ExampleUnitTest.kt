package com.example

import com.example.extractor.OkHttpDownloader
import kotlinx.coroutines.runBlocking
import okhttp3.OkHttpClient
import okhttp3.Request
import org.junit.Test
import org.schabi.newpipe.extractor.NewPipe
import org.schabi.newpipe.extractor.ServiceList
import org.schabi.newpipe.extractor.stream.StreamInfo
import org.schabi.newpipe.extractor.stream.StreamInfoItem

class ExampleUnitTest {
  @Test
  fun testSoundCloudDirectPlaybackUrl() = runBlocking {
    try {
      NewPipe.init(OkHttpDownloader())
      val sc = ServiceList.SoundCloud
      val extractor = sc.getSearchExtractor("chill beats")
      extractor.fetchPage()
      val firstStream = extractor.initialPage.items.filterIsInstance<StreamInfoItem>().firstOrNull()
      if (firstStream != null) {
        val info = StreamInfo.getInfo(sc, firstStream.url)
        val audioStream = info.audioStreams.firstOrNull()
        if (audioStream != null) {
          println("AudioStream URL: ${audioStream.url}")
          // Test downloading from audioStream.url with OkHttp
          val client = OkHttpClient()
          val req = Request.Builder().url(audioStream.url).build()
          val res = client.newCall(req).execute()
          val body = res.body?.string()
          println("Response code: ${res.code}, body: ${body?.take(150)}")
        }
      }
    } catch (e: Exception) {
      e.printStackTrace()
    }
  }
}
