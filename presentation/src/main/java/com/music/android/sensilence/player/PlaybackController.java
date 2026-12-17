package com.music.android.sensilence.player;

import android.app.Activity;
import android.content.ComponentName;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.media3.common.MediaItem;
import androidx.media3.common.MediaMetadata;
import androidx.media3.common.PlaybackException;
import androidx.media3.common.Player;
import androidx.media3.session.MediaController;
import androidx.media3.session.SessionToken;

import com.google.common.util.concurrent.ListenableFuture;
import com.music.android.sensilence.R;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import javax.inject.Inject;
import javax.inject.Singleton;

import dagger.hilt.android.qualifiers.ApplicationContext;
import io.github.turskyi.domain.entities.pojo.Song;

/**
 * Application-scoped controller that bridges the UI with {@link PlaybackService}
 * via a Media3 {@link MediaController}.
 */
@Singleton
public class PlaybackController {
    private static final String TAG = PlaybackController.class.getSimpleName();
    private static final String EXTRA_AUDIO_LINK = "extra_audio_link";
    private static final String EXTRA_IS_KARAOKE = "extra_is_karaoke";
    private static final String EXTRA_INSTRUMENTAL_URL = "extra_instrumental_url";
    private static final String EXTRA_IMAGE_RES_ID = "extra_image_res_id";
    private static final String EXTRA_IMAGE_RESOURCE = "extra_image_resource";
    private static final String EXTRA_LYRICS = "extra_lyrics";
    private static final String EXTRA_AUTHOR = "extra_author";
    private static final String EXTRA_SOURCE_URL = "extra_source_url";

    private final Context appContext;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final Set<Object> connectionOwners = new LinkedHashSet<>();
    private final Set<PlaybackListener> listeners = new LinkedHashSet<>();
    private final List<ControllerAction> pendingCommands = new ArrayList<>();
    private final Player.Listener playerListener = new Player.Listener() {
        @Override
        public void onIsPlayingChanged(boolean isPlaying) {
            notifyPlaybackStateChanged();
        }

        @Override
        public void onPlayWhenReadyChanged(boolean playWhenReady, int reason) {
            notifyPlaybackStateChanged();
        }

        @Override
        public void onPlaybackStateChanged(int playbackState) {
            notifyPlaybackStateChanged();
        }

        @Override
        public void onMediaItemTransition(@Nullable MediaItem mediaItem, int reason) {
            notifyPlaybackStateChanged();
        }

        @Override
        public void onPlayerError(@NonNull PlaybackException error) {
            Log.e(TAG, "Playback error", error);
            Song song = getCurrentSong();
            notifyPlaybackError(song, error);
            notifyPlaybackStateChanged();
        }
    };
    @Nullable
    private ListenableFuture<MediaController> controllerFuture;
    @Nullable
    private MediaController mediaController;

    @Inject
    public PlaybackController(@ApplicationContext Context context) {
        this.appContext = context.getApplicationContext();
    }

    public static boolean isSameSong(@Nullable Song first, @Nullable Song second) {
        if (first == second) {
            return true;
        }
        if (first == null || second == null) {
            return false;
        }
        String firstLink = first.getAudioLink();
        String secondLink = second.getAudioLink();
        if (firstLink != null && secondLink != null) {
            return firstLink.equals(secondLink);
        }
        return Objects.equals(first.getNameOfTheSong(), second.getNameOfTheSong())
                && Objects.equals(first.getAlbum(), second.getAlbum());
    }

    private static boolean hasLoadedItems(@NonNull MediaController controller) {
        return controller.getMediaItemCount() > 0
                && controller.getPlaybackState() != Player.STATE_IDLE;
    }

    private static boolean isControllerPlaying(@Nullable MediaController controller) {
        if (controller == null || !controller.isConnected()) {
            return false;
        }
        int state = controller.getPlaybackState();
        return controller.isPlaying()
                || (state == Player.STATE_BUFFERING && controller.getPlayWhenReady());
    }

    private static boolean isKaraokeEnabled(@Nullable MediaItem mediaItem) {
        if (mediaItem == null || mediaItem.mediaMetadata.extras == null) {
            return false;
        }
        return mediaItem.mediaMetadata.extras.getBoolean(EXTRA_IS_KARAOKE, false);
    }

