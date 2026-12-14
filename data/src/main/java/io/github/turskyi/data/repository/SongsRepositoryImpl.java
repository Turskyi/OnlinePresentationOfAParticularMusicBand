package io.github.turskyi.data.repository;

import android.content.Context;

import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.os.LocaleListCompat;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import javax.inject.Inject;

import dagger.hilt.android.qualifiers.ApplicationContext;
import io.github.turskyi.data.R;
import io.github.turskyi.data.local.AlbumDao;
import io.github.turskyi.data.local.SongDao;
import io.github.turskyi.data.local.entity.AlbumEntity;
import io.github.turskyi.data.local.entity.SongEntity;
import io.github.turskyi.data.remote.SensilenceApiService;
import io.github.turskyi.data.remote.dto.AlbumDto;
import io.github.turskyi.data.remote.dto.SongDto;
import io.github.turskyi.domain.entities.enums.Album;
import io.github.turskyi.domain.entities.pojo.Song;
import io.github.turskyi.domain.repository.SongsRepository;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Single;

public class SongsRepositoryImpl implements SongsRepository {
    public static final String KARAOKE_BASE_URL =
            "https://raw.githubusercontent.com/Turskyi/sensilence/main/public/audio/karaoke/";
    private static final String ZOMBI_INSTRUMENTAL_URL =
            "https://dl.dropboxusercontent.com/s/pn3bdn4erq4u1xs/vidchuttia_tyshi_zombi_instrumental.mp3?dl=1";

    private final Context applicationContext;
    private final SensilenceApiService apiService;
    private final SongDao songDao;
    private final AlbumDao albumDao;

    @Inject
    SongsRepositoryImpl(
            @ApplicationContext Context context,
            SensilenceApiService apiService,
            SongDao songDao,
            AlbumDao albumDao
    ) {
        this.applicationContext = context;
        this.apiService = apiService;
        this.songDao = songDao;
        this.albumDao = albumDao;
    }

    private Context getLocalizedContext() {
        LocaleListCompat locales = AppCompatDelegate.getApplicationLocales();
        if (locales.isEmpty()) {
            return applicationContext;
        }
        android.content.res.Configuration config = new android.content.res.Configuration(
                applicationContext.getResources().getConfiguration()
        );
        config.setLocales((android.os.LocaleList) locales.unwrap());
        return applicationContext.createConfigurationContext(config);
    }

    @Override
    public Observable<List<Song>> getSongsFromAlbum(String albumName) {
        Single<List<Song>> cachedQuery = songDao.getSongsByAlbum(albumName)
                .first(new ArrayList<SongEntity>())
                .map(entities -> mapEntitiesToDomain(entities));

        return NetworkBoundResource.load(
                () -> cachedQuery,
                () -> apiService.getSongs()
                        .flatMap(songs -> apiService.getAlbums()
                                .flatMap(albums -> saveAlbums(albums).andThen(Single.just(songs)))),
                (songs) -> saveFetchResult(albumName, songs),
                List::isEmpty,
                () -> fetchSongsForAlbum(albumName)
        );
    }

    private Completable saveAlbums(List<AlbumDto> albums) {
        List<AlbumEntity> entities = new ArrayList<>();
        for (AlbumDto dto : albums) {
            entities.add(new AlbumEntity(
                    dto.id,
                    dto.slug,
                    dto.category,
                    dto.title,
                    dto.band,
                    dto.coverUrl,
                    dto.sortOrder
            ));
        }
        return albumDao.clearAll().andThen(albumDao.insertAll(entities));
    }

    private static String resolveInstrumentalUrl(SongDto dto) {
        String albumTitle = dto.album != null ? dto.album.title : null;
        return instrumentalUrlOrFallback(
                albumTitle,
                dto.trackNumber,
                dto.title,
                dto.karaokeAudioUrl
        );
    }

    private static String resolveInstrumentalUrl(SongEntity entity) {
        return instrumentalUrlOrFallback(
                entity.album,
                entity.trackNumber,
                entity.title,
                entity.karaokeAudioUrl
        );
    }

