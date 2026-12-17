package io.github.turskyi.domain.entities.pojo;

import java.io.Serializable;
import java.util.Objects;

/**
 * {@link PhotoItem} represents a photo in the band's photo gallery archive.
 */
public class PhotoItem implements Serializable {
    private final String imageUrl;
    private final String captionUk;
    private final String captionEn;
    private final String alt;

    public PhotoItem(String imageUrl, String captionUk, String captionEn, String alt) {
        this.imageUrl = imageUrl;
        this.captionUk = captionUk;
        this.captionEn = captionEn;
        this.alt = alt;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public String getCaptionUk() {
        return captionUk;
    }

    public String getCaptionEn() {
        return captionEn;
    }

    public String getAlt() {
        return alt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PhotoItem photoItem = (PhotoItem) o;
        return Objects.equals(imageUrl, photoItem.imageUrl);
    }

    @Override
    public int hashCode() {
        return Objects.hash(imageUrl);
    }
}