    @NonNull
    private static Bundle createExtras(@NonNull Song song, boolean activeKaraoke) {
        Bundle extras = new Bundle();
        extras.putString(EXTRA_AUDIO_LINK, song.getAudioLink());
        extras.putBoolean(EXTRA_IS_KARAOKE, activeKaraoke);
        extras.putString(EXTRA_INSTRUMENTAL_URL, song.getInstrumentalUrl());
        extras.putInt(EXTRA_IMAGE_RES_ID, song.getImageResourceId());
        extras.putString(EXTRA_IMAGE_RESOURCE, song.getImageResource());
        extras.putString(EXTRA_LYRICS, song.getLyrics());
        extras.putString(EXTRA_AUTHOR, song.getAuthor());
        extras.putString(EXTRA_SOURCE_URL, song.getSourceUrl());
        return extras;
    }

    @Nullable
    private static Song fromMediaItem(@Nullable MediaItem item) {
        if (item == null) {
            return null;
        }
        MediaMetadata metadata = item.mediaMetadata;
        Bundle extras = metadata.extras;
        String songName = metadata.title != null ? metadata.title.toString() : "";
        String bandName = metadata.artist != null ? metadata.artist.toString() : "";
        String albumName = metadata.albumTitle != null ? metadata.albumTitle.toString() : "";
        String audioLink = extras != null && extras.getString(EXTRA_AUDIO_LINK) != null
                ? extras.getString(EXTRA_AUDIO_LINK)
                : item.mediaId;
        int imageResId = extras != null ? extras.getInt(EXTRA_IMAGE_RES_ID, -1) : -1;
        String imageResource = extras != null ? extras.getString(EXTRA_IMAGE_RESOURCE, "") : "";
        String lyrics = extras != null ? extras.getString(EXTRA_LYRICS) : null;
        String author = extras != null ? extras.getString(EXTRA_AUTHOR) : null;
        String sourceUrl = extras != null ? extras.getString(EXTRA_SOURCE_URL) : null;
        String instrumentalUrl = extras != null ? extras.getString(EXTRA_INSTRUMENTAL_URL) : null;

        return new Song(
                bandName,
                albumName,
                songName,
                imageResId,
                imageResource,
                audioLink,
                lyrics,
                author,
                sourceUrl,
                instrumentalUrl
        );
    }

    public void retainConnection(@NonNull Object owner) {
        runOnMain(() -> {
            connectionOwners.add(owner);
            ensureConnected();
        });
    }

    public void releaseConnection(@NonNull Object owner) {
        runOnMain(() -> {
            connectionOwners.remove(owner);
            if (connectionOwners.isEmpty() && pendingCommands.isEmpty()) {
                disconnect();
            }
        });
    }

    public void addListener(@NonNull PlaybackListener listener) {
        runOnMain(() -> listeners.add(listener));
    }

    public void removeListener(@NonNull PlaybackListener listener) {
        runOnMain(() -> listeners.remove(listener));
    }

    public void playOrToggleSong(
            @Nullable Activity activity,
            @NonNull List<Song> queue,
            int position
    ) {
        if (position < 0 || position >= queue.size()) {
            return;
        }
        final Song requestedSong = queue.get(position);
        final List<Song> queueSnapshot = new ArrayList<>(queue);
        runWithController(controller -> {
            if (hasLoadedItems(controller) && isSameSong(fromMediaItem(controller.getCurrentMediaItem()), requestedSong)) {
                toggleControllerPlayback(controller);
                return;
            }
            if (isOffline()) {
                showOfflineToast(activity);
                return;
            }
            startQueue(controller, queueSnapshot, position, false);
        });
    }

    public void playInKaraokeMode(
            @Nullable Activity activity,
            @NonNull List<Song> queue,
            int position,
            @Nullable Runnable onKaraokeStateChanged
    ) {
        if (position < 0 || position >= queue.size()) {
            return;
        }
        final Song requestedSong = queue.get(position);
        if (!requestedSong.hasInstrumental()) {
            playOrToggleSong(activity, queue, position);
            return;
        }
        final List<Song> queueSnapshot = new ArrayList<>(queue);
        runWithController(controller -> {
            if (isOffline()) {
                showOfflineToast(activity);
                return;
            }
            startQueue(controller, queueSnapshot, position, true);
            if (onKaraokeStateChanged != null) {
                onKaraokeStateChanged.run();
            }
        });
    }

