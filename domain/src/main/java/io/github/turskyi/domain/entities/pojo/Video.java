package io.github.turskyi.domain.entities.pojo;

import java.io.Serializable;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

import io.github.turskyi.domain.entities.enums.Band;

/**
 * Represents a music video for a band track.
 */
public class Video implements Serializable {
    private final String id;
    private final String title;
    private final Band band;
    private final String youtubeVideoId;

    public Video(
            String id,
            String title,
            Band band,
            String youtubeVideoId
    ) {
        this.id = id;
        this.title = title;
        this.band = band;
        this.youtubeVideoId = youtubeVideoId;
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public Band getBand() {
        return band;
    }

    public String getYoutubeVideoId() {
        return youtubeVideoId;
    }

    public String getEmbedUrl() {
        return "https://www.youtube.com/embed/"
                + youtubeVideoId
                + "?autoplay=1&playsinline=1&rel=0&enablejsapi=1";
    }

    // Suppress warning suggesting StandardCharsets.UTF_8 object because URLEncoder.encode(String, Charset)
    // was introduced in API 33 (Android 13) and causes NoSuchMethodError on older Android devices (API < 33).
    @SuppressWarnings("all")
    public String getEmbedUrl(String origin) {
        if (origin == null || origin.trim().isEmpty()) {
            return getEmbedUrl();
        }
        try {
            String encodedOrigin = URLEncoder.encode(
                    origin.trim(),
                    StandardCharsets.UTF_8.name()
            );
            return getEmbedUrl() + "&origin=" + encodedOrigin;
        } catch (UnsupportedEncodingException e) {
            return getEmbedUrl() + "&origin=" + origin.trim();
        }
    }

    public String getThumbnailUrl() {
        return "https://img.youtube.com/vi/" + youtubeVideoId + "/hqdefault.jpg";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Video video = (Video) o;
        return Objects.equals(id, video.id) &&
                Objects.equals(title, video.title) &&
                band == video.band &&
                Objects.equals(youtubeVideoId, video.youtubeVideoId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, title, band, youtubeVideoId);
    }
}
