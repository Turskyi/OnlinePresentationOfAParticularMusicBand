package io.github.turskyi.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "albums")
public class AlbumEntity {
    @PrimaryKey
    @NonNull
    public String id;
    public String slug;
    public String category;
    public String title;
    public String band;
    public String coverUrl;
    public int sortOrder;

    public AlbumEntity(
            @NonNull String id,
            String slug,
            String category,
            String title,
            String band,
            String coverUrl,
            int sortOrder
    ) {
        this.id = id;
        this.slug = slug;
        this.category = category;
        this.title = title;
        this.band = band;
        this.coverUrl = coverUrl;
        this.sortOrder = sortOrder;
    }
}