    public void playSong(
            @Nullable Activity activity,
            @NonNull List<Song> queue,
            int position
    ) {
        if (position < 0 || position >= queue.size()) {
            return;
        }
        final List<Song> queueSnapshot = new ArrayList<>(queue);
        runWithController(controller -> {
            if (isOffline()) {
                showOfflineToast(activity);
                return;
            }
            startQueue(controller, queueSnapshot, position, false);
        });
    }

    public void togglePlayback(
            @Nullable Activity activity,
            @NonNull Song selectedSong,
            @NonNull List<Song> fallbackQueue,
            int fallbackIndex
    ) {
        final List<Song> queueSnapshot = new ArrayList<>(fallbackQueue);

        runWithController(controller -> {
            if (hasLoadedItems(controller) && isSameSong(fromMediaItem(controller.getCurrentMediaItem()), selectedSong)) {
                toggleControllerPlayback(controller);
            } else if (fallbackIndex >= 0 && fallbackIndex < queueSnapshot.size()) {
                if (isOffline()) {
                    showOfflineToast(activity);
                    return;
                }
                startQueue(controller, queueSnapshot, fallbackIndex, false);
            }
        });
    }

    public void toggleKaraoke(
            @Nullable Activity activity,
            @Nullable Song song,
            @Nullable Runnable onKaraokeStateChanged
    ) {
        if (song == null || !song.hasInstrumental()) {
            return;
        }
        runWithController(controller -> {
            if (!hasLoadedItems(controller) || !isSameSong(fromMediaItem(controller.getCurrentMediaItem()), song)) {
                return;
            }
            if (isOffline()) {
                showOfflineToast(activity);
                return;
            }

            int currentIndex = controller.getCurrentMediaItemIndex();
            if (currentIndex < 0 || currentIndex >= controller.getMediaItemCount()) {
                return;
            }

            boolean enableKaraoke = !isKaraokeEnabled(controller.getCurrentMediaItem());
            long positionMs = Math.max(0L, controller.getCurrentPosition());
            boolean wasPlaying = isControllerPlaying(controller);

            List<MediaItem> updatedItems = new ArrayList<>(controller.getMediaItemCount());
            for (int i = 0; i < controller.getMediaItemCount(); i++) {
                if (i == currentIndex) {
                    updatedItems.add(toMediaItem(song, enableKaraoke));
                } else {
                    updatedItems.add(controller.getMediaItemAt(i));
                }
            }

            controller.setMediaItems(updatedItems, currentIndex, positionMs);
            controller.prepare();
            if (wasPlaying || enableKaraoke) {
                controller.play();
            } else {
                controller.pause();
            }
            notifyPlaybackStateChanged();
            if (onKaraokeStateChanged != null) {
                onKaraokeStateChanged.run();
            }
        });
    }

    @Nullable
    public Song skipSong(
            @Nullable Activity activity,
            int direction,
            @NonNull List<Song> fallbackQueue,
            int fallbackIndex
    ) {
        if (direction == 0) {
            return null;
        }
        MediaController controller = mediaController;
        if (controller != null && controller.isConnected() && hasLoadedItems(controller)) {
            int currentIndex = controller.getCurrentMediaItemIndex();
            int nextIndex = currentIndex + direction;
            if (nextIndex < 0 || nextIndex >= controller.getMediaItemCount()) {
                return null;
            }
            if (isOffline()) {
                showOfflineToast(activity);
                return null;
            }
            Song nextSong = fromMediaItem(controller.getMediaItemAt(nextIndex));
            controller.seekToDefaultPosition(nextIndex);
            controller.prepare();
            controller.play();
            return nextSong;
        }

        int nextIndex = fallbackIndex + direction;
        if (nextIndex < 0 || nextIndex >= fallbackQueue.size()) {
            return null;
        }
        if (isOffline()) {
            showOfflineToast(activity);
            return null;
        }
        Song nextSong = fallbackQueue.get(nextIndex);
        playSong(activity, fallbackQueue, nextIndex);
        return nextSong;
    }