    private static String resolveYoutubeVideoId(String albumTitle, int trackNumber, String title) {
        if (Album.SENSE_OF_SILENCE_LP.name.equals(albumTitle)) {
            if (trackNumber == 12 || (title != null && title.toLowerCase(Locale.ROOT).contains("весні"))) {
                return "OFyjjMAcnEI"; // «Навесні»
            }
        } else if (Album.ZOMBI.name.equals(albumTitle) || Album.CRIME.name.equals(albumTitle)) {
            if (title != null && title.contains("ゾンビ")) {
                return "jxNKNaM9rsA"; // ゾンビ (Japanese Zombi)
            }
            if (title != null && (title.toLowerCase(Locale.ROOT).contains("зомбі") || title.toLowerCase(Locale.ROOT).contains("zombi"))) {
                return "lJ2hAnzpEao"; // «Зомбі»
            }
        } else if (Album.ZIGMUND_AFRAID.name.equals(albumTitle)) {
            if (title != null && title.toLowerCase(Locale.ROOT).contains("pleasure was mine")) {
                return "qP3EHMQeFYM"; // Pleasure was mine
            }
        }
        return null;
    }

    /**
     * Songs without a dedicated karaoke file still show the microphone when an
     * official instrumental exists. «Зомбі», the Japanese cut «ゾンビ», and the
     * crime-album cut «Зомбі (album version)» all use the Zombi instrumental.
     */
    private static String instrumentalUrlOrFallback(
            String albumTitle,
            int trackNumber,
            String title,
            String karaokeUrl
    ) {
        if (karaokeUrl != null && !karaokeUrl.trim().isEmpty()) {
            return karaokeUrl;
        }
        if (Album.ZOMBI.name.equals(albumTitle)
                && (trackNumber == 1 || isJapaneseZombi(title))) {
            return ZOMBI_INSTRUMENTAL_URL;
        }
        if (Album.CRIME.name.equals(albumTitle) && isZombiAlbumVersion(title)) {
            return ZOMBI_INSTRUMENTAL_URL;
        }
        return karaokeUrl;
    }

    private static boolean isZombiAlbumVersion(String title) {
        return title != null && title.toLowerCase(Locale.ROOT).contains("album version");
    }

    private static boolean isJapaneseZombi(String title) {
        return title != null && title.contains("ゾンビ");
    }

    private String localizedBandName(String band) {
        Context localizedContext = getLocalizedContext();
        if ("SENSE_OF_SILENCE".equals(band)) {
            return localizedContext.getString(R.string.band_sense_of_silence);
        }
        if ("ZIGMUND_AFRAID".equals(band)) {
            return localizedContext.getString(R.string.band_zigmund_afraid);
        }
        return band;
    }

    private Single<List<Song>> saveFetchResult(String albumName, List<SongDto> songs) {
        List<SongEntity> entities = new ArrayList<>();
        for (SongDto dto : songs) {
            if (dto.album == null || dto.album.title == null
                    || !dto.album.title.equals(albumName)) {
                continue;
            }
            String id = dto.id != null ? dto.id : dto.album.slug + ":" + dto.trackNumber;
            entities.add(new SongEntity(
                    0,
                    id,
                    dto.title,
                    dto.album.title,
                    dto.album.category,
                    dto.band,
                    dto.trackNumber,
                    dto.coverUrl,
                    dto.audioUrl,
                    resolveInstrumentalUrl(dto),
                    dto.lyrics,
                    -1
            ));
        }
        if (entities.isEmpty()) {
            return Single.just(new ArrayList<Song>());
        }

        return songDao.clearAlbum(albumName)
                .andThen(songDao.insertAll(entities))
                .andThen(songDao.getSongsByAlbum(albumName).firstOrError())
                .map(this::mapEntitiesToDomain);
    }

    private List<Song> mapEntitiesToDomain(List<SongEntity> entities) {
        List<Song> songs = new ArrayList<>();
        for (SongEntity entity : entities) {
            String karaokeUrl = resolveInstrumentalUrl(entity);
            if (karaokeUrl != null && karaokeUrl.startsWith("/")) {
                karaokeUrl = "https://sensilence.vercel.app" + karaokeUrl;
            }
            String youtubeVideoId = resolveYoutubeVideoId(entity.album, entity.trackNumber, entity.title);
            songs.add(new Song(
                    localizedBandName(entity.band),
                    entity.album,
                    entity.title,
                    entity.imageResourceId,
                    entity.coverUrl != null ? entity.coverUrl : "",
                    entity.audioUrl,
                    entity.lyrics,
                    entity.lyrics != null ? applicationContext.getString(R.string.lyrics_author_label) : null,
                    null,
                    karaokeUrl,
                    youtubeVideoId
            ));
        }
        return songs;
    }

