package io.github.turskyi.data.local;

import androidx.room.Database;
import androidx.room.RoomDatabase;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

import io.github.turskyi.data.local.entity.AlbumEntity;
import io.github.turskyi.data.local.entity.SongEntity;

@Database(entities = {SongEntity.class, AlbumEntity.class}, version = 2, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {
    public static final Migration MIGRATION_1_2 = new Migration(1, 2) {
        @Override
        public void migrate(SupportSQLiteDatabase database) {
            database.execSQL("ALTER TABLE table_songs ADD COLUMN remote_id TEXT");
            database.execSQL("ALTER TABLE table_songs ADD COLUMN album_category TEXT");
            database.execSQL("ALTER TABLE table_songs ADD COLUMN track_number INTEGER NOT NULL DEFAULT 0");
            database.execSQL("ALTER TABLE table_songs ADD COLUMN cover_url TEXT");
            database.execSQL("ALTER TABLE table_songs ADD COLUMN karaoke_audio_url TEXT");
            database.execSQL("ALTER TABLE table_songs ADD COLUMN lyrics TEXT");
            database.execSQL("CREATE TABLE IF NOT EXISTS albums (id TEXT NOT NULL, slug TEXT, category TEXT, title TEXT, band TEXT, coverUrl TEXT, sortOrder INTEGER NOT NULL, PRIMARY KEY(id))");
        }
    };

    public abstract SongDao songDao();

    public abstract AlbumDao albumDao();
}