    @Nullable
    public Song getCurrentSong() {
        MediaController controller = mediaController;
        if (controller == null || !controller.isConnected() || !hasLoadedItems(controller)) {
            return null;
        }
        return fromMediaItem(controller.getCurrentMediaItem());
    }

    @NonNull
    public ArrayList<Song> getCurrentQueue() {
        ArrayList<Song> queue = new ArrayList<>();
        MediaController controller = mediaController;
        if (controller == null || !controller.isConnected()) {
            return queue;
        }
        int count = controller.getMediaItemCount();
        for (int i = 0; i < count; i++) {
            Song song = fromMediaItem(controller.getMediaItemAt(i));
            if (song != null) {
                queue.add(song);
            }
        }
        return queue;
    }

    public int getCurrentQueuePosition() {
        MediaController controller = mediaController;
        if (controller == null || !controller.isConnected() || !hasLoadedItems(controller)) {
            return -1;
        }
        return controller.getCurrentMediaItemIndex();
    }

    public boolean hasPlayer() {
        MediaController controller = mediaController;
        return controller != null && controller.isConnected() && hasLoadedItems(controller);
    }

    public boolean isPlaying() {
        return isControllerPlaying(mediaController);
    }

    public void pause() {
        MediaController controller = mediaController;
        if (controller != null && controller.isConnected() && isControllerPlaying(controller)) {
            controller.pause();
            notifyPlaybackStateChanged();
        }
    }

    public boolean isBuffering() {
        MediaController controller = mediaController;
        return controller != null
                && controller.isConnected()
                && controller.getPlaybackState() == Player.STATE_BUFFERING
                && controller.getPlayWhenReady();
    }

    public int getCurrentPositionMs() {
        MediaController controller = mediaController;
        if (controller == null || !controller.isConnected()) {
            return 0;
        }
        return (int) Math.max(0L, controller.getCurrentPosition());
    }

    public int getDurationMs() {
        MediaController controller = mediaController;
        if (controller == null || !controller.isConnected()) {
            return 0;
        }
        long duration = controller.getDuration();
        return duration <= 0 ? 0 : (int) duration;
    }

    public void seekTo(int positionMs) {
        MediaController controller = mediaController;
        if (controller != null && controller.isConnected()) {
            controller.seekTo(Math.max(0, positionMs));
        }
    }

    public boolean isKaraokeEnabled() {
        MediaController controller = mediaController;
        if (controller == null || !controller.isConnected() || !hasLoadedItems(controller)) {
            return false;
        }
        return isKaraokeEnabled(controller.getCurrentMediaItem());
    }

