package com.music.android.sensilence;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import java.util.List;

import io.github.turskyi.data.repository.VideoCatalog;
import io.github.turskyi.domain.entities.enums.Band;
import io.github.turskyi.domain.entities.pojo.Video;

public class VideoCatalogTest {
    @Test
    public void senseOfSilenceCatalogContainsThreeVideos() {
        List<Video> videos = VideoCatalog.getVideosForBand(Band.SENSE_OF_SILENCE);

        assertEquals(3, videos.size());
        assertEquals("OFyjjMAcnEI", videos.get(0).getYoutubeVideoId());
        assertEquals("lJ2hAnzpEao", videos.get(1).getYoutubeVideoId());
        assertEquals("jxNKNaM9rsA", videos.get(2).getYoutubeVideoId());
        assertEquals("«ゾンビ» (video)", videos.get(2).getTitle());
    }

    @Test
    public void zigmundAfraidCatalogContainsOneVideo() {
        List<Video> videos = VideoCatalog.getVideosForBand(Band.ZIGMUND_AFRAID);

        assertEquals(1, videos.size());
        assertEquals("qP3EHMQeFYM", videos.get(0).getYoutubeVideoId());
    }

    @Test
    public void videoEmbedUrlIncludesPlaysInlineAndEncodedOrigin() {
        Video video = VideoCatalog.getVideosForBand(Band.SENSE_OF_SILENCE).get(0);

        assertEquals(
                "https://www.youtube.com/embed/OFyjjMAcnEI?autoplay=1&playsinline=1&rel=0&enablejsapi=1",
                video.getEmbedUrl()
        );
        assertEquals(
                "https://www.youtube.com/embed/OFyjjMAcnEI?autoplay=1&playsinline=1&rel=0&enablejsapi=1&origin=https%3A%2F%2Fcom.music.android.sensilence",
                video.getEmbedUrl("https://com.music.android.sensilence")
        );
        assertEquals(
                "https://img.youtube.com/vi/OFyjjMAcnEI/hqdefault.jpg",
                video.getThumbnailUrl()
        );
    }
}

