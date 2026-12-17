package io.github.turskyi.data.remote.dto;

import com.google.gson.annotations.SerializedName;

public class SongDto {
    @SerializedName("id")
    public String id;
    @SerializedName("title")
    public String title;
    @SerializedName("trackNumber")
    public int trackNumber;
    @SerializedName("coverUrl")
    public String coverUrl;
    @SerializedName("audioUrl")
    public String audioUrl;
    @SerializedName("karaokeAudioUrl")
    public String karaokeAudioUrl;
    @SerializedName("band")
    public String band;
    @SerializedName("lyrics")
    public String lyrics;
    @SerializedName("album")
    public AlbumDto album;
}
