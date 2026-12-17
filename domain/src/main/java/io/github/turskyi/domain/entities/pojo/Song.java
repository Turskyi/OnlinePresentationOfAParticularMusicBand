package io.github.turskyi.domain.entities.pojo;

import java.io.Serializable;
import java.util.Objects;

/**
 * {@link Song} represents an album song that the user wants to listen.
 * It contains a Name of the song from the album and a  song from that album.
 */
public class Song implements Serializable {
    private static final int NO_IMAGE_ID = -1;
    private static final String NO_IMAGE_LINK_PROVIDED = "";
    /**
     * Name of the music band
     */
    private final String nameOfTheBand;

    /**
     * name of the song from the album
     */
    private final String songName;

    /**
     * name of the album
     */
    private final String album;

    /**
     * Image resource ID for the song
     */
    private final int imageResourceId;
    private final String imageResource;
    /**
     * Audio resource for the song
     */
    private final String audioLink;
    private final String instrumentalUrl;
    private final String lyrics;
    private final String author;
    private final String sourceUrl;
    private final String youtubeVideoId;

    public Song(String nameOfTheBand,
                String album,
                String songName,
                int imageResourceId,
                String imageResource,
                String audioLink
    ) {
        this(nameOfTheBand, album, songName, imageResourceId, imageResource, audioLink, null, null, null, null, null);
    }

    /**
     * Create a new Song object.
     *
     * @param nameOfTheBand is the name of the band
     * @param songName      is the song from the album
     * @param audioLink     is the resource link for the audio file associated with song.
     */
    public Song(String nameOfTheBand,
                String album,
                String songName,
                int imageResourceId,
                String imageResource,
                String audioLink,
                String lyrics,
                String author,
                String sourceUrl
    ) {
        this(nameOfTheBand, album, songName, imageResourceId, imageResource, audioLink, lyrics, author, sourceUrl, null, null);
    }

    public Song(String nameOfTheBand,
                String album,
                String songName,
                int imageResourceId,
                String imageResource,
                String audioLink,
                String lyrics,
                String author,
                String sourceUrl,
                String instrumentalUrl
    ) {
        this(nameOfTheBand, album, songName, imageResourceId, imageResource, audioLink, lyrics, author, sourceUrl, instrumentalUrl, null);
    }

    public Song(String nameOfTheBand,
                String album,
                String songName,
                int imageResourceId,
                String imageResource,
                String audioLink,
                String lyrics,
                String author,
                String sourceUrl,
                String instrumentalUrl,
                String youtubeVideoId
    ) {
        this.songName = songName;
        this.nameOfTheBand = nameOfTheBand;
        this.album = album;
        this.audioLink = audioLink;
        this.instrumentalUrl = instrumentalUrl;
        this.imageResourceId = imageResourceId;
        this.imageResource = imageResource;
        this.lyrics = lyrics;
        this.author = author;
        this.sourceUrl = sourceUrl;
        this.youtubeVideoId = youtubeVideoId;
    }

    /**
     * Get the song's name from the album.
     */
    public String getNameOfTheSong() {
        return songName;
    }

    /**
     * Get the name of the band.
     */
    public String getNameOfTheBand() {
        return nameOfTheBand;
    }

    /**
     * Get the name of the album.
     */
    public String getAlbum() {
        return album;
    }

    /**
     * Return the image resource ID of the song.
     */
    public int getImageResourceId() {
        return imageResourceId;
    }

    @SuppressWarnings("unused")
    public String getImageResource() {
        return imageResource;
    }

    /**
     * Returns whether there is an image for this song.
     */
    public boolean hasImage() {
        return (imageResourceId != NO_IMAGE_ID
                && imageResourceId > 0
                && !Objects.equals(imageResource, NO_IMAGE_LINK_PROVIDED))
                || (imageResource != null
                && (imageResource.startsWith("https://") || imageResource.startsWith("http://")));
    }

    /**
     * Returns the audio link of the song.
     */
    public String getAudioLink() {
        return audioLink;
    }

    /**
     * Returns the optional instrumental (karaoke) audio link of the song.
     */
    public String getInstrumentalUrl() {
        return instrumentalUrl;
    }

    public boolean hasInstrumental() {
        return instrumentalUrl != null && !instrumentalUrl.trim().isEmpty();
    }

    public String getLyrics() {
        return lyrics;
    }

    public boolean hasLyrics() {
        return lyrics != null && !lyrics.trim().isEmpty();
    }

    public String getAuthor() {
        return author;
    }

    @SuppressWarnings("unused")
    public String getSourceUrl() {
        return sourceUrl;
    }

    public String getYoutubeVideoId() {
        return youtubeVideoId;
    }

    public boolean hasVideo() {
        return youtubeVideoId != null && !youtubeVideoId.trim().isEmpty();
    }
}
