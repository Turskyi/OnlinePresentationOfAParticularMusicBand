package io.github.turskyi.data.remote;

import java.util.List;

import io.github.turskyi.data.remote.dto.AlbumDto;
import io.github.turskyi.data.remote.dto.SongDto;
import io.reactivex.rxjava3.core.Single;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface SensilenceApiService {
    String BASE_DOMAIN = "https://sensilence.vercel.app";
    String BASE_URL = BASE_DOMAIN + "/api/";

    @GET("songs")
    Single<List<SongDto>> getSongs();

    @SuppressWarnings("unused")
    @GET("songs")
    Single<List<SongDto>> getSongsByAlbum(@Query("q") String album);

    @GET("albums")
    Single<List<AlbumDto>> getAlbums();
}
