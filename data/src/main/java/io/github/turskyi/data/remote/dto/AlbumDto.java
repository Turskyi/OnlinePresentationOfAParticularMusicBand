package io.github.turskyi.data.remote.dto;

import com.google.gson.annotations.SerializedName;

public class AlbumDto {
    @SerializedName("id")
    public String id;
    @SerializedName("slug")
    public String slug;
    @SerializedName("category")
    public String category;
    @SerializedName("title")
    public String title;
    @SerializedName("band")
    public String band;
    @SerializedName("coverUrl")
    public String coverUrl;
    @SerializedName("sortOrder")
    public int sortOrder;
}
