package io.github.turskyi.domain.repository;

import java.util.List;

import io.github.turskyi.domain.entities.pojo.Song;
import io.reactivex.rxjava3.core.Observable;

public interface SongsRepository {
    Observable<List<Song>> getSongsFromAlbum(String album);
}
