package com.music.android.sensilence.features.senseofsilence;

import static com.music.android.sensilence.features.senseofsilence.SenseOfSilenceFragment.EXTRA_ALBUM;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.drawable.BitmapDrawable;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.AdapterView;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.IntentCompat;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;

import com.music.android.sensilence.R;
import com.music.android.sensilence.common.MusicPlayerActivity;
import com.music.android.sensilence.common.SongAdapter;

import java.util.ArrayList;
import java.util.List;

import javax.inject.Inject;

import dagger.hilt.android.AndroidEntryPoint;
import io.github.turskyi.domain.entities.enums.Album;
import io.github.turskyi.domain.entities.pojo.Song;

@AndroidEntryPoint
public class SenseOfSilenceActivity extends AppCompatActivity
        implements LyricsDialogFragment.PlaybackControls {
    public static final String EXTRA_AUTO_PLAY_AUDIO_LINK =
            "com.music.android.sensilence.EXTRA_AUTO_PLAY_AUDIO_LINK";
    public static final String EXTRA_SHOULD_AUTO_PLAY =
            "com.music.android.sensilence.EXTRA_SHOULD_AUTO_PLAY";
    public static final String EXTRA_OPEN_LYRICS =
            "com.music.android.sensilence.EXTRA_OPEN_LYRICS";
    /**
     * Creating an empty array of songs
     */
    private final ArrayList<Song> songs = new ArrayList<>();
    private final AudioManager.OnAudioFocusChangeListener onAudioFocusChangeListener =
            new AudioManager.OnAudioFocusChangeListener() {
                @Override
                public void onAudioFocusChange(int focusChange) {
                    musicPlayerActivity.onFocusChange(focusChange, mediaPlayer);
                }
            };
    /**
     * This listener gets triggered when the {@link MediaPlayer} has completed
     * playing the audio file.
     */
    private final MediaPlayer.OnCompletionListener completionListener =
            new MediaPlayer.OnCompletionListener() {
                @Override
                public void onCompletion(MediaPlayer mp) {
                    musicPlayerActivity.releaseMediaPlayer();
                }
            };
    private final AdapterView.OnItemClickListener firstClickListener =
            new AdapterView.OnItemClickListener() {
                @Override
                public void onItemClick(
                        AdapterView<?> parent,
                        final View view,
                        final int position,
                        long id
                ) {
                    if (position >= 0 && position < songs.size()
                            && !sameSong(musicPlayerActivity.getCurrentSong(), songs.get(position))
                            && songAdapter != null) {
                        songAdapter.setKaraokeEnabled(false, null);
                    }
                    musicPlayerActivity.onFirstClick(
                            view,
                            position,
                            onAudioFocusChangeListener,
                            completionListener,
                            secondClickListener,
                            listView,
                            songs,
                            audioManager,
                            SenseOfSilenceActivity.this
                    );
                }
            };
    private final AdapterView.OnItemClickListener secondClickListener =
            new AdapterView.OnItemClickListener() {
                @Override
                public void onItemClick(
                        AdapterView<?> parent,
                        View view,
                        int position,
                        long id
                ) {
                    musicPlayerActivity.onSecondClick(
                            firstClickListener,
                            listView
                    );
                }
            };
    protected MediaPlayer mediaPlayer;
    @Inject
    MusicPlayerActivity musicPlayerActivity;
    private SenseOfSilenceViewModel viewModel;
    private ListView listView;
    private SongAdapter songAdapter;
    private String pendingWidgetAudioLink;
    private boolean pendingAutoPlay;
    private boolean pendingOpenLyrics;
    /**
     * Handles audio focus when playing a sound file
     */
    private AudioManager audioManager;

    private static boolean sameSong(Song first, Song second) {
        return first != null && second != null
                && first.getAudioLink() != null
                && first.getAudioLink().equals(second.getAudioLink());
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        viewModel = new ViewModelProvider(this).get(
                SenseOfSilenceViewModel.class
        );
        Album intentAlbum = IntentCompat.getSerializableExtra(
                getIntent(),
                EXTRA_ALBUM,
                Album.class
        );
        if (savedInstanceState == null) {
            pendingWidgetAudioLink = getIntent().getStringExtra(
                    EXTRA_AUTO_PLAY_AUDIO_LINK
            );
            pendingAutoPlay = getIntent().getBooleanExtra(
                    EXTRA_SHOULD_AUTO_PLAY,
                    false
            );
            pendingOpenLyrics = getIntent().getBooleanExtra(
                    EXTRA_OPEN_LYRICS,
                    false
            );
        }
        SongAdapter adapter = initView(intentAlbum);
        songAdapter = adapter;
        songAdapter.setKaraokeEnabled(
                musicPlayerActivity.isKaraokeEnabled(),
                musicPlayerActivity.getCurrentSong()
        );
        songAdapter.setOnKaraokeClickListener(this::toggleKaraokeFromList
        );
        adapter.setOnLyricsClickListener((song, position) ->
                LyricsDialogFragment.newInstance(
                                song,
                                new ArrayList<>(songs),
                                position
                        )
                        .show(
                                getSupportFragmentManager(),
                                LyricsDialogFragment.TAG
                        )
        );

        initObservers(intentAlbum, adapter);

        //Set a click listener to play the audio when the list item is clicked
        // on
        listView.setOnItemClickListener(firstClickListener);

        // Create and set up the {@link AudioManager} to request audio focus
        audioManager = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
    }

    private void toggleKaraokeFromList(Song song) {
        int index = -1;
        for (int i = 0; i < songs.size(); i++) {
            if (sameSong(songs.get(i), song)) {
                index = i;
                break;
            }
        }
        if (index < 0) {
            return;
        }

        if (musicPlayerActivity.hasPlayer()
                && sameSong(musicPlayerActivity.getCurrentSong(), song)) {
            musicPlayerActivity.toggleKaraoke(
                    this,
                    song,
                    () -> songAdapter.setKaraokeEnabled(
                            musicPlayerActivity.isKaraokeEnabled(),
                            musicPlayerActivity.getCurrentSong()
                    )
            );
            return;
        }

        View row = findVisibleSongRow(song, index);
        if (row == null) {
            FrameLayout detachedRow = new FrameLayout(this);
            ImageView playButton = new ImageView(this);
            playButton.setId(R.id.iv_btn_play);
            detachedRow.addView(
                    playButton,
                    new FrameLayout.LayoutParams(1, 1)
            );
            ProgressBar loading = new ProgressBar(this);
            loading.setId(R.id.loading_spinner);
            detachedRow.addView(
                    loading,
                    new FrameLayout.LayoutParams(1, 1)
            );
            row = detachedRow;
        }

        musicPlayerActivity.playInKaraokeMode(
                row,
                index,
                onAudioFocusChangeListener,
                completionListener,
                secondClickListener,
                listView,
                songs,
                audioManager,
                this,
                () -> songAdapter.setKaraokeEnabled(true, song)
        );
    }

    @Override
    public Song getCurrentSong() {
        return musicPlayerActivity.getCurrentSong();
    }

    @Override
    public ArrayList<Song> getCurrentQueue() {
        return musicPlayerActivity.getCurrentQueue();
    }

    @Override
    public int getCurrentQueuePosition() {
        return musicPlayerActivity.getCurrentQueuePosition();
    }

    @Override
    public boolean hasPlayer() {
        return musicPlayerActivity.hasPlayer();
    }

    @Override
    public boolean isPlaying() {
        return musicPlayerActivity.isPlaying();
    }

    @Override
    public int getCurrentPositionMs() {
        return musicPlayerActivity.getCurrentPositionMs();
    }

    @Override
    public int getDurationMs() {
        return musicPlayerActivity.getDurationMs();
    }

    @Override
    public void seekTo(int positionMs) {
        musicPlayerActivity.seekTo(positionMs);
    }

    @Override
    public boolean isKaraokeEnabled() {
        return musicPlayerActivity.isKaraokeEnabled();
    }

    @Override
    public void toggleKaraoke(Song selectedSong) {
        musicPlayerActivity.toggleKaraoke(
                this,
                selectedSong,
                () -> {
                    if (songAdapter != null) {
                        songAdapter.setKaraokeEnabled(
                                musicPlayerActivity.isKaraokeEnabled(),
                                musicPlayerActivity.getCurrentSong()
                        );
                    }
                }
        );
    }

    @Override
    public void togglePlayback(
            Song selectedSong,
            ArrayList<Song> selectedQueue,
            int selectedIndex
    ) {
        Song currentSong = musicPlayerActivity.getCurrentSong();
        if (musicPlayerActivity.hasPlayer() && sameSong(
                currentSong,
                selectedSong
        )) {
            musicPlayerActivity.togglePlayback(
                    this,
                    listView,
                    firstClickListener,
                    secondClickListener
            );
        } else {
            playSongFromLyrics(selectedSong, selectedQueue, selectedIndex);
        }
    }

    @Override
    public void playSong(Song song, ArrayList<Song> queue, int index) {
        playSongFromLyrics(song, queue, index);
    }

    @Override
    public Song skipSong(
            int direction,
            ArrayList<Song> fallbackQueue,
            int fallbackIndex
    ) {
        boolean hasPlayer = musicPlayerActivity.hasPlayer();
        ArrayList<Song> queue = hasPlayer
                ? musicPlayerActivity.getCurrentQueue()
                : new ArrayList<>(fallbackQueue);
        int currentIndex = hasPlayer
                ? musicPlayerActivity.getCurrentQueuePosition()
                : fallbackIndex;
        if (queue.isEmpty() || currentIndex < 0 || currentIndex >= queue.size()) {
            return null;
        }

        int nextIndex = currentIndex + direction;
        if (nextIndex < 0 || nextIndex >= queue.size()) {
            return null;
        }

        Song nextSong = queue.get(nextIndex);
        playSongFromLyrics(nextSong, queue, nextIndex);
        return nextSong;
    }

    private void playSongFromLyrics(
            Song song,
            ArrayList<Song> queue,
            int index
    ) {
        if (queue == null || queue.isEmpty()) {
            queue = new ArrayList<>();
            queue.add(song);
            index = 0;
        } else if (index < 0 || index >= queue.size()
                || !sameSong(queue.get(index), song)) {
            queue = new ArrayList<>(queue);
            queue.add(song);
            index = queue.size() - 1;
        }

        View row = findVisibleSongRow(song, index);
        if (row == null) {
            FrameLayout detachedRow = new FrameLayout(this);
            ImageView playButton = new ImageView(this);
            playButton.setId(R.id.iv_btn_play);
            detachedRow.addView(
                    playButton,
                    new FrameLayout.LayoutParams(1, 1)
            );
            ProgressBar loading = new ProgressBar(this);
            loading.setId(R.id.loading_spinner);
            detachedRow.addView(
                    loading,
                    new FrameLayout.LayoutParams(1, 1)
            );
            row = detachedRow;
        }

        musicPlayerActivity.onFirstClick(
                row,
                index,
                onAudioFocusChangeListener,
                completionListener,
                secondClickListener,
                listView,
                queue,
                audioManager,
                this
        );
    }

    private View findVisibleSongRow(Song song, int position) {
        if (listView == null || listView.getAdapter() == null
                || position < 0 || position >= listView.getAdapter().getCount()) {
            return null;
        }
        Object item = listView.getAdapter().getItem(position);
        if (!(item instanceof Song) || !sameSong((Song) item, song)) {
            return null;
        }

        int childIndex = position - listView.getFirstVisiblePosition();
        if (childIndex < 0 || childIndex >= listView.getChildCount()) {
            return null;
        }
        return listView.getChildAt(childIndex);
    }

    @org.jetbrains.annotations.NotNull
    private SongAdapter initView(Album intentAlbum) {
        if (intentAlbum == Album.CRIME) {
            setContentView(R.layout.activity_crime);

            // set background
            listView = findViewById(R.id.list_view);
            Bitmap bmp = BitmapFactory.decodeResource(
                    getResources(),
                    R.drawable.logo_black350
            );
            BitmapDrawable bitmapDrawable = new BitmapDrawable(
                    getResources(),
                    scalePreserveRatio(bmp, bmp.getWidth())
            );
            bitmapDrawable.setGravity(
                    Gravity.NO_GRAVITY | Gravity.FILL_HORIZONTAL
            );
            listView.setBackground(bitmapDrawable);

            /* Create an {@link SongAdapter}, whose data source is a list of
             * {@link Song}s.
             * The adapter knows how to create list items for each item in the
             * list. */
            SongAdapter adapter = new SongAdapter(
                    this,
                    R.color.colorDark
            );
            listView.setAdapter(adapter);
            return adapter;
        } else if (intentAlbum == Album.ZOMBI) {
            setContentView(R.layout.activity_song_list);

            // set background
            listView = findViewById(R.id.list_view);
            Bitmap bmp = BitmapFactory.decodeResource(
                    getResources(),
                    R.drawable.zombi_txt
            );
            BitmapDrawable bitmapDrawable = new BitmapDrawable(
                    getResources(),
                    bmp
            );
            listView.setBackground(bitmapDrawable);

            /*  Create an {@link SongAdapter}, whose data source is a list of
             * {@link Song}s.
             * The adapter knows how to create list items for each item in the
             * list. */
            SongAdapter adapter = new SongAdapter(
                    this,
                    R.color.colorBloody
            );

            listView.setAdapter(adapter);
            return adapter;
        } else if (intentAlbum == Album.BONUS) {
            setContentView(R.layout.activity_bonus);

            // set background
            listView = findViewById(R.id.list_view);
            Bitmap bmp = BitmapFactory.decodeResource(
                    getResources(),
                    R.drawable.ic_logo
            );
            BitmapDrawable bitmapDrawable = new BitmapDrawable(
                    getResources(),
                    bmp
            );
            bitmapDrawable.setGravity(Gravity.NO_GRAVITY);
            listView.setBackground(bitmapDrawable);

            /* Create an {@link SongAdapter}, whose data source is a list of
             * {@link Song}s.
             * The adapter knows how to create list items for each item in the
             * list. */
            SongAdapter adapter = new SongAdapter(
                    this,
                    R.color.colorDark
            );
            listView.setAdapter(adapter);
            return adapter;
        } else {
            setContentView(R.layout.activity_song_list);

            // set background
            listView = findViewById(R.id.list_view);
            /* Create an {@link SongAdapter}, whose data source is a list of
             * {@link Song}s.
             * The adapter knows how to create list items for each item in the
             * list. */
            SongAdapter adapter = new SongAdapter(
                    this,
                    R.color.colorDark
            );

            Bitmap bmp = BitmapFactory.decodeResource(
                    getResources(),
                    R.drawable.logo_white
            );
            BitmapDrawable bitmapDrawable = new BitmapDrawable(
                    getResources(),
                    bmp
            );
            bitmapDrawable.setGravity(Gravity.NO_GRAVITY);
            listView.setBackground(bitmapDrawable);

            listView.setAdapter(adapter);
            return adapter;
        }
    }

    private void initObservers(Album album, SongAdapter adapter) {
        // Create the observer which updates the UI.
        final Observer<List<Song>> songsObserver = albumSongs -> {
            // Update the UI
            if (songs.isEmpty()) {
                songs.addAll(albumSongs);
            }
            adapter.addAll(songs);
            handlePendingWidgetAction();
        };
        viewModel.getSongs(album).observe(this, songsObserver);

        // Create the observer which updates the UI.
        final Observer<String> errorObserver = error -> Toast.makeText(
                this,
                error,
                Toast.LENGTH_LONG
        ).show();

        // Observe the `LiveData`, passing in this activity as the
        // `LifecycleOwner` and the observer.
        viewModel.getErrorMessage().observe(this, errorObserver);
    }

    private void handlePendingWidgetAction() {
        if (pendingWidgetAudioLink == null) {
            return;
        }
        String targetAudioLink = pendingWidgetAudioLink.trim();
        boolean shouldAutoPlay = pendingAutoPlay;
        boolean shouldOpenLyrics = pendingOpenLyrics;
        pendingWidgetAudioLink = null;
        pendingAutoPlay = false;
        pendingOpenLyrics = false;

        int targetIndex = -1;
        for (int i = 0; i < songs.size(); i++) {
            String songAudioLink = songs.get(i).getAudioLink();
            if (songAudioLink != null && songAudioLink.trim().equals(
                    targetAudioLink
            )) {
                targetIndex = i;
                break;
            }
        }
        if (targetIndex < 0) {
            return;
        }

        final int resolvedIndex = targetIndex;
        final Song targetSong = songs.get(resolvedIndex);
        listView.setSelection(resolvedIndex);

        if (shouldAutoPlay) {
            listView.post(() -> playSongFromLyrics(
                    targetSong,
                    new ArrayList<>(songs),
                    resolvedIndex
            ));
        }
        if (shouldOpenLyrics
                && getSupportFragmentManager().findFragmentByTag(
                LyricsDialogFragment.TAG) == null
        ) {
            LyricsDialogFragment.newInstance(
                    targetSong,
                    new ArrayList<>(songs),
                    resolvedIndex
            ).show(getSupportFragmentManager(), LyricsDialogFragment.TAG);
        }
    }

    /**
     * Scale the image preserving the ratio
     *
     * @param imageToScale     Image to be scaled
     * @param destinationWidth Destination width after scaling
     * @return New scaled bitmap preserving the ratio
     */
    private Bitmap scalePreserveRatio(
            Bitmap imageToScale,
            int destinationWidth
    ) {
        if (destinationWidth > 0 && imageToScale != null) {
            int width = imageToScale.getWidth();
            int height = imageToScale.getHeight();

            //Calculate the max changing amount and decide which dimension to
            // use
            float widthRatio = (float) destinationWidth / (float) width;
            int destinationHeight = 1500;
            float heightRatio = (float) destinationHeight / (float) height;

            //Use the ratio that will fit the image into the desired sizes
            int finalWidth = (int) Math.floor(width * widthRatio);
            int finalHeight = (int) Math.floor(height * widthRatio);
            if (finalWidth > destinationWidth || finalHeight > destinationHeight) {
                finalWidth = (int) Math.floor(width * heightRatio);
                finalHeight = (int) Math.floor(height * heightRatio);
            }

            //Scale given bitmap to fit into the desired area
            imageToScale = Bitmap
                    .createScaledBitmap(
                            imageToScale,
                            finalWidth,
                            finalHeight,
                            true
                    );

            //Created a bitmap with desired sizes
            Bitmap scaledImage = Bitmap.createBitmap(
                    destinationWidth,
                    destinationHeight,
                    Bitmap.Config.ARGB_8888
            );
            Canvas canvas = new Canvas(scaledImage);

            //Draw background color
            Paint paint = new Paint();
            paint.setColor(Color.BLACK);
            paint.setStyle(Paint.Style.FILL);
            canvas.drawRect(
                    0,
                    0,
                    canvas.getWidth(),
                    canvas.getHeight(),
                    paint
            );

            //Calculate the ratios and decide which part will have empty areas
            // (width or height)
            float ratioBitmap = (float) finalWidth / (float) finalHeight;
            float destinationRatio = (float) destinationWidth / (float) destinationHeight;
            float left = ratioBitmap >= destinationRatio ? 0 : (float) (destinationWidth - finalWidth) / 2;
            float top = ratioBitmap < destinationRatio ? 0 : (float) (destinationHeight - finalHeight) / 2;
            canvas.drawBitmap(imageToScale, left, top, null);
            return scaledImage;
        } else {
            return imageToScale;
        }
    }
}
