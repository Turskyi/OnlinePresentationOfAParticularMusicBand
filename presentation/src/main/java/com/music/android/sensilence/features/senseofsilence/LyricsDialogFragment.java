package com.music.android.sensilence.features.senseofsilence;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ImageButton;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.SwitchCompat;
import androidx.core.graphics.Insets;
import androidx.core.os.BundleCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.fragment.app.DialogFragment;

import com.music.android.sensilence.R;

import java.util.ArrayList;

import io.github.turskyi.domain.entities.pojo.Song;

public class LyricsDialogFragment extends DialogFragment {
    public static final String TAG = "LyricsDialogFragment";

    private static final String ARG_SONG = "lyrics_song";
    private static final String ARG_QUEUE = "lyrics_queue";
    private static final String ARG_QUEUE_INDEX = "lyrics_queue_index";
    private static final String STATE_FONT_SIZE = "lyrics_font_size";
    private static final String STATE_AUTO_SCROLL = "lyrics_auto_scroll";
    private static final String STATE_SCROLL_Y = "lyrics_scroll_y";
    private static final String STATE_ACTIVE_SONG = "lyrics_active_song";
    private static final String STATE_FALLBACK_QUEUE = "lyrics_fallback_queue";
    private static final String STATE_FALLBACK_INDEX = "lyrics_fallback_index";
    private static final float DEFAULT_FONT_SIZE_SP = 22f;
    private static final float MIN_FONT_SIZE_SP = 16f;
    private static final float MAX_FONT_SIZE_SP = 36f;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable playbackTicker = new Runnable() {
        @Override
        public void run() {
            if (!isAdded() || getView() == null) {
                return;
            }
            updatePlaybackUi();
            handler.postDelayed(this, 500);
        }
    };
    private final Runnable autoScrollTicker = new Runnable() {
        @Override
        public void run() {
            if (!isAdded() || !autoScrollEnabled || lyricsScrollView == null || lyricsBody == null) {
                return;
            }
            int scrollViewHeight = lyricsScrollView.getHeight();
            int bodyHeight = lyricsBody.getHeight();
            if (scrollViewHeight <= 0 || bodyHeight <= 0) {
                handler.postDelayed(this, 50);
                return;
            }
            int maxScroll = bodyHeight - scrollViewHeight;
            if (maxScroll <= 0) {
                setAutoScrollEnabled(false);
                return;
            }
            if (playbackControls != null && playbackControls.hasPlayer() && !playbackControls.isPlaying()) {
                setAutoScrollEnabled(false);
                return;
            }
            if (lyricsScrollView.getScrollY() >= maxScroll) {
                setAutoScrollEnabled(false);
                return;
            }
            lyricsScrollView.scrollBy(0, dp(1));
            handler.postDelayed(this, 50);
        }
    };

    private PlaybackControls playbackControls;
    private Song activeLyricsSong;
    private ArrayList<Song> fallbackQueue = new ArrayList<>();
    private int fallbackIndex;
    private float lyricsFontSizeSp = DEFAULT_FONT_SIZE_SP;
    private int restoredScrollY;
    private boolean autoScrollEnabled;
    private boolean draggingSeekBar;

    private TextView titleView;
    private TextView headerAuthorView;
    private TextView lyricsBody;
    private TextView footerAuthorView;
    private TextView miniPlayerTitle;
    private TextView playSelectedButton;
    private ScrollView lyricsScrollView;
    private SeekBar progressSeekBar;
    private ImageButton playPauseButton;
    private ImageButton previousButton;
    private ImageButton nextButton;
    private SwitchCompat autoScrollSwitch;
    private TextView fontSmallerButton;
    private TextView fontLargerButton;
    private TextView karaokeButton;

    public static LyricsDialogFragment newInstance(
            Song song,
            ArrayList<Song> queue,
            int position
    ) {
        LyricsDialogFragment fragment = new LyricsDialogFragment();
        Bundle arguments = new Bundle();
        arguments.putSerializable(ARG_SONG, song);
        arguments.putSerializable(ARG_QUEUE, queue);
        arguments.putInt(ARG_QUEUE_INDEX, position);
        fragment.setArguments(arguments);
        return fragment;
    }

    private static boolean sameSong(Song first, Song second) {
        return first != null
                && second != null
                && first.getAudioLink() != null
                && first.getAudioLink().equals(second.getAudioLink());
    }