    private static String karaokeUrl(Context ctx, int fileNameResId) {
        return KARAOKE_BASE_URL + ctx.getString(fileNameResId).trim();
    }

    private List<Song> fetchSongsForAlbum(String albumName) {
        Context ctx = getLocalizedContext();
        List<Song> songs = new ArrayList<>();

        if (Album.SENSE_OF_SILENCE_LP.name.equals(albumName)) {
            songs.add(createSong(ctx, R.string.band_sense_of_silence, Album.SENSE_OF_SILENCE_LP.name, R.string.song_name_winter, R.drawable.logo_black, R.string.image_logo_black, R.string.audio_winter, R.string.lyrics_winter, 0, "https://www.pisni.org.ua/songs/6213178.html", karaokeUrl(ctx, R.string.karaoke_winter)));
            songs.add(createSong(ctx, R.string.band_sense_of_silence, Album.SENSE_OF_SILENCE_LP.name, R.string.song_name_noli_respicere, R.drawable.logo_black, R.string.image_logo_black, R.string.audio_noli_respicere, R.string.lyrics_noli_respicere, 0, "https://www.pisni.org.ua/songs/9213181.html", karaokeUrl(ctx, R.string.karaoke_noli_respicere)));
            songs.add(createSong(ctx, R.string.band_sense_of_silence, Album.SENSE_OF_SILENCE_LP.name, R.string.song_name_last_time, R.drawable.logo_black, R.string.image_logo_black, R.string.audio_last_time, R.string.lyrics_last_time, 0, "https://www.pisni.org.ua/songs/8213256.html", karaokeUrl(ctx, R.string.karaoke_last_time)));
            songs.add(createSong(ctx, R.string.band_sense_of_silence, Album.SENSE_OF_SILENCE_LP.name, R.string.song_name_taste_of_my_oblivion, R.drawable.logo_black, R.string.image_logo_black, R.string.audio_taste_of_my_oblivion, R.string.lyrics_taste_of_my_oblivion, 0, "https://www.pisni.org.ua/songs/5213242.html", karaokeUrl(ctx, R.string.karaoke_taste_of_my_oblivion)));
            songs.add(createSong(ctx, R.string.band_sense_of_silence, Album.SENSE_OF_SILENCE_LP.name, R.string.song_name_rays, R.drawable.logo_black, R.string.image_logo_black, R.string.audio_rays, R.string.lyrics_rays, 0, "https://www.pisni.org.ua/songs/3213261.html", karaokeUrl(ctx, R.string.karaoke_rays)));
            songs.add(createSong(ctx, R.string.band_sense_of_silence, Album.SENSE_OF_SILENCE_LP.name, R.string.song_name_abyss, R.drawable.logo_black, R.string.image_logo_black, R.string.audio_abyss, R.string.lyrics_abyss, 0, "https://www.pisni.org.ua/songs/4213230.html", karaokeUrl(ctx, R.string.karaoke_abyss)));
            songs.add(createSong(ctx, R.string.band_sense_of_silence, Album.SENSE_OF_SILENCE_LP.name, R.string.song_name_not_the_end, R.drawable.logo_black, R.string.image_logo_black, R.string.audio_not_the_end, R.string.lyrics_not_the_end, 0, "https://www.pisni.org.ua/songs/3213121.html", karaokeUrl(ctx, R.string.karaoke_not_the_end)));
            songs.add(createSong(ctx, R.string.band_sense_of_silence, Album.SENSE_OF_SILENCE_LP.name, R.string.song_name_fear_again, R.drawable.logo_black, R.string.image_logo_black, R.string.audio_fear_again, R.string.lyrics_fear_again, 0, "https://www.pisni.org.ua/songs/6213195.html", karaokeUrl(ctx, R.string.karaoke_fear_again)));
            songs.add(createSong(ctx, R.string.band_sense_of_silence, Album.SENSE_OF_SILENCE_LP.name, R.string.song_name_in_half, R.drawable.logo_black, R.string.image_logo_black, R.string.audio_in_half, R.string.lyrics_in_half, 0, "https://www.pisni.org.ua/songs/2213165.html", karaokeUrl(ctx, R.string.karaoke_in_half)));
            songs.add(createSong(ctx, R.string.band_sense_of_silence, Album.SENSE_OF_SILENCE_LP.name, R.string.song_name_wrist, R.drawable.logo_black, R.string.image_logo_black, R.string.audio_wrist, R.string.lyrics_wrist, 0, "https://www.pisni.org.ua/songs/6213151.html", karaokeUrl(ctx, R.string.karaoke_wrist)));
            songs.add(createSong(ctx, R.string.band_sense_of_silence, Album.SENSE_OF_SILENCE_LP.name, R.string.song_name_falling, R.drawable.logo_black, R.string.image_logo_black, R.string.audio_falling, R.string.lyrics_falling, 0, "https://www.pisni.org.ua/songs/4213134.html", karaokeUrl(ctx, R.string.karaoke_falling)));
            songs.add(createSong(ctx, R.string.band_sense_of_silence, Album.SENSE_OF_SILENCE_LP.name, R.string.song_name_in_the_spring, R.drawable.logo_black, R.string.image_logo_black, R.string.audio_in_the_spring, R.string.lyrics_in_the_spring, 0, "https://nashe.com.ua/song/15279/album/875/", karaokeUrl(ctx, R.string.karaoke_in_the_spring)));
            songs.add(createSong(ctx, R.string.band_sense_of_silence, Album.SENSE_OF_SILENCE_LP.name, R.string.song_name_alesia, R.drawable.logo_black, R.string.image_logo_black, R.string.audio_alesia, R.string.lyrics_alesia, R.string.author_alesia, "https://nashe.com.ua/song/15271", karaokeUrl(ctx, R.string.karaoke_alesia)));
        } else if (Album.ZOMBI.name.equals(albumName)) {
            songs.add(createSong(ctx, R.string.band_sense_of_silence, Album.ZOMBI.name, R.string.song_name_zombi, R.drawable.zombi, R.string.image_zombi, R.string.audio_zombi, R.string.lyrics_zombi, 0, "https://www.pisni.org.ua/songs/8347676.html", ctx.getString(R.string.audio_zombie_instrumental).trim()));
            songs.add(createSong(ctx, R.string.band_sense_of_silence, Album.ZOMBI.name, R.string.song_name_zombi_dubstep, R.drawable.zombi, R.string.image_zombi, R.string.audio_zombi_dubstep, R.string.lyrics_zombi, 0, "https://www.pisni.org.ua/songs/8347676.html", null));
            songs.add(createSong(ctx, R.string.band_sense_of_silence, Album.ZOMBI.name, R.string.song_name_japanese_zombie, R.drawable.zombi, R.string.image_zombi, R.string.audio_japanese_zombie, R.string.lyrics_japanese_zombie, R.string.author_japanese_zombie, null, ctx.getString(R.string.audio_zombie_instrumental).trim()));
            songs.add(createSong(ctx, R.string.band_sense_of_silence, Album.ZOMBI.name, R.string.song_name_zombie_instrumental, R.drawable.zombi, R.string.image_zombi, R.string.audio_zombie_instrumental, R.string.lyrics_zombi, 0, "https://www.pisni.org.ua/songs/8347676.html", null));
        } else if (Album.CRIME.name.equals(albumName)) {
            songs.add(createSong(ctx, R.string.band_sense_of_silence, Album.CRIME.name, R.string.song_name_to_astarta, R.drawable.pic_crime_cover, R.string.image_crime_cover, R.string.audio_to_astarta, R.string.lyrics_to_astarta, 0, null, karaokeUrl(ctx, R.string.karaoke_to_astarta)));
            songs.add(createSong(ctx, R.string.band_sense_of_silence, Album.CRIME.name, R.string.song_name_angelscream, R.drawable.pic_crime_cover, R.string.image_crime_cover, R.string.audio_angelscream, R.string.lyrics_angelscream, 0, null, karaokeUrl(ctx, R.string.karaoke_angelscream)));
            songs.add(createSong(ctx, R.string.band_sense_of_silence, Album.CRIME.name, R.string.song_name_zombi_album, R.drawable.pic_crime_cover, R.string.image_crime_cover, R.string.audio_zombi_album_version, R.string.lyrics_zombi, 0, "https://www.pisni.org.ua/songs/8347676.html", ctx.getString(R.string.audio_zombie_instrumental).trim()));
            songs.add(createSong(ctx, R.string.band_sense_of_silence, Album.CRIME.name, R.string.song_name_did_not_want, R.drawable.pic_crime_cover, R.string.image_crime_cover, R.string.audio_did_not_want, R.string.lyrics_did_not_want, 0, null, karaokeUrl(ctx, R.string.karaoke_did_not_want)));
            songs.add(createSong(ctx, R.string.band_sense_of_silence, Album.CRIME.name, R.string.song_name_crime, R.drawable.pic_crime_cover, R.string.image_crime_cover, R.string.audio_crime, R.string.lyrics_crime, 0, null, karaokeUrl(ctx, R.string.karaoke_crime)));
        } else if (Album.SINGLES.name.equals(albumName)) {
            songs.add(createSong(ctx, R.string.band_sense_of_silence, Album.SINGLES.name, R.string.song_name_noli_respicere_rmx, R.drawable.vt_dnb120, R.string.image_vt_dnb, R.string.audio_noli_respicere_rmx, 0, 0, null, null));
            songs.add(createSong(ctx, R.string.band_sense_of_silence, Album.SINGLES.name, R.string.song_name_fly_away, R.drawable.pic_vt_cover, R.string.image_vt_cover, R.string.audio_fly_away, R.string.lyrics_fly_away, 0, "https://www.pisni.org.ua/songs/4347685.html", karaokeUrl(ctx, R.string.karaoke_fly_away)));
            songs.add(createSong(ctx, R.string.band_sense_of_silence, Album.SINGLES.name, R.string.song_name_whisper, R.drawable.pic_whisper_cover, R.string.image_whisper_cover, R.string.audio_whisper, R.string.lyrics_whisper, 0, null, karaokeUrl(ctx, R.string.karaoke_whisper)));
            songs.add(createSong(ctx, R.string.band_sense_of_silence, Album.SINGLES.name, R.string.song_name_hate_number, R.drawable.pic_hate_number_cover, R.string.image_hate_number_cover, R.string.audio_hate_number, R.string.lyrics_hate_number, 0, "https://sonichits.com/video/Відчуття.Тиші/Число_ненависті", karaokeUrl(ctx, R.string.karaoke_hate_number)));
        } else if (Album.ZIGMUND_AFRAID.name.equals(albumName)) {
            songs.add(createSong(ctx, R.string.band_zigmund_afraid, Album.ZIGMUND_AFRAID.name, R.string.song_name_abroad, R.drawable.ic_za, R.string.image_za, R.string.audio_abroad, R.string.lyrics_abroad, 0, null, karaokeUrl(ctx, R.string.karaoke_abroad)));
            songs.add(createSong(ctx, R.string.band_zigmund_afraid, Album.ZIGMUND_AFRAID.name, R.string.song_name_abroad_rmx, R.drawable.vt_dnb120, R.string.image_vt_dnb, R.string.audio_abroad_rmx, 0, 0, null, null));
            songs.add(createSong(ctx, R.string.band_zigmund_afraid, Album.ZIGMUND_AFRAID.name, R.string.song_name_pleasure_was_mine, R.drawable.pwm, R.string.image_pwm, R.string.audio_pleasure_was_mine, R.string.lyrics_pleasure_was_mine, R.string.author_pleasure_was_mine, "https://zigmundafraid.bandcamp.com/", karaokeUrl(ctx, R.string.karaoke_pleasure_was_mine)));
        }
        return songs;
    }

