package com.music.android.sensilence.features.widget;

import androidx.annotation.NonNull;
import androidx.annotation.StringRes;

import com.music.android.sensilence.R;

import java.util.List;
import java.util.Random;

import io.github.turskyi.domain.entities.enums.Album;

/**
 * Curated lyric excerpts paired with the Sense of Silence song they belong to.
 */
public final class LyricQuoteCatalog {
    private static final List<LyricQuote> QUOTES = List.of(new LyricQuote(
            "Де немає болю і завжди весна твоя,\nЯ повернуся туди! Я знайду слова,\nЩо зруйнують відстань, знищать прірви лід",
            Album.SENSE_OF_SILENCE_LP,
            R.string.album_sense_of_silence,
            R.string.song_name_winter,
            R.string.audio_winter
    ), new LyricQuote(
            "В повітрі розбите сяйво води,\nНе зможу, не встигну, повернуся туди!",
            Album.SENSE_OF_SILENCE_LP,
            R.string.album_sense_of_silence,
            R.string.song_name_winter,
            R.string.audio_winter
    ), new LyricQuote(
            "Просто іди... Пробач за все...\nЗабудь мене... Не обертайся...",
            Album.SENSE_OF_SILENCE_LP,
            R.string.album_sense_of_silence,
            R.string.song_name_noli_respicere,
            R.string.audio_noli_respicere
    ), new LyricQuote(
            "Я бачу сонце, бачу сміх,\nЯ бачу, ти від щастя плачеш,\n" +
                    "Зника зими підступний сніг",
            Album.SENSE_OF_SILENCE_LP,
            R.string.album_sense_of_silence,
            R.string.song_name_noli_respicere,
            R.string.audio_noli_respicere
    ), new LyricQuote(
            "Стій! У погляді сірому біль бринить.\nСтій! Залишся зі мною хоча б на мить.",
            Album.SENSE_OF_SILENCE_LP,
            R.string.album_sense_of_silence,
            R.string.song_name_last_time,
            R.string.audio_last_time
    ), new LyricQuote(
            "В моїм забутті\nЯ бачу безодню і небо...\nТам ми є разом",
            Album.SENSE_OF_SILENCE_LP,
            R.string.album_sense_of_silence,
            R.string.song_name_last_time,
            R.string.audio_last_time
    ), new LyricQuote(
            "Цілунок твій – ґенеза холоду...\nІ пальці линуть до тепла,\n" +
                    "Жевріючи тремтить зола",
            Album.SENSE_OF_SILENCE_LP,
            R.string.album_sense_of_silence,
            R.string.song_name_taste_of_my_oblivion,
            R.string.audio_taste_of_my_oblivion
    ), new LyricQuote(
            "У сонці зникатиму,\nЗа спиною лишивши ніч...",
            Album.SENSE_OF_SILENCE_LP,
            R.string.album_sense_of_silence,
            R.string.song_name_taste_of_my_oblivion,
            R.string.audio_taste_of_my_oblivion
    ), new LyricQuote(
            "У променях все зникає і я втрачаю зір,\nІ в сонця тебе немає, ти линеш вище гір...",
            Album.SENSE_OF_SILENCE_LP,
            R.string.album_sense_of_silence,
            R.string.song_name_rays,
            R.string.audio_rays
    ), new LyricQuote(
            "Повір, ми будем разом, допоки я бачу сни...",
            Album.SENSE_OF_SILENCE_LP,
            R.string.album_sense_of_silence,
            R.string.song_name_rays,
            R.string.audio_rays
    ), new LyricQuote(
            "Спи в мені, моя жива безодня...\nПогляд твій слова на стелі пише,\nЯ ж сліпий й німий у нашій тиші...",
            Album.SENSE_OF_SILENCE_LP,
            R.string.album_sense_of_silence,
            R.string.song_name_abyss,
            R.string.audio_abyss
    ), new LyricQuote(
            "Це не край... Це ще не край...\nТи не зникай,\nМені не край ти серце!..",
            Album.SENSE_OF_SILENCE_LP,
            R.string.album_sense_of_silence,
            R.string.song_name_not_the_end,
            R.string.audio_not_the_end
    ), new LyricQuote(
            "Тиша дише\nІ плавиться льоду смак,\nПрошу, лиши мене самого...",
            Album.SENSE_OF_SILENCE_LP,
            R.string.album_sense_of_silence,
            R.string.song_name_fear_again,
            R.string.audio_fear_again
    ), new LyricQuote(
            "Повернусь, я повернусь\nТуди, де кожна мить так щемить...",
            Album.SENSE_OF_SILENCE_LP,
            R.string.album_sense_of_silence,
            R.string.song_name_in_half,
            R.string.audio_in_half
    ), new LyricQuote(
            "Навпіл кожне зі слів!\nНавпіл кожну зі злив!\nНавпіл кожен зі снів!",
            Album.SENSE_OF_SILENCE_LP,
            R.string.album_sense_of_silence,
            R.string.song_name_in_half,
            R.string.audio_in_half
    ), new LyricQuote(
            "Лиш у снах цілую твої\nТоненькі зап'ястя!",
            Album.SENSE_OF_SILENCE_LP,
            R.string.album_sense_of_silence,
            R.string.song_name_wrist,
            R.string.audio_wrist
    ), new LyricQuote(
            "У кожнім небі сонця слід!\nВоно без тебе\nНе хоче дарувати світло...",
            Album.SENSE_OF_SILENCE_LP,
            R.string.album_sense_of_silence,
            R.string.song_name_falling,
            R.string.audio_falling
    ), new LyricQuote(
            "Мої блискавки-думки рясні\nПеретворились на сіре каміння",
            Album.SENSE_OF_SILENCE_LP,
            R.string.album_sense_of_silence,
            R.string.song_name_in_the_spring,
            R.string.audio_in_the_spring
    ), new LyricQuote(
            "Бывай, смуглявая, каханая бывай.\n" +
                    "Стаю на ростанях былых, а з поднебесся\n" +
                    "Самотним жаўранкам звініць і плача май.",
            Album.SENSE_OF_SILENCE_LP,
            R.string.album_sense_of_silence,
            R.string.song_name_alesia,
            R.string.audio_alesia
    ), new LyricQuote(
            "Ти не вбивай цей світ, допоки я прийду,\nВодою стане лід, я біль твій розірву",
            Album.CRIME,
            R.string.album_crime,
            R.string.song_name_to_astarta,
            R.string.audio_to_astarta
    ), new LyricQuote(
            "Без мене ти відчуєш знов,\nЯк порожнеча стигне за плечем твоїм",
            Album.CRIME,
            R.string.album_crime,
            R.string.song_name_angelscream,
            R.string.audio_angelscream
    ), new LyricQuote(
            "Позабутим у сутінкових снах,\nТихими словами розписані ми",
            Album.CRIME,
            R.string.album_crime,
            R.string.song_name_did_not_want,
            R.string.audio_did_not_want
    ), new LyricQuote(
            "Ні в тім, що я чув, ні в тім, що забув,\nАні де я був, там не було тебе",
            Album.CRIME,
            R.string.album_crime,
            R.string.song_name_crime,
            R.string.audio_crime
    ), new LyricQuote(
            "Хто я тобі, коли ти закриваєш очі?\nХто я тобі, коли приходжу в твої сни?",
            Album.CRIME,
            R.string.album_crime,
            R.string.song_name_crime,
            R.string.audio_crime
    ), new LyricQuote(
            "Хай же зникнуть мої спогади і вірші,\nВони мертві всі вже,\nАле я живий!",
            Album.ZOMBI,
            R.string.album_zombi,
            R.string.song_name_zombi,
            R.string.audio_zombi
    ), new LyricQuote(
            "思い出を消してほしい\n彼らは死んでるけど僕は生きてる",
            Album.ZOMBI,
            R.string.album_zombi,
            R.string.song_name_japanese_zombie,
            R.string.audio_japanese_zombie
    ), new LyricQuote(
            "Я просто і вкотре вже силуюсь тішитись,\nЩо тиша існує не тільки для тиші",
            Album.SINGLES,
            R.string.album_singles,
            R.string.song_name_fly_away,
            R.string.audio_fly_away
    ), new LyricQuote(
            "Вона не схоче, він не зможе\nПовернутися назад, повернутися живим",
            Album.SINGLES,
            R.string.album_singles,
            R.string.song_name_whisper,
            R.string.audio_whisper
    ), new LyricQuote(
            "Той самий вітер що в мені здіймає хвилі\nЗруйнує скелю в біса й того вже не зміниш",
            Album.SINGLES,
            R.string.album_singles,
            R.string.song_name_hate_number,
            R.string.audio_hate_number
    ));

