package com.music.android.sensilence.di;

import static com.music.android.sensilence.BuildConfig.DATABASE_SONGS;

import android.app.Application;

import androidx.room.Room;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

import javax.inject.Singleton;

import dagger.Module;
import dagger.Provides;
import dagger.hilt.InstallIn;
import dagger.hilt.components.SingletonComponent;
import io.github.turskyi.data.database.SongDao;
import io.github.turskyi.data.database.SongsDatabase;
import io.reactivex.rxjava3.disposables.CompositeDisposable;

@Module
@InstallIn(SingletonComponent.class)
public class AppModule {
    private static final Migration MIGRATION_1_2 = new Migration(1, 2) {
        @Override
        public void migrate(SupportSQLiteDatabase database) {
            database.execSQL("ALTER TABLE table_songs ADD COLUMN lyrics TEXT");
            database.execSQL("ALTER TABLE table_songs ADD COLUMN author TEXT");
            database.execSQL("ALTER TABLE table_songs ADD COLUMN source_url TEXT");
        }
    };

    AppModule() {
    }

    @Provides
    public CompositeDisposable providesCompositeDisposable() {
        return new CompositeDisposable();
    }

    @Singleton
    @Provides
    SongsDatabase.Callback provideDatabaseCallback(Application app) {
        return new SongsDatabase.Callback(app);
    }

    @Provides
    @Singleton
    public SongsDatabase provideDatabase(Application app, SongsDatabase.Callback callback) {
        return Room.databaseBuilder(app, SongsDatabase.class, DATABASE_SONGS)
                .addMigrations(MIGRATION_1_2)
                .addCallback(callback)
                .fallbackToDestructiveMigration()
                .build();
    }

    @Provides
    public SongDao provideSongDao(SongsDatabase database) {
        return database.getSongDao();
    }
}