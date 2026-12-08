package io.github.turskyi.data.local;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

import io.github.turskyi.data.local.entity.AlbumEntity;
import io.reactivex.rxjava3.core.Completable;

@Dao
public interface AlbumDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    Completable insertAll(List<AlbumEntity> albums);

    @Query("DELETE FROM albums")
    Completable clearAll();
}