    private LyricQuoteCatalog() {
    }

    @NonNull
    public static List<LyricQuote> getAllQuotes() {
        return QUOTES;
    }

    @NonNull
    public static LyricQuote getQuote(int index) {
        int safeIndex = Math.floorMod(index, QUOTES.size());
        return QUOTES.get(safeIndex);
    }

    public static int pickNextIndex(int currentIndex, @NonNull Random random) {
        int size = QUOTES.size();
        if (size <= 1) {
            return 0;
        }
        int nextIndex = random.nextInt(size);
        if (currentIndex >= 0 && currentIndex < size && nextIndex == currentIndex) {
            nextIndex = (currentIndex + 1 + random.nextInt(size - 1)) % size;
        }
        return nextIndex;
    }

    public static final class LyricQuote {
        private final String quote;
        private final Album album;
        @StringRes
        private final int albumTitleResId;
        @StringRes
        private final int songTitleResId;
        @StringRes
        private final int audioLinkResId;

        public LyricQuote(
                @NonNull String quote,
                @NonNull Album album,
                @StringRes int albumTitleResId,
                @StringRes int songTitleResId,
                @StringRes int audioLinkResId
        ) {
            this.quote = quote;
            this.album = album;
            this.albumTitleResId = albumTitleResId;
            this.songTitleResId = songTitleResId;
            this.audioLinkResId = audioLinkResId;
        }

        @NonNull
        public String getQuote() {
            return quote;
        }

        @NonNull
        public Album getAlbum() {
            return album;
        }

        @StringRes
        public int getAlbumTitleResId() {
            return albumTitleResId;
        }

        @StringRes
        public int getSongTitleResId() {
            return songTitleResId;
        }

        @StringRes
        public int getAudioLinkResId() {
            return audioLinkResId;
        }
    }
}