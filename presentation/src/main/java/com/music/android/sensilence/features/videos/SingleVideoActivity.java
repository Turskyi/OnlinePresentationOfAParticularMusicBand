package com.music.android.sensilence.features.videos;

import android.annotation.SuppressLint;
import android.content.pm.ActivityInfo;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.CookieManager;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import com.music.android.sensilence.R;
import com.music.android.sensilence.databinding.ActivitySingleVideoBinding;
import com.music.android.sensilence.player.PlaybackController;

import javax.inject.Inject;

import dagger.hilt.android.AndroidEntryPoint;
import io.github.turskyi.domain.entities.enums.Band;
import io.github.turskyi.domain.entities.pojo.Video;

@AndroidEntryPoint
public class SingleVideoActivity extends AppCompatActivity {
    public static final String EXTRA_YOUTUBE_VIDEO_ID = "com.music.android.sensilence.EXTRA_YOUTUBE_VIDEO_ID";
    public static final String EXTRA_TITLE = "com.music.android.sensilence.EXTRA_TITLE";

    @Inject
    PlaybackController playbackController;

    private ActivitySingleVideoBinding binding;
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

        binding = ActivitySingleVideoBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.videoContentContainer, (v, windowInsets) -> {
            androidx.core.graphics.Insets bars = windowInsets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout()
            );
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return windowInsets;
        });
        ViewCompat.requestApplyInsets(binding.getRoot());

        String youtubeVideoId = getIntent().getStringExtra(EXTRA_YOUTUBE_VIDEO_ID);
        String title = getIntent().getStringExtra(EXTRA_TITLE);
        if (title == null) {
            title = getString(R.string.videos_title);
        }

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

        if (youtubeVideoId != null && !youtubeVideoId.isEmpty()) {
            playVideo(youtubeVideoId, title);
        } else {
            finish();
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
        playbackController.retainConnection(this);
    }

    @Override
    protected void onResume() {
        super.onResume();
        binding.webViewPlayer.onResume();
    }

    @Override
    protected void onPause() {
        binding.webViewPlayer.onPause();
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

    @SuppressLint("SetJavaScriptEnabled")
    private void playVideo(@NonNull String youtubeVideoId, @NonNull String title) {
        if (playbackController.isPlaying()) {
            playbackController.pause();
        }

        Video video = new Video("single", title, Band.SENSE_OF_SILENCE, youtubeVideoId);

        WebView webView = binding.webViewPlayer;
        webView.setBackgroundColor(Color.BLACK);

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setMediaPlaybackRequiresUserGesture(false);
        settings.setLoadsImagesAutomatically(true);
        settings.setJavaScriptCanOpenWindowsAutomatically(false);
        settings.setSupportMultipleWindows(false);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE);

        CookieManager cookieManager = CookieManager.getInstance();
        cookieManager.setAcceptCookie(true);
        cookieManager.setAcceptThirdPartyCookies(webView, true);

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(
                    WebView view,
                    WebResourceRequest request
            ) {
                return VideoAdapter.shouldBlockNavigation(request.getUrl(), request.isForMainFrame());
            }
        });

        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onShowCustomView(View view, CustomViewCallback customViewCallback) {
                SingleVideoActivity.this.onShowCustomView(view, customViewCallback);
            }

            @Override
            public void onHideCustomView() {
                SingleVideoActivity.this.onHideCustomView();
            }

            @NonNull
            @Override
            public Bitmap getDefaultVideoPoster() {
                Bitmap bitmap = Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888);
                bitmap.eraseColor(Color.BLACK);
                return bitmap;
            }
        });

        String origin = "https://" + webView.getContext().getPackageName();
        String html = VideoAdapter.buildEmbedHtml(video.getEmbedUrl(origin), video.getTitle());
        webView.loadDataWithBaseURL(origin, html, "text/html", "UTF-8", null);
    }

    private void onShowCustomView(View view, WebChromeClient.CustomViewCallback callback) {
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
        binding.videoContentContainer.setVisibility(View.GONE);

        WindowInsetsControllerCompat controller =
                WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        controller.setSystemBarsBehavior(
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        );
        controller.hide(WindowInsetsCompat.Type.systemBars());
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE);
    }

    private void onHideCustomView() {
        if (customView == null) {
            return;
        }
        binding.fullscreenVideoContainer.removeView(customView);
        binding.fullscreenVideoContainer.setVisibility(View.GONE);
        binding.videoContentContainer.setVisibility(View.VISIBLE);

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
        binding.webViewPlayer.stopLoading();
        binding.webViewPlayer.loadUrl("about:blank");
        playbackController.releaseConnection(this);
        super.onStop();
    }
}