    private static ArrayList<Song> extractSongs(@NonNull Bundle state, @NonNull String key) {
        ArrayList<Song> songs = new ArrayList<>();
        ArrayList<?> rawQueue = BundleCompat.getSerializable(state, key, ArrayList.class);
        if (rawQueue == null) {
            return songs;
        }
        for (Object item : rawQueue) {
            if (item instanceof Song) {
                songs.add((Song) item);
            }
        }
        return songs;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStyle(STYLE_NORMAL, R.style.LyricsDialogTheme);

        Bundle state = savedInstanceState == null ? getArguments() : savedInstanceState;
        if (state != null) {
            activeLyricsSong = BundleCompat.getSerializable(
                    state,
                    savedInstanceState == null ? ARG_SONG : STATE_ACTIVE_SONG,
                    Song.class
            );
            fallbackQueue = extractSongs(
                    state,
                    savedInstanceState == null ? ARG_QUEUE : STATE_FALLBACK_QUEUE
            );
            fallbackIndex = state.getInt(
                    savedInstanceState == null ? ARG_QUEUE_INDEX : STATE_FALLBACK_INDEX,
                    0
            );
            lyricsFontSizeSp = state.getFloat(STATE_FONT_SIZE, DEFAULT_FONT_SIZE_SP);
            autoScrollEnabled = state.getBoolean(STATE_AUTO_SCROLL, false);
            restoredScrollY = state.getInt(STATE_SCROLL_Y, 0);
        }
        setCancelable(true);
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof PlaybackControls) {
            playbackControls = (PlaybackControls) context;
        } else if (getParentFragment() instanceof PlaybackControls) {
            playbackControls = (PlaybackControls) getParentFragment();
        } else {
            throw new IllegalStateException(
                    "The host activity or parent fragment must implement LyricsDialogFragment.PlaybackControls"
            );
        }
    }

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        return inflater.inflate(R.layout.dialog_lyrics, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        bindViews(view);
        showLyrics(activeLyricsSong, false);
        updateFontSize();
        autoScrollSwitch.setChecked(autoScrollEnabled);
        updatePlaybackUi();

        ViewCompat.setOnApplyWindowInsetsListener(view, (v, windowInsets) -> {
            Insets insets = windowInsets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout()
            );
            v.setPadding(insets.left, insets.top, insets.right, insets.bottom);
            return WindowInsetsCompat.CONSUMED;
        });

        View dragArea = view.findViewById(R.id.lyrics_drag_area);
        dragArea.setOnClickListener(v -> dismiss());
        final float[] startX = new float[1];
        final float[] startY = new float[1];
        final int touchSlop = ViewConfiguration.get(requireContext()).getScaledTouchSlop();
        dragArea.setOnTouchListener((v, event) -> {
            int action = event.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) {
                startX[0] = event.getRawX();
                startY[0] = event.getRawY();
                return true;
            }
            if (action == MotionEvent.ACTION_UP) {
                float deltaX = Math.abs(event.getRawX() - startX[0]);
                float deltaY = event.getRawY() - startY[0];
                if (deltaY > dp(96)) {
                    dismiss();
                } else if (deltaX <= touchSlop && Math.abs(deltaY) <= touchSlop) {
                    v.performClick();
                }
                return true;
            }
            return true;
        });

        disableAutoScrollOnUserTouch();

        autoScrollSwitch.setOnCheckedChangeListener((button, isChecked) ->
                onAutoScrollToggled(isChecked)
        );
        TextView autoScrollLabel = view.findViewById(R.id.lyrics_auto_scroll_label);
        if (autoScrollLabel != null) {
            autoScrollLabel.setOnClickListener(v -> {
                if (autoScrollSwitch != null) {
                    autoScrollSwitch.setChecked(!autoScrollSwitch.isChecked());
                }
            });
        }
        view.findViewById(R.id.lyrics_close).setOnClickListener(v -> dismiss());
        view.findViewById(R.id.lyrics_font_smaller).setOnClickListener(v -> changeFontSize(-2f));
        view.findViewById(R.id.lyrics_font_larger).setOnClickListener(v -> changeFontSize(2f));
        playSelectedButton.setOnClickListener(v -> {
            if (activeLyricsSong != null) {
                playbackControls.playSong(activeLyricsSong, fallbackQueue, fallbackIndex);
                setAutoScrollEnabled(true);
            }
        });
        playPauseButton.setOnClickListener(v -> {
            if (activeLyricsSong != null) {
                playbackControls.togglePlayback(activeLyricsSong, fallbackQueue, fallbackIndex);
                updatePlaybackUi();
                if (playbackControls.hasPlayer()) {
                    setAutoScrollEnabled(playbackControls.isPlaying());
                }
            }
        });
        karaokeButton.setOnClickListener(v -> {
            if (activeLyricsSong != null) {
                playbackControls.toggleKaraoke(activeLyricsSong);
            }
        });
        previousButton.setOnClickListener(v -> skipSong(-1));
        nextButton.setOnClickListener(v -> skipSong(1));
        progressSeekBar.setMax(1000);
        progressSeekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                // Playback position is applied when the user releases the thumb.
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
                draggingSeekBar = true;
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                draggingSeekBar = false;
                if (playbackControls.hasPlayer()) {
                    int duration = playbackControls.getDurationMs();
                    playbackControls.seekTo(duration * seekBar.getProgress() / seekBar.getMax());
                }
            }
        });

        lyricsScrollView.post(() -> lyricsScrollView.scrollTo(0, restoredScrollY));
        handler.post(playbackTicker);
        if (autoScrollEnabled) {
            handler.post(autoScrollTicker);
        }
    }

    private void bindViews(View view) {
        titleView = view.findViewById(R.id.lyrics_title);
        headerAuthorView = view.findViewById(R.id.lyrics_header_author);
        lyricsBody = view.findViewById(R.id.lyrics_body);
        footerAuthorView = view.findViewById(R.id.lyrics_footer_author);
        miniPlayerTitle = view.findViewById(R.id.lyrics_mini_player_title);
        playSelectedButton = view.findViewById(R.id.lyrics_play_selected);
        lyricsScrollView = view.findViewById(R.id.lyrics_scroll_view);
        progressSeekBar = view.findViewById(R.id.lyrics_progress);
        playPauseButton = view.findViewById(R.id.lyrics_play_pause);
        previousButton = view.findViewById(R.id.lyrics_previous);
        nextButton = view.findViewById(R.id.lyrics_next);
        autoScrollSwitch = view.findViewById(R.id.lyrics_auto_scroll);
        fontSmallerButton = view.findViewById(R.id.lyrics_font_smaller);
        fontLargerButton = view.findViewById(R.id.lyrics_font_larger);
        karaokeButton = view.findViewById(R.id.lyrics_karaoke);
    }

    private void showLyrics(Song song, boolean scrollToStart) {
        activeLyricsSong = song;
        if (song == null) {
            titleView.setText("");
            bindAuthor(headerAuthorView, null);
            lyricsBody.setText(R.string.lyrics_no_text);
        } else {
            titleView.setText(song.getNameOfTheSong());
            bindAuthor(headerAuthorView, song.getAuthor());
            String lyrics = song.getLyrics();
            lyricsBody.setText(
                    lyrics == null || lyrics.trim().isEmpty()
                            ? getString(R.string.lyrics_no_text)
                            : lyrics
            );
        }
        if (scrollToStart) {
            lyricsScrollView.post(() -> lyricsScrollView.scrollTo(0, 0));
        }
        updatePlaybackUi();
    }

    private void bindAuthor(TextView authorView, String author) {
        if (authorView == null) {
            return;
        }
        if (author == null || author.trim().isEmpty()) {
            authorView.setText("");
            authorView.setVisibility(View.GONE);
        } else {
            authorView.setText(author);
            authorView.setVisibility(View.VISIBLE);
        }
    }

    private void changeFontSize(float deltaSp) {
        lyricsFontSizeSp = Math.max(
                MIN_FONT_SIZE_SP,
                Math.min(MAX_FONT_SIZE_SP, lyricsFontSizeSp + deltaSp)
        );
        updateFontSize();
    }

    private void updateFontSize() {
        if (lyricsBody != null) {
            lyricsBody.setTextSize(lyricsFontSizeSp);
        }
        if (fontSmallerButton != null && fontLargerButton != null) {
            boolean canDecrease = lyricsFontSizeSp > MIN_FONT_SIZE_SP;
            boolean canIncrease = lyricsFontSizeSp < MAX_FONT_SIZE_SP;

            fontSmallerButton.setEnabled(canDecrease);
            fontSmallerButton.setAlpha(canDecrease ? 1f : 0.45f);

            fontLargerButton.setEnabled(canIncrease);
            fontLargerButton.setAlpha(canIncrease ? 1f : 0.45f);
        }
    }

    private void onAutoScrollToggled(boolean isChecked) {
        if (isChecked) {
            if (playbackControls != null && playbackControls.hasPlayer() && !playbackControls.isPlaying() && activeLyricsSong != null) {
                playbackControls.togglePlayback(activeLyricsSong, fallbackQueue, fallbackIndex);
                updatePlaybackUi();
            }
            if (lyricsScrollView != null && lyricsBody != null) {
                int scrollViewHeight = lyricsScrollView.getHeight();
                int bodyHeight = lyricsBody.getHeight();
                if (scrollViewHeight > 0 && bodyHeight > 0) {
                    int maxScroll = bodyHeight - scrollViewHeight;
                    if (maxScroll <= 0) {
                        setAutoScrollEnabled(false);
                        return;
                    }
                    if (lyricsScrollView.getScrollY() >= maxScroll) {
                        lyricsScrollView.scrollTo(0, 0);
                    }
                }
            }
        }
        setAutoScrollEnabled(isChecked);
    }

    private void setAutoScrollEnabled(boolean enabled) {
        autoScrollEnabled = enabled;
        if (autoScrollSwitch != null && autoScrollSwitch.isChecked() != enabled) {
            autoScrollSwitch.setOnCheckedChangeListener(null);
            autoScrollSwitch.setChecked(enabled);
            autoScrollSwitch.setOnCheckedChangeListener((button, isChecked) ->
                    onAutoScrollToggled(isChecked)
            );
        }
        handler.removeCallbacks(autoScrollTicker);
        if (enabled && lyricsScrollView != null) {
            handler.post(autoScrollTicker);
        }
    }

    private void updatePlaybackUi() {
        if (playbackControls == null || miniPlayerTitle == null) {
            return;
        }

        Song currentSong = playbackControls.hasPlayer()
                ? playbackControls.getCurrentSong()
                : null;
        Song shownSong = currentSong == null ? activeLyricsSong : currentSong;
        bindAuthor(footerAuthorView, shownSong == null ? null : shownSong.getAuthor());
        miniPlayerTitle.setText(
                shownSong == null ? "" : shownSong.getNameOfTheSong()
        );

        boolean isPlaying = playbackControls.isPlaying();
        playPauseButton.setImageResource(
                isPlaying ? R.drawable.ic_pause : R.drawable.ic_play_arrow
        );
        playPauseButton.setContentDescription(
                getString(isPlaying
                        ? R.string.lyrics_pause_description
                        : R.string.lyrics_play_description)
        );

        int duration = playbackControls.hasPlayer() ? playbackControls.getDurationMs() : 0;
        boolean canSeek = duration > 0;
        progressSeekBar.setEnabled(canSeek);
        if (!draggingSeekBar) {
            progressSeekBar.setProgress(
                    canSeek
                            ? (int) (playbackControls.getCurrentPositionMs() * 1000L / duration)
                            : 0
            );
        }

        boolean hasDifferentCurrentSong = currentSong != null
                && activeLyricsSong != null
                && !sameSong(currentSong, activeLyricsSong);
        playSelectedButton.setVisibility(
                hasDifferentCurrentSong ? View.VISIBLE : View.GONE
        );
        if (karaokeButton != null) {
            boolean hasInstrumental = shownSong != null && shownSong.hasInstrumental();
            karaokeButton.setVisibility(hasInstrumental ? View.VISIBLE : View.GONE);
            karaokeButton.setSelected(
                    hasInstrumental && playbackControls.isKaraokeEnabled()
            );
            karaokeButton.setAlpha(
                    hasInstrumental && playbackControls.isKaraokeEnabled() ? 1f : 0.55f
            );
        }

        ArrayList<Song> queue = playbackControls.hasPlayer()
                ? playbackControls.getCurrentQueue()
                : fallbackQueue;
        int position = playbackControls.hasPlayer()
                ? playbackControls.getCurrentQueuePosition()
                : fallbackIndex;
        previousButton.setEnabled(queue != null && position > 0);
        nextButton.setEnabled(queue != null && position >= 0 && position < queue.size() - 1);
        previousButton.setAlpha(previousButton.isEnabled() ? 1f : 0.45f);
        nextButton.setAlpha(nextButton.isEnabled() ? 1f : 0.45f);
    }

    private void skipSong(int direction) {
        ArrayList<Song> queue = playbackControls.hasPlayer()
                ? playbackControls.getCurrentQueue()
                : new ArrayList<>(fallbackQueue);
        int position = playbackControls.hasPlayer()
                ? playbackControls.getCurrentQueuePosition()
                : fallbackIndex;
        int nextIndex = position + direction;
        if (queue == null || nextIndex < 0 || nextIndex >= queue.size()) {
            return;
        }

        Song nextSong = playbackControls.skipSong(direction, fallbackQueue, fallbackIndex);
        if (nextSong == null) {
            return;
        }
        fallbackQueue = new ArrayList<>(queue);
        fallbackIndex = nextIndex;
        showLyrics(nextSong, true);
    }

    private int dp(float value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    @SuppressLint("ClickableViewAccessibility")
    private void disableAutoScrollOnUserTouch() {
        // Observes ACTION_DOWN only and returns false so ScrollView handles clicks and scrolling.
        lyricsScrollView.setOnTouchListener((v, event) -> {
            if (event.getActionMasked() == MotionEvent.ACTION_DOWN && autoScrollEnabled) {
                setAutoScrollEnabled(false);
            }
            return false;
        });
    }

    @Override
    public void onStart() {
        super.onStart();
        Dialog dialog = getDialog();
        if (dialog == null) {
            return;
        }
        Window window = dialog.getWindow();
        if (window != null) {
            window.setLayout(
                    WindowManager.LayoutParams.MATCH_PARENT,
                    WindowManager.LayoutParams.MATCH_PARENT
            );
            window.setBackgroundDrawableResource(android.R.color.black);
            WindowCompat.setDecorFitsSystemWindows(window, false);
            WindowInsetsControllerCompat insetsController =
                    WindowCompat.getInsetsController(window, window.getDecorView());
            insetsController.setAppearanceLightStatusBars(false);
            insetsController.setAppearanceLightNavigationBars(false);
        }
        View rootView = getView();
        if (rootView != null) {
            ViewCompat.requestApplyInsets(rootView);
        }
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putSerializable(STATE_ACTIVE_SONG, activeLyricsSong);
        outState.putSerializable(STATE_FALLBACK_QUEUE, fallbackQueue);
        outState.putInt(STATE_FALLBACK_INDEX, fallbackIndex);
        outState.putFloat(STATE_FONT_SIZE, lyricsFontSizeSp);
        outState.putBoolean(STATE_AUTO_SCROLL, autoScrollEnabled);
        outState.putInt(
                STATE_SCROLL_Y,
                lyricsScrollView == null ? restoredScrollY : lyricsScrollView.getScrollY()
        );
    }

    @Override
    public void onDestroyView() {
        handler.removeCallbacks(playbackTicker);
        handler.removeCallbacks(autoScrollTicker);
        super.onDestroyView();
        titleView = null;
        headerAuthorView = null;
        lyricsBody = null;
        footerAuthorView = null;
        miniPlayerTitle = null;
        playSelectedButton = null;
        lyricsScrollView = null;
        progressSeekBar = null;
        playPauseButton = null;
        previousButton = null;
        nextButton = null;
        autoScrollSwitch = null;
        fontSmallerButton = null;
        fontLargerButton = null;
        karaokeButton = null;
    }

    public interface PlaybackControls {
        Song getCurrentSong();

        ArrayList<Song> getCurrentQueue();

        int getCurrentQueuePosition();

        boolean hasPlayer();

        boolean isPlaying();

        int getCurrentPositionMs();

        int getDurationMs();

        void seekTo(int positionMs);

        boolean isKaraokeEnabled();

        void toggleKaraoke(Song selectedSong);

        void togglePlayback(Song selectedSong, ArrayList<Song> selectedQueue, int selectedIndex);

        void playSong(Song song, ArrayList<Song> queue, int index);

        Song skipSong(int direction, ArrayList<Song> fallbackQueue, int fallbackIndex);
    }
}
