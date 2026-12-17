package com.music.android.sensilence.features.senseofsilence;

import static com.music.android.sensilence.features.senseofsilence.SenseOfSilenceFragment.EXTRA_ALBUM;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.drawable.BitmapDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.ListView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.IntentCompat;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.media3.common.PlaybackException;

import com.music.android.sensilence.R;
import com.music.android.sensilence.common.SongAdapter;
import com.music.android.sensilence.features.videos.SingleVideoActivity;
import com.music.android.sensilence.player.PlaybackController;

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

    private final ArrayList<Song> songs = new ArrayList<>();

    private final PlaybackController.PlaybackListener playbackListener =
            new PlaybackController.PlaybackListener() {
                @Override
                public void onPlaybackStateChanged() {
                    syncPlaybackState();
                }

                @Override
                public void onPlaybackError(
                        @Nullable Song song,
                        @NonNull PlaybackException error
                ) {
                    playbackController.showErrorDialog(SenseOfSilenceActivity.this, song);
                }
            };

    private SenseOfSilenceViewModel viewModel;
    private ListView listView;
    private SongAdapter songAdapter;
    private String pendingWidgetAudioLink;
    private boolean pendingAutoPlay;
    private boolean pendingOpenLyrics;
    @Inject
    PlaybackController playbackController;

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
        syncPlaybackState();
        songAdapter.setOnKaraokeClickListener(this::toggleKaraokeFromList);
        adapter.setOnLyricsClickListener(this::openLyrics);
        adapter.setOnPlayClickListener((song, position) ->
                playbackController.playOrToggleSong(this, songs, position)
        );
        adapter.setOnVideoClickListener(song -> {
            if (song != null && song.hasVideo()) {
                Intent intent = new Intent(this, SingleVideoActivity.class);
                intent.putExtra(SingleVideoActivity.EXTRA_YOUTUBE_VIDEO_ID, song.getYoutubeVideoId());
                intent.putExtra(SingleVideoActivity.EXTRA_TITLE, song.getNameOfTheSong());
                startActivity(intent);
            }
        });

        initObservers(intentAlbum, adapter);

        listView.setOnItemClickListener((parent, view, position, id) -> {
            if (position >= 0 && position < songs.size()) {
                Song song = songs.get(position);
                if (song.hasLyrics()) {
                    openLyrics(song, position);
                    playSongFromLyrics(song, songs, position);
                } else {
                    playbackController.playOrToggleSong(this, songs, position);
                }
            }
        });
    }

    @Override
    protected void onStart() {
        super.onStart();
        playbackController.retainConnection(this);
        playbackController.addListener(playbackListener);
        syncPlaybackState();
    }

    @Override
    protected void onStop() {
        playbackController.removeListener(playbackListener);
        playbackController.releaseConnection(this);
        super.onStop();
    }

    private void syncPlaybackState() {
        if (songAdapter == null) {
            return;
        }
        songAdapter.setPlaybackState(
                playbackController.getCurrentSong(),
                playbackController.isPlaying(),
                playbackController.isBuffering(),
                playbackController.isKaraokeEnabled()
        );
    }

    private void openLyrics(Song song, int position) {
        if (song == null || !song.hasLyrics()) {
            return;
        }
        if (getSupportFragmentManager().findFragmentByTag(LyricsDialogFragment.TAG) == null) {
            LyricsDialogFragment.newInstance(
                            song,
                            new ArrayList<>(songs),
                            position
                    )
                    .show(
                            getSupportFragmentManager(),
                            LyricsDialogFragment.TAG
                    );
        }
    }

    private void toggleKaraokeFromList(Song song) {
        int index = -1;
        for (int i = 0; i < songs.size(); i++) {
            if (PlaybackController.isSameSong(songs.get(i), song)) {
                index = i;
                break;
            }
        }
        if (index < 0) {
            return;
        }

        if (song.hasLyrics()) {
            openLyrics(song, index);
        }

        if (playbackController.hasPlayer()
                && PlaybackController.isSameSong(playbackController.getCurrentSong(), song)) {
            if (!song.hasLyrics() || !playbackController.isKaraokeEnabled()) {
                playbackController.toggleKaraoke(
                        this,
                        song,
                        this::syncPlaybackState
                );
            }
            return;
        }

        playbackController.playInKaraokeMode(
                this,
                songs,
                index,
                this::syncPlaybackState
        );
    }

    @Override
    public Song getCurrentSong() {
        return playbackController.getCurrentSong();
    }

    @Override
    public ArrayList<Song> getCurrentQueue() {
        return playbackController.getCurrentQueue();
    }

    @Override
    public int getCurrentQueuePosition() {
        return playbackController.getCurrentQueuePosition();
    }

    @Override
    public boolean hasPlayer() {
        return playbackController.hasPlayer();
    }

    @Override
    public boolean isPlaying() {
        return playbackController.isPlaying();
    }

    @Override
    public int getCurrentPositionMs() {
        return playbackController.getCurrentPositionMs();
    }

    @Override
    public int getDurationMs() {
        return playbackController.getDurationMs();
    }

    @Override
    public void seekTo(int positionMs) {
        playbackController.seekTo(positionMs);
    }

    @Override
    public boolean isKaraokeEnabled() {
        return playbackController.isKaraokeEnabled();
    }

    @Override
    public void toggleKaraoke(Song selectedSong) {
        playbackController.toggleKaraoke(
                this,
                selectedSong,
                this::syncPlaybackState
        );
    }

    @Override
    public void togglePlayback(
            Song selectedSong,
            ArrayList<Song> selectedQueue,
            int selectedIndex
    ) {
        playbackController.togglePlayback(
                this,
                selectedSong,
                selectedQueue,
                selectedIndex
        );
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
        return playbackController.skipSong(
                this,
                direction,
                fallbackQueue,
                fallbackIndex
        );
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
                || !PlaybackController.isSameSong(queue.get(index), song)) {
            queue = new ArrayList<>(queue);
            queue.add(song);
            index = queue.size() - 1;
        }

        playbackController.playSong(this, queue, index);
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
        } else if (intentAlbum == Album.SINGLES) {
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
            songs.clear();
            songs.addAll(albumSongs);
            adapter.clear();
            adapter.addAll(albumSongs);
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
