package io.github.turskyi.data.remote;

import java.util.List;

import io.github.turskyi.data.remote.dto.AlbumDto;
import io.github.turskyi.data.remote.dto.SongDto;
import io.reactivex.rxjava3.core.Single;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface SensilenceApiService {
    String BASE_URL = "https://sensilence.vercel.app/api/";

    @GET("songs")
    Single<List<SongDto>> getSongs();

    @GET("songs")
    Single<List<SongDto>> getSongsByAlbum(@Query("q") String album);

    @GET("albums")
    Single<List<AlbumDto>> getAlbums();
}
