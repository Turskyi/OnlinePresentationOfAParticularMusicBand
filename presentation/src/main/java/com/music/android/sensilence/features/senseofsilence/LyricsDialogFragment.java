package com.music.android.sensilence.features.senseofsilence;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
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
            if (!isAdded() || !autoScrollEnabled || lyricsScrollView == null) {
                return;
            }
            if (playbackControls != null && playbackControls.hasPlayer() && !playbackControls.isPlaying()) {
                setAutoScrollEnabled(false);
                return;
            }
            int maxScroll = lyricsBody.getHeight() - lyricsScrollView.getHeight();
            if (maxScroll <= 0 || lyricsScrollView.getScrollY() >= maxScroll) {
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

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStyle(STYLE_NORMAL, R.style.LyricsDialogTheme);

        Bundle state = savedInstanceState == null ? getArguments() : savedInstanceState;
        if (state != null) {
            activeLyricsSong = (Song) state.getSerializable(
                    savedInstanceState == null ? ARG_SONG : STATE_ACTIVE_SONG
            );
            ArrayList<Song> queue = (ArrayList<Song>) state.getSerializable(
                    savedInstanceState == null ? ARG_QUEUE : STATE_FALLBACK_QUEUE
            );
            if (queue != null) {
                fallbackQueue = queue;
            }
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
        } else {
            throw new IllegalStateException(
                    "The host activity must implement LyricsDialogFragment.PlaybackControls"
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

        View dragArea = view.findViewById(R.id.lyrics_drag_area);
        final float[] startY = new float[1];
        dragArea.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                startY[0] = event.getRawY();
                return true;
            }
            if (event.getAction() == MotionEvent.ACTION_UP) {
                float distance = event.getRawY() - startY[0];
                if (distance > dp(96)) {
                    dismiss();
                }
                return true;
            }
            return true;
        });

        lyricsScrollView.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_DOWN && autoScrollEnabled) {
                setAutoScrollEnabled(false);
            }
            return false;
        });

        autoScrollSwitch.setOnCheckedChangeListener((button, isChecked) ->
                setAutoScrollEnabled(isChecked)
        );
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

    private void setAutoScrollEnabled(boolean enabled) {
        autoScrollEnabled = enabled;
        if (autoScrollSwitch != null && autoScrollSwitch.isChecked() != enabled) {
            autoScrollSwitch.setChecked(enabled);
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
            window.setStatusBarColor(Color.BLACK);
            window.setNavigationBarColor(Color.BLACK);
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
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

        void togglePlayback(Song selectedSong, ArrayList<Song> selectedQueue, int selectedIndex);

        void playSong(Song song, ArrayList<Song> queue, int index);

        Song skipSong(int direction, ArrayList<Song> fallbackQueue, int fallbackIndex);
    }
}
