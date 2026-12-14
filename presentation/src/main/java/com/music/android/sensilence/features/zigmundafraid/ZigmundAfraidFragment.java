package com.music.android.sensilence.features.zigmundafraid;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.BitmapDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.media3.common.PlaybackException;

import com.music.android.sensilence.R;
import com.music.android.sensilence.common.SongAdapter;
import com.music.android.sensilence.databinding.FragmentZigmundAfraidBinding;
import com.music.android.sensilence.features.senseofsilence.LyricsDialogFragment;
import com.music.android.sensilence.features.videos.SingleVideoActivity;
import com.music.android.sensilence.features.videos.VideosActivity;
import com.music.android.sensilence.player.PlaybackController;

import java.util.ArrayList;
import java.util.List;

import javax.inject.Inject;

import dagger.hilt.android.AndroidEntryPoint;
import io.github.turskyi.domain.entities.enums.Band;
import io.github.turskyi.domain.entities.pojo.Song;

/**
 * A simple {@link Fragment} subclass.
 */
@AndroidEntryPoint
public class ZigmundAfraidFragment extends Fragment implements LyricsDialogFragment.PlaybackControls {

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
                    playbackController.showErrorDialog(getActivity(), song);
                }
            };

    private ZigmundAfraidViewModel viewModel;
    private SongAdapter songAdapter;
    private FragmentZigmundAfraidBinding binding;
    @Inject
    PlaybackController playbackController;

    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            ViewGroup container,
            Bundle savedInstanceState
    ) {
        binding = FragmentZigmundAfraidBinding.inflate(inflater, container, false);
        View view = binding.getRoot();
        setBackground();
        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(ZigmundAfraidViewModel.class);

        SongAdapter adapter = new SongAdapter(getActivity(), R.color.colorPurple);
        songAdapter = adapter;
        syncPlaybackState();
        songAdapter.setOnKaraokeClickListener(this::toggleKaraokeFromList);
        songAdapter.setOnLyricsClickListener(this::openLyrics);
        songAdapter.setOnPlayClickListener((song, position) ->
                playbackController.playOrToggleSong(getActivity(), songs, position)
        );
        songAdapter.setOnVideoClickListener(song -> {
            if (song != null && song.hasVideo()) {
                Intent intent = new Intent(getActivity(), SingleVideoActivity.class);
                intent.putExtra(SingleVideoActivity.EXTRA_YOUTUBE_VIDEO_ID, song.getYoutubeVideoId());
                intent.putExtra(SingleVideoActivity.EXTRA_TITLE, song.getNameOfTheSong());
                startActivity(intent);
            }
        });
        binding.listView.setAdapter(adapter);

        initObservers(adapter);

        binding.listView.setOnItemClickListener((parent, itemView, position, id) -> {
            if (position >= 0 && position < songs.size()) {
                Song song = songs.get(position);
                if (song.hasLyrics()) {
                    openLyrics(song, position);
                    playSongFromLyrics(song, songs, position);
                } else {
                    playbackController.playOrToggleSong(getActivity(), songs, position);
                }
            }
        });

        binding.fabVideos.setOnClickListener(v -> {
            Intent videosIntent = new Intent(getActivity(), VideosActivity.class);
            videosIntent.putExtra(VideosActivity.EXTRA_BAND, Band.ZIGMUND_AFRAID);
            startActivity(videosIntent);
        });
    }

    @Override
    public void onStart() {
        super.onStart();
        playbackController.retainConnection(this);
        playbackController.addListener(playbackListener);
        syncPlaybackState();
    }

    @Override
    public void onStop() {
        playbackController.removeListener(playbackListener);
        playbackController.releaseConnection(this);
        super.onStop();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
        songAdapter = null;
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
        if (getChildFragmentManager().findFragmentByTag(LyricsDialogFragment.TAG) == null) {
            LyricsDialogFragment.newInstance(song, new ArrayList<>(songs), position)
                    .show(getChildFragmentManager(), LyricsDialogFragment.TAG);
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
                        getActivity(),
                        song,
                        this::syncPlaybackState
                );
            }
            return;
        }

        playbackController.playInKaraokeMode(
                getActivity(),
                songs,
                index,
                this::syncPlaybackState
        );
    }

    private void initObservers(SongAdapter adapter) {
        final Observer<List<Song>> songsObserver = albumSongs -> {
            songs.clear();
            songs.addAll(albumSongs);
            adapter.clear();
            adapter.addAll(albumSongs);
        };
        viewModel.getSongs().observe(getViewLifecycleOwner(), songsObserver);

        final Observer<String> errorObserver = error -> Toast.makeText(
                getContext(),
                error,
                Toast.LENGTH_LONG
        ).show();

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
                getActivity(),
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
                getActivity(),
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
                getActivity(),
                direction,
                fallbackQueue,
                fallbackIndex
        );
    }

    private void playSongFromLyrics(Song song, ArrayList<Song> queue, int index) {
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

        playbackController.playSong(getActivity(), queue, index);
    }
}