    private Song createSong(
            Context ctx,
            int bandResId,
            String albumName,
            int nameResId,
            int imageResId,
            int imageResourceResId,
            int audioLinkResId,
            int lyricsResId,
            int authorResId,
            String sourceUrl,
            String instrumentalUrl
    ) {
        String bandName = ctx.getString(bandResId);
        String songName = ctx.getString(nameResId);
        String imageResource = ctx.getString(imageResourceResId);
        String audioLink = ctx.getString(audioLinkResId).trim();
        String lyrics = lyricsResId != 0 ? ctx.getString(lyricsResId) : null;
        String resolvedAuthor;
        if (authorResId != 0) {
            resolvedAuthor = ctx.getString(authorResId);
        } else {
            resolvedAuthor = lyrics != null ? ctx.getString(R.string.lyrics_author_label) : null;
        }

        int trackNumber = 0;
        if (albumName.equals(Album.SENSE_OF_SILENCE_LP.name) && songName.contains("весні")) {
            trackNumber = 12;
        }
        String youtubeVideoId = resolveYoutubeVideoId(albumName, trackNumber, songName);

        return new Song(
                bandName,
                albumName,
                songName,
                imageResId,
                imageResource,
                audioLink,
                lyrics,
                resolvedAuthor,
                sourceUrl,
                instrumentalUrl,
                youtubeVideoId
        );
    }
}
