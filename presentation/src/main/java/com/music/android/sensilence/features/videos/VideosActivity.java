package com.music.android.sensilence.features.videos;

import android.content.pm.ActivityInfo;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebChromeClient;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.IntentCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.music.android.sensilence.R;
import com.music.android.sensilence.databinding.ActivityVideosBinding;
import com.music.android.sensilence.player.PlaybackController;

import java.util.List;

import javax.inject.Inject;

import dagger.hilt.android.AndroidEntryPoint;
import io.github.turskyi.data.repository.VideoCatalog;
import io.github.turskyi.domain.entities.enums.Band;
import io.github.turskyi.domain.entities.pojo.Video;

@AndroidEntryPoint
public class VideosActivity extends AppCompatActivity implements VideoAdapter.VideoCallback {
    public static final String EXTRA_BAND = "com.music.android.sensilence.EXTRA_BAND";
    @Inject
    PlaybackController playbackController;
    private ActivityVideosBinding binding;
    private VideoAdapter videoAdapter;
    @Nullable
    private View customView;
    @Nullable
    private WebChromeClient.CustomViewCallback customViewCallback;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setBackgroundDrawableResource(android.R.color.black);
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        WindowInsetsControllerCompat insetsController =
                WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        insetsController.setAppearanceLightStatusBars(false);
        insetsController.setAppearanceLightNavigationBars(false);

        binding = ActivityVideosBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.videosContentContainer, (v, windowInsets) -> {
            Insets bars = windowInsets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout()
            );
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return windowInsets;
        });
        ViewCompat.requestApplyInsets(binding.getRoot());

        Band selectedBand = IntentCompat.getSerializableExtra(
                getIntent(),
                EXTRA_BAND,
                Band.class
        );
        if (selectedBand == null) {
            selectedBand = Band.SENSE_OF_SILENCE;
        }

        String title = selectedBand == Band.ZIGMUND_AFRAID
                ? getString(R.string.videos_title) + " - " + getString(R.string.band_zigmund_afraid)
                : getString(R.string.videos_title) + " - " + getString(R.string.band_sense_of_silence);

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
            getSupportActionBar().setTitle(title);
        }
        setTitle(title);
        binding.toolbar.setNavigationIcon(R.drawable.ic_arrow_back);
        binding.toolbar.setNavigationOnClickListener(v -> {
            if (customView != null) {
                onHideCustomView();
            } else {
                finish();
            }
        });

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (customView != null) {
                    onHideCustomView();
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });

        videoAdapter = new VideoAdapter(this);
        binding.recyclerViewVideos.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerViewVideos.setAdapter(videoAdapter);

        List<Video> videos = VideoCatalog.getVideosForBand(selectedBand);
        videoAdapter.setVideos(videos);
    }

    @Override
    protected void onStart() {
        super.onStart();
        playbackController.retainConnection(this);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (videoAdapter != null) {
            videoAdapter.resumeActivePlayback();
        }
    }

    @Override
    protected void onPause() {
        if (videoAdapter != null) {
            videoAdapter.pauseActivePlayback();
        }
        super.onPause();
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            if (customView != null) {
                onHideCustomView();
            } else {
                finish();
            }
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onPlayVideo(Video video) {
        if (playbackController.isPlaying()) {
            playbackController.pause();
        }
    }

    @Override
    public void onShowCustomView(View view, WebChromeClient.CustomViewCallback callback) {
        if (customView != null) {
            callback.onCustomViewHidden();
            return;
        }
        customView = view;
        customViewCallback = callback;

        binding.fullscreenVideoContainer.addView(
                view,
                new ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                )
        );
        binding.fullscreenVideoContainer.setVisibility(View.VISIBLE);
        binding.videosContentContainer.setVisibility(View.GONE);

        WindowInsetsControllerCompat controller =
                WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        controller.setSystemBarsBehavior(
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        );
        controller.hide(WindowInsetsCompat.Type.systemBars());
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE);
    }

    @Override
    public void onHideCustomView() {
        if (customView == null) {
            return;
        }
        binding.fullscreenVideoContainer.removeView(customView);
        binding.fullscreenVideoContainer.setVisibility(View.GONE);
        binding.videosContentContainer.setVisibility(View.VISIBLE);

        if (customViewCallback != null) {
            customViewCallback.onCustomViewHidden();
            customViewCallback = null;
        }
        customView = null;

        WindowInsetsControllerCompat controller =
                WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        controller.show(WindowInsetsCompat.Type.systemBars());
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED);
        ViewCompat.requestApplyInsets(binding.getRoot());
    }

    @Override
    protected void onStop() {
        if (customView != null) {
            onHideCustomView();
        }
        if (videoAdapter != null) {
            videoAdapter.stopActivePlayback();
        }
        playbackController.releaseConnection(this);
        super.onStop();
    }
}
