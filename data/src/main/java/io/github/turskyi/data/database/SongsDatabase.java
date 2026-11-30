package io.github.turskyi.data.database;

import static io.github.turskyi.data.entity.SongEntity.COLUMN_ALBUM;
import static io.github.turskyi.data.entity.SongEntity.COLUMN_AUDIO_LINK;
import static io.github.turskyi.data.entity.SongEntity.COLUMN_AUTHOR;
import static io.github.turskyi.data.entity.SongEntity.COLUMN_BAND;
import static io.github.turskyi.data.entity.SongEntity.COLUMN_ID;
import static io.github.turskyi.data.entity.SongEntity.COLUMN_IMAGE_RES;
import static io.github.turskyi.data.entity.SongEntity.COLUMN_IMAGE_RES_ID;
import static io.github.turskyi.data.entity.SongEntity.COLUMN_LYRICS;
import static io.github.turskyi.data.entity.SongEntity.COLUMN_NAME;
import static io.github.turskyi.data.entity.SongEntity.COLUMN_SOURCE_URL;
import static io.github.turskyi.data.entity.SongEntity.TABLE_SONGS;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteException;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.os.LocaleListCompat;
import androidx.room.Database;
import androidx.room.OnConflictStrategy;
import androidx.room.RoomDatabase;
import androidx.sqlite.db.SupportSQLiteDatabase;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import javax.inject.Inject;

import io.github.turskyi.data.R;
import io.github.turskyi.data.entity.SongEntity;
import io.github.turskyi.domain.entities.enums.Album;

