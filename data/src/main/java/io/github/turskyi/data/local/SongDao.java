package io.github.turskyi.data.local;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

import io.github.turskyi.data.local.entity.SongEntity;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Flowable;

@Dao
public interface SongDao {
    @Query("SELECT * FROM table_songs WHERE album = :albumName ORDER BY track_number ASC")
    Flowable<List<SongEntity>> getSongsByAlbum(String albumName);

    @Query("SELECT * FROM table_songs WHERE album_category = :category ORDER BY track_number ASC")
    Flowable<List<SongEntity>> getSongsByCategory(String category);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    Completable insertAll(List<SongEntity> songs);

    @Query("DELETE FROM table_songs WHERE album = :albumName")
    Completable clearAlbum(String albumName);

    @Query("DELETE FROM table_songs")
    Completable clearAll();
}
