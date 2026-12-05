package com.music.android.sensilence.common;

import android.app.Activity;
import android.content.Intent;
import android.media.AudioAttributes;
import android.media.AudioFocusRequest;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Build;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.music.android.sensilence.R;

import java.io.IOException;
import java.util.ArrayList;

import javax.inject.Inject;
import javax.inject.Singleton;

import io.github.turskyi.domain.entities.pojo.Song;

@Singleton
public class MusicPlayerActivity extends AppCompatActivity {
    private static final String TAG = MusicPlayerActivity.class.getSimpleName();
    private final Object mediaPlayerLock = new Object();
    private MediaPlayer mediaPlayer;
    private ImageView imageView;
    private ProgressBar progressBar;
    private ArrayList<Song> currentQueue = new ArrayList<>();
    private int currentQueuePosition = -1;
    private Song currentSong;
    private volatile boolean isPreparing = false;
    private volatile boolean isKaraokeEnabled = false;

    @Inject
    public MusicPlayerActivity() {
    }

    @Override
    public void onStop() {
        super.onStop();

        /* When the activity is stopped, release the media player resources
         * because we won't be playing any more sounds. */
        releaseMediaPlayer();
    }

    private static boolean isSameSong(Song first, Song second) {
        return first != null && second != null
                && first.getAudioLink() != null
                && first.getAudioLink().equals(second.getAudioLink());
    }

    public void onSecondClick(
            android.widget.AdapterView.OnItemClickListener firstClickListener,
            ListView listView
    ) {
        synchronized (mediaPlayerLock) {
            if (mediaPlayer != null) {
                mediaPlayer.pause();
            }
            if (imageView != null) {
                imageView.setImageResource(R.drawable.ic_play_arrow);
            }
        }
        listView.setOnItemClickListener(firstClickListener);
    }