    public void showErrorDialog(@Nullable Activity activity, @Nullable Song song) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        String songTitle = song != null && song.getNameOfTheSong() != null
                ? song.getNameOfTheSong()
                : "";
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
                            activity.getString(R.string.error_message_intro) + songTitle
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
                })
                .create();
        dialog.show();
    }

    private void ensureConnected() {
        if (controllerFuture != null) {
            return;
        }
        SessionToken sessionToken = new SessionToken(
                appContext,
                new ComponentName(appContext, PlaybackService.class)
        );
        ListenableFuture<MediaController> future =
                new MediaController.Builder(appContext, sessionToken).buildAsync();
        controllerFuture = future;
        future.addListener(() -> {
            if (controllerFuture != future) {
                MediaController.releaseFuture(future);
                return;
            }
            try {
                MediaController controller = future.get();
                mediaController = controller;
                controller.addListener(playerListener);
                flushPendingCommands(controller);
                notifyPlaybackStateChanged();
                if (connectionOwners.isEmpty()) {
                    disconnect();
                }
            } catch (Exception e) {
                Log.e(TAG, "Unable to connect to PlaybackService", e);
                controllerFuture = null;
                mediaController = null;
                pendingCommands.clear();
            }
        }, ContextCompat.getMainExecutor(appContext));
    }

    private void disconnect() {
        pendingCommands.clear();
        if (mediaController != null) {
            mediaController.removeListener(playerListener);
            mediaController = null;
        }
        if (controllerFuture != null) {
            MediaController.releaseFuture(controllerFuture);
            controllerFuture = null;
        }
    }

    private void runWithController(@NonNull ControllerAction action) {
        runOnMain(() -> {
            MediaController controller = mediaController;
            if (controller != null && controller.isConnected()) {
                action.run(controller);
            } else {
                pendingCommands.add(action);
                ensureConnected();
            }
        });
    }

    private void flushPendingCommands(@NonNull MediaController controller) {
        if (pendingCommands.isEmpty()) {
            return;
        }
        List<ControllerAction> actions = new ArrayList<>(pendingCommands);
        pendingCommands.clear();
        for (ControllerAction action : actions) {
            action.run(controller);
        }
    }

    private void startQueue(
            @NonNull MediaController controller,
            @NonNull List<Song> queue,
            int position,
            boolean useKaraoke
    ) {
        List<MediaItem> mediaItems = new ArrayList<>(queue.size());
        for (int i = 0; i < queue.size(); i++) {
            mediaItems.add(toMediaItem(queue.get(i), useKaraoke && i == position));
        }
        controller.setMediaItems(mediaItems, position, 0L);
        controller.prepare();
        controller.play();
        notifyPlaybackStateChanged();
    }

    private void toggleControllerPlayback(@NonNull MediaController controller) {
        if (isControllerPlaying(controller)) {
            controller.pause();
        } else {
            if (controller.getPlaybackState() == Player.STATE_ENDED) {
                controller.seekToDefaultPosition();
            }
            controller.prepare();
            controller.play();
        }
        notifyPlaybackStateChanged();
    }

    @NonNull
    private MediaItem toMediaItem(@NonNull Song song, boolean karaoke) {
        boolean activeKaraoke = karaoke && song.hasInstrumental();
        String playbackUri = activeKaraoke ? song.getInstrumentalUrl() : song.getAudioLink();

        Bundle extras = createExtras(song, activeKaraoke);

        MediaMetadata.Builder metadataBuilder = new MediaMetadata.Builder()
                .setTitle(song.getNameOfTheSong())
                .setArtist(song.getNameOfTheBand())
                .setAlbumTitle(song.getAlbum())
                .setExtras(extras);

        if (song.hasImage() && song.getImageResourceId() > 0) {
            Uri artworkUri = new Uri.Builder()
                    .scheme(ContentResolver.SCHEME_ANDROID_RESOURCE)
                    .authority(appContext.getPackageName())
                    .path(Integer.toString(song.getImageResourceId()))
                    .build();
            metadataBuilder.setArtworkUri(artworkUri);
        }

        return new MediaItem.Builder()
                .setMediaId(song.getAudioLink() != null ? song.getAudioLink() : playbackUri)
                .setUri(playbackUri)
                .setMediaMetadata(metadataBuilder.build())
                .build();
    }

    private boolean isOffline() {
        ConnectivityManager connectivityManager =
                (ConnectivityManager) appContext.getSystemService(Context.CONNECTIVITY_SERVICE);
        if (connectivityManager == null) {
            return false;
        }
        Network activeNetwork = connectivityManager.getActiveNetwork();
        if (activeNetwork == null) {
            return true;
        }
        NetworkCapabilities capabilities = connectivityManager.getNetworkCapabilities(activeNetwork);
        return capabilities == null
                || !capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
    }

    private void showOfflineToast(@Nullable Activity activity) {
        Context toastContext = activity != null ? activity : appContext;
        Toast.makeText(
                toastContext,
                appContext.getString(R.string.error_no_internet),
                Toast.LENGTH_LONG
        ).show();
    }

    private void notifyPlaybackStateChanged() {
        for (PlaybackListener listener : new ArrayList<>(listeners)) {
            listener.onPlaybackStateChanged();
        }
    }

    private void notifyPlaybackError(@Nullable Song song, @NonNull PlaybackException error) {
        for (PlaybackListener listener : new ArrayList<>(listeners)) {
            listener.onPlaybackError(song, error);
        }
    }

    private void runOnMain(@NonNull Runnable action) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            action.run();
        } else {
            mainHandler.post(action);
        }
    }

    private interface ControllerAction {
        void run(@NonNull MediaController controller);
    }

    public interface PlaybackListener {
        void onPlaybackStateChanged();

        default void onPlaybackError(@Nullable Song song, @NonNull PlaybackException error) {
        }
    }
}