@Database(
        version = 2,
        entities = {SongEntity.class}
)
public abstract class SongsDatabase extends RoomDatabase {
    private static void recreateTable(SupportSQLiteDatabase db) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_SONGS);
        db.execSQL("CREATE TABLE " + TABLE_SONGS + "("
                + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, "
                + COLUMN_BAND + " TEXT, "
                + COLUMN_ALBUM + " TEXT, "
                + COLUMN_NAME + " TEXT, "
                + COLUMN_IMAGE_RES_ID + " INTEGER NOT NULL, "
                + COLUMN_IMAGE_RES + " TEXT, "
                + COLUMN_AUDIO_LINK + " TEXT, "
                + COLUMN_LYRICS + " TEXT, "
                + COLUMN_AUTHOR + " TEXT, "
                + COLUMN_SOURCE_URL + " TEXT)");
    }

    public abstract SongDao getSongDao();

    public static class Callback extends RoomDatabase.Callback {

        private final Context applicationContext;

        @Inject
        public Callback(Context context) {
            applicationContext = context;
        }

        private Context getLocalizedContext() {
            LocaleListCompat locales = AppCompatDelegate.getApplicationLocales();
            if (locales.isEmpty()) {
                return applicationContext;
            }
            android.content.res.Configuration config = new android.content.res.Configuration(applicationContext.getResources().getConfiguration());
            config.setLocales((android.os.LocaleList) locales.unwrap());
            return applicationContext.createConfigurationContext(config);
        }

        @Override
        public void onOpen(@NonNull SupportSQLiteDatabase db) {
            super.onOpen(db);
            db.query("PRAGMA synchronous = OFF");
            recreateTable(db);
            insertValuesInTable(db);
        }

        @Override
        public void onDestructiveMigration(@NonNull SupportSQLiteDatabase db) {
            super.onDestructiveMigration(db);
            insertValuesInTable(db);
        }

        @Override
        public void onCreate(@NonNull SupportSQLiteDatabase db) {
            super.onCreate(db);
            insertValuesInTable(db);
        }

        private void fillBonusAlbum(@NonNull SupportSQLiteDatabase db) {
            Context ctx = getLocalizedContext();
            List<String> bonusNames = Arrays.asList(
                    ctx.getString(R.string.song_name_noli_respicere_rmx),
                    ctx.getString(R.string.song_name_fly_away),
                    ctx.getString(R.string.song_name_whisper),
                    ctx.getString(R.string.song_name_hate_number)
            );

            List<Integer> bonusImageResourceIds = Arrays.asList(
                    R.drawable.vt_dnb120,
                    R.drawable.pic_vt_cover,
                    R.drawable.pic_whisper_cover,
                    R.drawable.pic_hate_number_cover
            );

            List<String> bonusImageLinks = Arrays.asList(
                    ctx.getString(R.string.image_vt_dnb),
                    ctx.getString(R.string.image_vt_cover),
                    ctx.getString(R.string.image_whisper_cover),
                    ctx.getString(R.string.image_hate_number_cover)
            );

            List<String> bonusLinks = Arrays.asList(
                    ctx.getString(R.string.audio_noli_respicere_rmx),
                    ctx.getString(R.string.audio_fly_away),
                    ctx.getString(R.string.audio_whisper),
                    ctx.getString(R.string.audio_hate_number)
            );

            fillAlbum(
                    db,
                    ctx.getString(R.string.band_sense_of_silence),
                    Album.BONUS.name,
                    bonusNames,
                    bonusImageResourceIds,
                    bonusImageLinks,
                    bonusLinks
            );
        }

        private void fillSenseOfSilenceLpAlbum(SupportSQLiteDatabase db) {
            Context ctx = getLocalizedContext();
            List<String> senseOfSilenceNames = Arrays.asList(
                    ctx.getString(R.string.song_name_winter),
                    ctx.getString(R.string.song_name_noli_respicere),
                    ctx.getString(R.string.song_name_last_time),
                    ctx.getString(R.string.song_name_taste_of_my_oblivion),
                    ctx.getString(R.string.song_name_rays),
                    ctx.getString(R.string.song_name_abyss),
                    ctx.getString(R.string.song_name_not_the_end),
                    ctx.getString(R.string.song_name_fear_again),
                    ctx.getString(R.string.song_name_in_half),
                    ctx.getString(R.string.song_name_wrist),
                    ctx.getString(R.string.song_name_falling),
                    ctx.getString(R.string.song_name_in_the_spring),
                    ctx.getString(R.string.song_name_alesia)
            );

            List<Integer> senseOfSilenceImageResourceIds = new ArrayList<>(Collections.nCopies(
                    senseOfSilenceNames.size(),
                    R.drawable.logo_black
            ));

            List<String> senseOfSilenceImageResources = new ArrayList<>(Collections.nCopies(
                    senseOfSilenceNames.size(),
                    ctx.getString(R.string.image_logo_black)
            ));

            List<String> senseOfSilenceLinks = Arrays.asList(
                    ctx.getString(R.string.audio_winter),
                    ctx.getString(R.string.audio_noli_respicere),
                    ctx.getString(R.string.audio_last_time),
                    ctx.getString(R.string.audio_taste_of_my_oblivion),
                    ctx.getString(R.string.audio_rays),
                    ctx.getString(R.string.audio_abyss),
                    ctx.getString(R.string.audio_not_the_end),
                    ctx.getString(R.string.audio_fear_again),
                    ctx.getString(R.string.audio_in_half),
                    ctx.getString(R.string.audio_wrist),
                    ctx.getString(R.string.audio_falling),
                    ctx.getString(R.string.audio_in_the_spring),
                    ctx.getString(R.string.audio_alesia)
            );

            fillAlbum(
                    db,
                    ctx.getString(R.string.band_sense_of_silence),
                    Album.SENSE_OF_SILENCE_LP.name,
                    senseOfSilenceNames,
                    senseOfSilenceImageResourceIds,
                    senseOfSilenceImageResources,
                    senseOfSilenceLinks
            );
        }

        private void fillZombiAlbum(SupportSQLiteDatabase db) {
            Context ctx = getLocalizedContext();
            List<String> zombiNames = Arrays.asList(
                    ctx.getString(R.string.song_name_zombi),
                    ctx.getString(R.string.song_name_zombi_dubstep),
                    ctx.getString(R.string.song_name_japanese_zombie),
                    ctx.getString(R.string.song_name_zombie_instrumental)
            );

            List<Integer> zombiImageResourceIds = new ArrayList<>(Collections.nCopies(
                    zombiNames.size(),
                    R.drawable.zombi
            ));

            List<String> zombiImageResources = new ArrayList<>(Collections.nCopies(
                    zombiNames.size(),
                    ctx.getString(R.string.image_zombi)
            ));

            List<String> zombiLinks = Arrays.asList(
                    ctx.getString(R.string.audio_zombi),
                    ctx.getString(R.string.audio_zombi_dubstep),
                    ctx.getString(R.string.audio_japanese_zombie),
                    ctx.getString(R.string.audio_zombie_instrumental)
            );

            fillAlbum(
                    db,
                    ctx.getString(R.string.band_sense_of_silence),
                    Album.ZOMBI.name,
                    zombiNames,
                    zombiImageResourceIds,
                    zombiImageResources,
                    zombiLinks
            );
        }

        private void fillCrimeAlbum(SupportSQLiteDatabase db) {
            Context ctx = getLocalizedContext();
            List<String> crimeNames = Arrays.asList(
                    ctx.getString(R.string.song_name_to_astarta),
                    ctx.getString(R.string.song_name_angelscream),
                    ctx.getString(R.string.song_name_zombi_album),
                    ctx.getString(R.string.song_name_did_not_want),
                    ctx.getString(R.string.song_name_crime)
            );

            List<Integer> crimeImageResourceIds = new ArrayList<>(Collections.nCopies(
                    crimeNames.size(),
                    R.drawable.pic_crime_cover
            ));

            List<String> crimeImageResources = new ArrayList<>(Collections.nCopies(
                    crimeNames.size(),
                    ctx.getString(R.string.image_crime_cover)
            ));

            List<String> crimeLinks = Arrays.asList(
                    ctx.getString(R.string.audio_to_astarta),
                    ctx.getString(R.string.audio_angelscream),
                    ctx.getString(R.string.audio_zombi_album_version),
                    ctx.getString(R.string.audio_did_not_want),
                    ctx.getString(R.string.audio_crime)
            );

            fillAlbum(
                    db,
                    ctx.getString(R.string.band_sense_of_silence),
                    Album.CRIME.name,
                    crimeNames,
                    crimeImageResourceIds,
                    crimeImageResources,
                    crimeLinks
            );
        }

        private void fillZigmundAfraidAlbum(SupportSQLiteDatabase db) {
            Context ctx = getLocalizedContext();
            List<String> zigmundAfraidNames = Arrays.asList(
                    ctx.getString(R.string.song_name_abroad),
                    ctx.getString(R.string.song_name_abroad_rmx),
                    ctx.getString(R.string.song_name_pleasure_was_mine)
            );

            List<Integer> zigmundAfraidImageResourceIds = Arrays.asList(
                    R.drawable.ic_za,
                    R.drawable.vt_dnb120,
                    R.drawable.pwm
            );

            List<String> zigmundAfraidImageResources = Arrays.asList(
                    ctx.getString(R.string.image_za),
                    ctx.getString(R.string.image_vt_dnb),
                    ctx.getString(R.string.image_pwm)
            );

            List<String> zigmundAfraidLinks = Arrays.asList(
                    ctx.getString(R.string.audio_abroad),
                    ctx.getString(R.string.audio_abroad_rmx),
                    ctx.getString(R.string.audio_pleasure_was_mine)
            );

            fillAlbum(
                    db,
                    ctx.getString(R.string.band_zigmund_afraid),
                    Album.ZIGMUND_AFRAID.name,
                    zigmundAfraidNames,
                    zigmundAfraidImageResourceIds,
                    zigmundAfraidImageResources,
                    zigmundAfraidLinks
            );
        }

        private void putLyricsMetadata(
                ContentValues values,
                Context context,
                String songName
        ) {
            int lyricsResourceId = 0;
            String sourceUrl = null;

            if (songName.equals(context.getString(R.string.song_name_abyss))) {
                lyricsResourceId = R.string.lyrics_abyss;
                sourceUrl = "https://www.pisni.org.ua/songs/4213230.html";
            } else if (songName.equals(context.getString(R.string.song_name_fly_away))) {
                lyricsResourceId = R.string.lyrics_fly_away;
                sourceUrl = "https://www.pisni.org.ua/songs/4347685.html";
            } else if (songName.equals(context.getString(R.string.song_name_last_time))) {
                lyricsResourceId = R.string.lyrics_last_time;
                sourceUrl = "https://www.pisni.org.ua/songs/8213256.html";
            } else if (songName.equals(context.getString(R.string.song_name_wrist))) {
                lyricsResourceId = R.string.lyrics_wrist;
                sourceUrl = "https://www.pisni.org.ua/songs/6213151.html";
            } else if (songName.equals(context.getString(R.string.song_name_winter))) {
                lyricsResourceId = R.string.lyrics_winter;
                sourceUrl = "https://www.pisni.org.ua/songs/6213178.html";
            } else if (songName.equals(context.getString(R.string.song_name_fear_again))) {
                lyricsResourceId = R.string.lyrics_fear_again;
                sourceUrl = "https://www.pisni.org.ua/songs/6213195.html";
            } else if (songName.equals(context.getString(R.string.song_name_zombi))
                    || songName.equals(context.getString(R.string.song_name_zombi_album))) {
                lyricsResourceId = R.string.lyrics_zombi;
                sourceUrl = "https://www.pisni.org.ua/songs/8347676.html";
            } else if (songName.equals(context.getString(R.string.song_name_in_the_spring))) {
                lyricsResourceId = R.string.lyrics_in_the_spring;
                sourceUrl = "https://nashe.com.ua/song/15279/album/875/";
            } else if (songName.equals(context.getString(R.string.song_name_in_half))) {
                lyricsResourceId = R.string.lyrics_in_half;
                sourceUrl = "https://www.pisni.org.ua/songs/2213165.html";
            } else if (songName.equals(context.getString(R.string.song_name_not_the_end))) {
                lyricsResourceId = R.string.lyrics_not_the_end;
                sourceUrl = "https://www.pisni.org.ua/songs/3213121.html";
            } else if (songName.equals(context.getString(R.string.song_name_falling))) {
                lyricsResourceId = R.string.lyrics_falling;
                sourceUrl = "https://www.pisni.org.ua/songs/4213134.html";
            } else if (songName.equals(context.getString(R.string.song_name_rays))) {
                lyricsResourceId = R.string.lyrics_rays;
                sourceUrl = "https://www.pisni.org.ua/songs/3213261.html";
            } else if (songName.equals(context.getString(R.string.song_name_taste_of_my_oblivion))) {
                lyricsResourceId = R.string.lyrics_taste_of_my_oblivion;
                sourceUrl = "https://www.pisni.org.ua/songs/5213242.html";
            } else if (songName.equals(context.getString(R.string.song_name_noli_respicere))) {
                lyricsResourceId = R.string.lyrics_noli_respicere;
                sourceUrl = "https://www.pisni.org.ua/songs/9213181.html";
            } else if (songName.equals(context.getString(R.string.song_name_hate_number))) {
                lyricsResourceId = R.string.lyrics_hate_number;
                sourceUrl = "https://sonichits.com/video/%D0%92%D1%96%D0%B4%D1%87%D1%83%D1%82%D1%82%D1%8F.%D0%A2%D0%B8%D1%88%D1%96/%D0%A7%D0%B8%D1%81%D0%BB%D0%BE_%D0%BD%D0%B5%D0%BD%D0%B0%D0%B2%D0%B8%D1%81%D1%82%D1%96";
            }

            if (lyricsResourceId != 0) {
                values.put(COLUMN_LYRICS, context.getString(lyricsResourceId));
                values.put(COLUMN_AUTHOR, "Євген Довгий");
                values.put(COLUMN_SOURCE_URL, sourceUrl);
            }
        }

        private void fillAlbum(
                SupportSQLiteDatabase db,
                String bandName,
                String albumName,
                List<String> names,
                List<Integer> imageResourceIds,
                List<String> imageLinks,
                List<String> links
        ) {
            Context context = getLocalizedContext();
            for (int i = 0; i < names.size(); i++) {
                ContentValues contentValues = new ContentValues();
                contentValues.put(COLUMN_BAND, bandName);
                contentValues.put(COLUMN_ALBUM, albumName);
                contentValues.put(COLUMN_NAME, names.get(i));
                contentValues.put(COLUMN_IMAGE_RES_ID, imageResourceIds.get(i));
                contentValues.put(COLUMN_IMAGE_RES, imageLinks.get(i));
                contentValues.put(COLUMN_AUDIO_LINK, links.get(i));
                putLyricsMetadata(contentValues, context, names.get(i));
                try {
                    db.insert(TABLE_SONGS, OnConflictStrategy.REPLACE, contentValues);
                } catch (SQLiteException e) {
                    recreateTable(db);
                }
            }
        }

        private void insertValuesInTable(@NonNull SupportSQLiteDatabase db) {
            db.query("PRAGMA journal_mode = MEMORY");
            fillSenseOfSilenceLpAlbum(db);
            fillZombiAlbum(db);
            fillCrimeAlbum(db);
            fillBonusAlbum(db);
            fillZigmundAfraidAlbum(db);
        }
    }
}