    private int requestAudioFocus(
            AudioManager audioManager,
            AudioManager.OnAudioFocusChangeListener onAudioFocusChangeListener
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            AudioFocusRequest focusRequest = new AudioFocusRequest.Builder(
                    AudioManager.AUDIOFOCUS_GAIN
            ).setAudioAttributes(createMediaAudioAttributes())
                    .setOnAudioFocusChangeListener(onAudioFocusChangeListener)
                    .build();
            return audioManager.requestAudioFocus(focusRequest);
        }
        return requestLegacyAudioFocus(audioManager, onAudioFocusChangeListener);
    }

    @SuppressWarnings("deprecation")
    private int requestLegacyAudioFocus(
            AudioManager audioManager,
            AudioManager.OnAudioFocusChangeListener onAudioFocusChangeListener
    ) {
        return audioManager.requestAudioFocus(
                onAudioFocusChangeListener,
                AudioManager.STREAM_MUSIC,
                AudioManager.AUDIOFOCUS_GAIN
        );
    }

    private AudioAttributes createMediaAudioAttributes() {
        return new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .build();
    }

    public void onFirstClick(
            final View view,
            final int position,
            final AudioManager.OnAudioFocusChangeListener onAudioFocusChangeListener,
            final MediaPlayer.OnCompletionListener mCompletionListener,
            final AdapterView.OnItemClickListener secondClickListener,
            final ListView listView,
            final ArrayList<Song> songs,
            final AudioManager audioManager,
            final Activity activity
    ) {
        if (position < 0 || position >= songs.size()) {
            return;
        }

        final Song requestedSong = songs.get(position);
        synchronized (mediaPlayerLock) {
            if (isPreparing) {
                return;
            }

            if (mediaPlayer != null && isSameSong(currentSong, requestedSong)) {
                currentQueue = new ArrayList<>(songs);
                currentQueuePosition = position;
                if (mediaPlayer.isPlaying()) {
                    mediaPlayer.pause();
                    if (imageView != null) {
                        imageView.setImageResource(R.drawable.ic_play_arrow);
                    }
                } else {
                    ProgressBar rowProgressBar = view.findViewById(R.id.loading_spinner);
                    play(
                            view,
                            rowProgressBar,
                            mediaPlayer,
                            mCompletionListener,
                            secondClickListener,
                            listView,
                            activity
                    );
                }
                return;
            }

            isKaraokeEnabled = false;

            progressBar = view.findViewById(R.id.loading_spinner);
            if (progressBar != null) {
                progressBar.setVisibility(View.VISIBLE);
            }
            isPreparing = true;
        }

        new Thread(() -> {
            try {
                if (!isOnline()) {
                    activity.runOnUiThread(() -> {
                        Toast.makeText(
                                activity,
                                activity.getString(R.string.error_no_internet),
                                Toast.LENGTH_LONG
                        ).show();
                        if (progressBar != null) {
                            progressBar.setVisibility(View.INVISIBLE);
                        }
                    });
                    return;
                }

                int result = requestAudioFocus(audioManager, onAudioFocusChangeListener);
                if (result != AudioManager.AUDIOFOCUS_REQUEST_GRANTED) {
                    activity.runOnUiThread(() -> {
                        if (progressBar != null) {
                            progressBar.setVisibility(View.INVISIBLE);
                        }
                    });
                    return;
                }

                MediaPlayer nextPlayer = new MediaPlayer();
                nextPlayer.setAudioAttributes(createMediaAudioAttributes());
                try {
                    nextPlayer.setDataSource(requestedSong.getAudioLink());
                    nextPlayer.prepare();

                    synchronized (mediaPlayerLock) {
                        releaseMediaPlayer();
                        mediaPlayer = nextPlayer;
                        currentSong = requestedSong;
                        currentQueue = new ArrayList<>(songs);
                        currentQueuePosition = position;
                    }

                    play(
                            view,
                            progressBar,
                            nextPlayer,
                            mCompletionListener,
                            secondClickListener,
                            listView,
                            activity
                    );
                } catch (IOException | IllegalStateException e) {
                    nextPlayer.release();
                    errorAlert(requestedSong, activity);
                }
            } finally {
                isPreparing = false;
            }
        }).start();
    }

    public Song getCurrentSong() {
        synchronized (mediaPlayerLock) {
            return currentSong;
        }
    }

    public ArrayList<Song> getCurrentQueue() {
        synchronized (mediaPlayerLock) {
            return new ArrayList<>(currentQueue);
        }
    }

    public int getCurrentQueuePosition() {
        synchronized (mediaPlayerLock) {
            return currentQueuePosition;
        }
    }

    public boolean hasPlayer() {
        synchronized (mediaPlayerLock) {
            return mediaPlayer != null;
        }
    }

    public boolean isPlaying() {
        synchronized (mediaPlayerLock) {
            try {
                return mediaPlayer != null && mediaPlayer.isPlaying();
            } catch (IllegalStateException ignored) {
                return false;
            }
        }
    }

    public int getCurrentPositionMs() {
        synchronized (mediaPlayerLock) {
            try {
                return mediaPlayer == null ? 0 : mediaPlayer.getCurrentPosition();
            } catch (IllegalStateException ignored) {
                return 0;
            }
        }
    }

    public int getDurationMs() {
        synchronized (mediaPlayerLock) {
            try {
                return mediaPlayer == null ? 0 : mediaPlayer.getDuration();
            } catch (IllegalStateException ignored) {
                return 0;
            }
        }
    }

    public void seekTo(int positionMs) {
        synchronized (mediaPlayerLock) {
            if (mediaPlayer != null) {
                try {
                    mediaPlayer.seekTo(positionMs);
                } catch (IllegalStateException ignored) {
                    // The player may be preparing or already released.
                }
            }
        }
    }

    public boolean isKaraokeEnabled() {
        return isKaraokeEnabled;
    }

    public void playInKaraokeMode(
            final View view,
            final int position,
            final AudioManager.OnAudioFocusChangeListener onAudioFocusChangeListener,
            final MediaPlayer.OnCompletionListener completionListener,
            final AdapterView.OnItemClickListener secondClickListener,
            final ListView listView,
            final ArrayList<Song> songs,
            final AudioManager audioManager,
            final Activity activity,
            final Runnable onKaraokeStateChanged
    ) {
        if (position < 0 || position >= songs.size()) {
            return;
        }

        final Song requestedSong = songs.get(position);
        if (!requestedSong.hasInstrumental()) {
            onFirstClick(
                    view,
                    position,
                    onAudioFocusChangeListener,
                    completionListener,
                    secondClickListener,
                    listView,
                    songs,
                    audioManager,
                    activity
            );
            return;
        }

        synchronized (mediaPlayerLock) {
            if (isPreparing) {
                return;
            }
            progressBar = view.findViewById(R.id.loading_spinner);
            if (progressBar != null) {
                progressBar.setVisibility(View.VISIBLE);
            }
            isPreparing = true;
        }

        new Thread(() -> {
            try {
                if (!isOnline()) {
                    activity.runOnUiThread(() -> {
                        Toast.makeText(
                                activity,
                                activity.getString(R.string.error_no_internet),
                                Toast.LENGTH_LONG
                        ).show();
                        if (progressBar != null) {
                            progressBar.setVisibility(View.INVISIBLE);
                        }
                    });
                    return;
                }

                int result = requestAudioFocus(audioManager, onAudioFocusChangeListener);
                if (result != AudioManager.AUDIOFOCUS_REQUEST_GRANTED) {
                    activity.runOnUiThread(() -> {
                        if (progressBar != null) {
                            progressBar.setVisibility(View.INVISIBLE);
                        }
                    });
                    return;
                }

                MediaPlayer nextPlayer = new MediaPlayer();
                nextPlayer.setAudioAttributes(createMediaAudioAttributes());
                nextPlayer.setDataSource(requestedSong.getInstrumentalUrl());
                nextPlayer.prepare();

                synchronized (mediaPlayerLock) {
                    releaseMediaPlayer();
                    mediaPlayer = nextPlayer;
                    currentSong = requestedSong;
                    currentQueue = new ArrayList<>(songs);
                    currentQueuePosition = position;
                    isKaraokeEnabled = true;
                }

                play(
                        view,
                        progressBar,
                        nextPlayer,
                        completionListener,
                        secondClickListener,
                        listView,
                        activity
                );
                activity.runOnUiThread(() -> {
                    if (onKaraokeStateChanged != null) {
                        onKaraokeStateChanged.run();
                    }
                });
            } catch (IOException | IllegalStateException e) {
                activity.runOnUiThread(() ->
                        errorAlert(requestedSong, activity)
                );
            } finally {
                synchronized (mediaPlayerLock) {
                    isPreparing = false;
                }
            }
        }).start();
    }

    public void toggleKaraoke(
            Activity activity,
            Song song,
            Runnable onKaraokeStateChanged
    ) {
        if (song == null || !song.hasInstrumental()) {
            return;
        }

        synchronized (mediaPlayerLock) {
            if (isPreparing) {
                return;
            }
            isPreparing = true;
        }

        final boolean enableKaraoke = !isKaraokeEnabled;
        final String targetUrl = enableKaraoke
                ? song.getInstrumentalUrl()
                : song.getAudioLink();
        final int positionMs;
        final boolean wasPlaying;
        synchronized (mediaPlayerLock) {
            positionMs = mediaPlayer == null ? 0 : getCurrentPositionMs();
            wasPlaying = mediaPlayer != null && isPlaying();
        }

        new Thread(() -> {
            MediaPlayer nextPlayer = new MediaPlayer();
            try {
                nextPlayer.setAudioAttributes(createMediaAudioAttributes());
                nextPlayer.setDataSource(targetUrl);
                nextPlayer.prepare();
                nextPlayer.setOnCompletionListener(
                        mp -> releaseMediaPlayer()
                );

                synchronized (mediaPlayerLock) {
                    if (mediaPlayer != null) {
                        mediaPlayer.pause();
                        mediaPlayer.release();
                    }
                    mediaPlayer = nextPlayer;
                    isKaraokeEnabled = enableKaraoke;
                    mediaPlayer.seekTo(positionMs);
                    if (wasPlaying || enableKaraoke) {
                        mediaPlayer.start();
                    }
                }

                activity.runOnUiThread(() -> {
                    if (onKaraokeStateChanged != null) {
                        onKaraokeStateChanged.run();
                    }
                });
            } catch (IOException | IllegalStateException e) {
                nextPlayer.release();
                Log.e(TAG, "Unable to switch karaoke audio", e);
                activity.runOnUiThread(() -> {
                    Toast.makeText(
                            activity,
                            activity.getString(R.string.alert_error_message),
                            Toast.LENGTH_LONG
                    ).show();
                    if (onKaraokeStateChanged != null) {
                        onKaraokeStateChanged.run();
                    }
                });
            } finally {
                synchronized (mediaPlayerLock) {
                    isPreparing = false;
                }
            }
        }).start();
    }

    public void togglePlayback(
            Activity activity,
            ListView listView,
            AdapterView.OnItemClickListener firstClickListener,
            AdapterView.OnItemClickListener secondClickListener
    ) {
        final boolean showPauseIcon;
        synchronized (mediaPlayerLock) {
            if (mediaPlayer == null) {
                return;
            }
            try {
                if (mediaPlayer.isPlaying()) {
                    mediaPlayer.pause();
                    showPauseIcon = false;
                } else {
                    mediaPlayer.start();
                    showPauseIcon = true;
                }
            } catch (IllegalStateException ignored) {
                // The player may finish while the lyrics controls are pressed.
                return;
            }
        }

        activity.runOnUiThread(() -> {
            if (imageView != null) {
                imageView.setImageResource(
                        showPauseIcon ? R.drawable.ic_pause : R.drawable.ic_play_arrow
                );
            }
            listView.setOnItemClickListener(
                    showPauseIcon ? secondClickListener : firstClickListener
            );
        });
    }

    /**
     * Clean up the media player by releasing its resources.
     */
    public void releaseMediaPlayer() {
        synchronized (mediaPlayerLock) {
            // If the media player is not null, then it may be currently
            // playing a sound.
            if (mediaPlayer != null) {
                /* Regardless of the current state of the media player,
                release its resources
                 * because we no longer need it. */
                mediaPlayer.release();

                /* Set the media player back to null. For our code, we've
                 * decided that setting the media player to null is an easy way
                 * to tell that the media player is not configured to play an
                 * audio file at the moment. */
                mediaPlayer = null;
            }
            isKaraokeEnabled = false;
        }
    }

    public void onFocusChange(int focusChange, MediaPlayer mMediaPlayer) {
        if (mMediaPlayer == null) {
            mMediaPlayer = this.mediaPlayer;
        }
        if (mMediaPlayer == null) {
            return;
        }
        if (focusChange == AudioManager.AUDIOFOCUS_LOSS_TRANSIENT ||
                focusChange == AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK) {
            /* The AUDIOFOCUS_LOSS_TRANSIENT case means that we've lost audio
             * focus short amount of time.
             * The AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK case means
             * our app is allowed to continue playing sound but at a lower
             * volume.
             * */

            /* Pause playback and reset player to the start of the file.
             * That way, when play the song from the beginning when we resume
             * playback.
             *  */
            mMediaPlayer.pause();
            mMediaPlayer.seekTo(mMediaPlayer.getCurrentPosition());
        } else if (focusChange == AudioManager.AUDIOFOCUS_GAIN) {
            /* The AUDIOFOCUS_GAIN case means we have regained focus and can
             * resume playback */
            mMediaPlayer.start();
        } else if (focusChange == AudioManager.AUDIOFOCUS_LOSS) {
            /* The AUDIOFOCUS_LOSS case means we've lost audio focus and
             * stop playback and cleanup resources */
            releaseMediaPlayer();
        }
    }

    //just a note: do not remove media player from parameters
    private void play(
            View view,
            ProgressBar progressBar,
            MediaPlayer mMediaPlayer,
            MediaPlayer.OnCompletionListener mCompletionListener,
            Object secondClickListener,
            AdapterView<?> listView,
            Activity activity
    ) {
        mMediaPlayer.start();
        activity.runOnUiThread(() -> {
            if (progressBar != null) {
                progressBar.setVisibility(View.INVISIBLE);
            }
            imageView = view.findViewById(R.id.iv_btn_play);
            imageView.setImageResource(R.drawable.ic_pause);
            listView.setOnItemClickListener(
                    (AdapterView.OnItemClickListener) secondClickListener
            );
        });

        /* Set up a listener on the media player, so that we can stop and
         * release the media player once the sounds has finished
         * */
        mMediaPlayer.setOnCompletionListener(mCompletionListener);
    }

    /**
     * Checks the device is online or not
     */
    private boolean isOnline() {
        Runtime runtime = Runtime.getRuntime();
        try {
            Process ipProcess = runtime.exec(
                    "/system/bin/ping -c 1 8.8.8.8"
            );
            int exitValue = ipProcess.waitFor();
            return (exitValue == 0);
        } catch (IOException e) {
            Log.e(TAG, "Unable to determine network availability", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            Log.e(TAG, "Network availability check was interrupted", e);
        }
        return false;
    }

    private void errorAlert(final Song song, final Activity activity) {
        activity.runOnUiThread(() -> {
            AlertDialog dialog = new AlertDialog.Builder(activity)
                    .setTitle(activity.getString(R.string.alert_error_title))
                    .setMessage(activity.getString(R.string.alert_error_message))
                    .setCancelable(false)
                    .setPositiveButton(activity.getString(R.string.yes), (errorDialog, which) -> {
                        Intent intent = new Intent(
                                Intent.ACTION_SENDTO,
                                Uri.fromParts(
                                        activity.getString(R.string.scheme_mailto),
                                        activity.getString(R.string.email),
                                        null
                                )
                        );
                        intent.putExtra(
                                Intent.EXTRA_SUBJECT,
                                activity.getString(R.string.error_message_intro)
                                        + song.getNameOfTheSong()
                        );
                        if (intent.resolveActivity(activity.getPackageManager()) != null) {
                            activity.startActivity(intent);
                        }
                    })
                    .setNegativeButton(activity.getString(R.string.no), (errorDialog, id) -> {
                        Toast.makeText(
                                activity,
                                activity.getString(R.string.error_message_try_tomorrow),
                                Toast.LENGTH_SHORT
                        ).show();
                        errorDialog.cancel();
                        Intent newIntent = new Intent(activity, activity.getClass());
                        activity.startActivity(newIntent);
                    })
                    .create();
            dialog.show();
        });
    }
}
