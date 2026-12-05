package com.music.android.sensilence.features.zigmundafraid;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.BitmapDrawable;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;

import com.music.android.sensilence.R;
import com.music.android.sensilence.common.MusicPlayerActivity;
import com.music.android.sensilence.common.SongAdapter;
import com.music.android.sensilence.databinding.ActivitySongListBinding;
import com.music.android.sensilence.features.senseofsilence.LyricsDialogFragment;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import javax.inject.Inject;

import dagger.hilt.android.AndroidEntryPoint;
import io.github.turskyi.domain.entities.pojo.Song;

/**
 * A simple {@link Fragment} subclass.
 */
@AndroidEntryPoint
public class ZigmundAfraidFragment extends Fragment implements LyricsDialogFragment.PlaybackControls {

    // Create an empty array of songs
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
                            binding.listView,
                            songs,
                            audioManager,
                            getActivity()
                    );
                }
            };
    private final AdapterView.OnItemClickListener secondClickListener =
            new AdapterView.OnItemClickListener() {
                @Override
                public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                    musicPlayerActivity.onSecondClick(firstClickListener, binding.listView);
                }
            };
    protected MediaPlayer mediaPlayer;
    @Inject
    MusicPlayerActivity musicPlayerActivity;
    private ZigmundAfraidViewModel viewModel;
    private SongAdapter songAdapter;
    /**
     * Handles audio focus when playing a sound file
     */
    private AudioManager audioManager;
    private ActivitySongListBinding binding;

    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            ViewGroup container,
            Bundle savedInstanceState
    ) {
        binding = ActivitySongListBinding.inflate(inflater, container, false);
        View view = binding.getRoot();
        setBackground();
        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(ZigmundAfraidViewModel.class);

        /* Create an {@link SongAdapter}, whose data source is a list of {@link Song}s.
         * The adapter knows how to create list items for each item in the list. */
        SongAdapter adapter = new SongAdapter(getActivity(), R.color.colorPurple);
        songAdapter = adapter;
        songAdapter.setKaraokeEnabled(
                musicPlayerActivity.isKaraokeEnabled(),
                musicPlayerActivity.getCurrentSong()
        );
        songAdapter.setOnKaraokeClickListener(song ->
                toggleKaraokeFromList(song)
        );
        binding.listView.setAdapter(adapter);

        adapter.setOnLyricsClickListener((song, position) ->
                LyricsDialogFragment.newInstance(song, new ArrayList<>(songs), position)
                        .show(getChildFragmentManager(), LyricsDialogFragment.TAG)
        );

        initObservers(adapter);

        //Set a click listener to play the audio when the list item is clicked on
        binding.listView.setOnItemClickListener(firstClickListener);

        //Create and set up the {@link AudioManager} to request audio focus
        audioManager = (AudioManager) requireActivity().getSystemService(Context.AUDIO_SERVICE);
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
                    requireActivity(),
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
            FrameLayout detachedRow = new FrameLayout(requireContext());
            ImageView playButton = new ImageView(requireContext());
            playButton.setId(R.id.iv_btn_play);
            detachedRow.addView(playButton, new FrameLayout.LayoutParams(1, 1));
            ProgressBar loading = new ProgressBar(requireContext());
            loading.setId(R.id.loading_spinner);
            detachedRow.addView(loading, new FrameLayout.LayoutParams(1, 1));
            row = detachedRow;
        }

        musicPlayerActivity.playInKaraokeMode(
                row,
                index,
                onAudioFocusChangeListener,
                completionListener,
                secondClickListener,
                binding.listView,
                songs,
                audioManager,
                requireActivity(),
                () -> songAdapter.setKaraokeEnabled(true, song)
        );
    }

    private void initObservers(@SuppressWarnings("unused") SongAdapter adapter) {
        // Create the observer which updates the UI.
        final Observer<List<Song>> songsObserver = albumSongs -> {
            // Update the UI
            if (songs.isEmpty()) {
                songs.addAll(albumSongs);
            }
            adapter.addAll(songs);
        };
        viewModel.getSongs().observe(getViewLifecycleOwner(), songsObserver);

        // Create the observer which updates the UI.
        final Observer<String> errorObserver = error -> Toast.makeText(
                getContext(),
                error,
                Toast.LENGTH_LONG
        ).show();

        // Observe the LiveData, passing in this activity as the LifecycleOwner and the observer.
        viewModel.getErrorMessage().observe(getViewLifecycleOwner(), errorObserver);
    }

    private void setBackground() {
        Bitmap bmp = BitmapFactory.decodeResource(getResources(), R.drawable.zigmund_afraid_cover);
        BitmapDrawable bitmapDrawable = new BitmapDrawable(getResources(), bmp);
        bitmapDrawable.setAlpha(100);
        binding.listView.setBackground(bitmapDrawable);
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
                requireActivity(),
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
        if (musicPlayerActivity.hasPlayer() && sameSong(currentSong, selectedSong)) {
            musicPlayerActivity.togglePlayback(
                    getActivity(),
                    binding.listView,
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

    private void playSongFromLyrics(Song song, ArrayList<Song> queue, int index) {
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
            FrameLayout detachedRow = new FrameLayout(requireContext());
            ImageView playButton = new ImageView(requireContext());
            playButton.setId(R.id.iv_btn_play);
            detachedRow.addView(playButton, new FrameLayout.LayoutParams(1, 1));
            ProgressBar loading = new ProgressBar(requireContext());
            loading.setId(R.id.loading_spinner);
            detachedRow.addView(loading, new FrameLayout.LayoutParams(1, 1));
            row = detachedRow;
        }

        musicPlayerActivity.onFirstClick(
                row,
                index,
                onAudioFocusChangeListener,
                completionListener,
                secondClickListener,
                binding.listView,
                queue,
                audioManager,
                getActivity()
        );
    }

    private View findVisibleSongRow(Song song, int position) {
        if (binding == null || binding.listView.getAdapter() == null || position < 0 || position >= binding.listView.getAdapter().getCount()) {
            return null;
        }
        Object item = binding.listView.getAdapter().getItem(position);
        if (!(item instanceof Song) || !sameSong((Song) item, song)) {
            return null;
        }

        int childIndex = position - binding.listView.getFirstVisiblePosition();
        if (childIndex < 0 || childIndex >= binding.listView.getChildCount()) {
            return null;
        }
        return binding.listView.getChildAt(childIndex);
    }

    private boolean sameSong(Song first, Song second) {
        if (first == second) return true;
        if (first == null || second == null) return false;
        return Objects.equals(first.getNameOfTheSong(), second.getNameOfTheSong())
                && Objects.equals(first.getAlbum(), second.getAlbum());
    }
}
