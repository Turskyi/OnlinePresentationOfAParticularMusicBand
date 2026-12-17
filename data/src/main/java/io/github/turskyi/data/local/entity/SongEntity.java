package io.github.turskyi.data.local.entity;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "table_songs")
public class SongEntity {
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    public int id;
    @ColumnInfo(name = "remote_id")
    public String remoteId;
    @ColumnInfo(name = "name")
    public String title;
    @ColumnInfo(name = "album")
    public String album;
    @ColumnInfo(name = "album_category")
    public String albumCategory;
    @ColumnInfo(name = "band")
    public String band;
    @ColumnInfo(name = "track_number")
    public int trackNumber;
    @ColumnInfo(name = "cover_url")
    public String coverUrl;
    @ColumnInfo(name = "audio_link")
    public String audioUrl;
    @ColumnInfo(name = "karaoke_audio_url")
    public String karaokeAudioUrl;
    @ColumnInfo(name = "lyrics")
    public String lyrics;
    @ColumnInfo(name = "image_resource_id")
    public int imageResourceId;

    public SongEntity(
            int id,
            String remoteId,
            String title,
            String album,
            String albumCategory,
            String band,
            int trackNumber,
            String coverUrl,
            String audioUrl,
            String karaokeAudioUrl,
            String lyrics,
            int imageResourceId
    ) {
        this.id = id;
        this.remoteId = remoteId;
        this.title = title;
        this.album = album;
        this.albumCategory = albumCategory;
        this.band = band;
        this.trackNumber = trackNumber;
        this.coverUrl = coverUrl;
        this.audioUrl = audioUrl;
        this.karaokeAudioUrl = karaokeAudioUrl;
        this.lyrics = lyrics;
        this.imageResourceId = imageResourceId;
    }
}
