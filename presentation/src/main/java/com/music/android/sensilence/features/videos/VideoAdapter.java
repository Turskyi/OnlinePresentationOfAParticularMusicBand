package com.music.android.sensilence.features.videos;

import android.annotation.SuppressLint;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.net.Uri;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.CookieManager;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.music.android.sensilence.R;
import com.music.android.sensilence.databinding.ItemVideoBinding;

import java.util.ArrayList;
import java.util.List;

import io.github.turskyi.domain.entities.pojo.Video;

public class VideoAdapter extends RecyclerView.Adapter<VideoAdapter.VideoViewHolder> {

    private final List<Video> videos = new ArrayList<>();
    private final VideoCallback callback;
    @Nullable
    private VideoViewHolder activeViewHolder;
    public VideoAdapter(VideoCallback callback) {
        this.callback = callback;
    }

    static String buildEmbedHtml(@NonNull String embedUrl, @NonNull String title) {
        String encodedUrl = TextUtils.htmlEncode(embedUrl);
        String encodedTitle = TextUtils.htmlEncode(title);
        return "<!DOCTYPE html>"
                + "<html>"
                + "<head>"
                + "<meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no\">"
                + "<meta name=\"referrer\" content=\"strict-origin-when-cross-origin\">"
                + "<style>"
                + "html, body { margin: 0; padding: 0; width: 100%; height: 100%; background-color: #000000; overflow: hidden; }"
                + "iframe { position: absolute; top: 0; left: 0; width: 100%; height: 100%; border: 0; display: block; }"
                + "</style>"
                + "</head>"
                + "<body>"
                + "<iframe "
                + "src=\"" + encodedUrl + "\" "
                + "title=\"" + encodedTitle + "\" "
                + "referrerpolicy=\"strict-origin-when-cross-origin\" "
                + "allow=\"accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; fullscreen\">"
                + "</iframe>"
                + "</body>"
                + "</html>";
    }

    static boolean shouldBlockNavigation(@Nullable Uri uri, boolean isMainFrame) {
        if (uri == null) {
            return true;
        }
        String scheme = uri.getScheme();
        if ("intent".equalsIgnoreCase(scheme) || "vnd.youtube".equalsIgnoreCase(scheme)) {
            return true;
        }
        if (!isMainFrame) {
            return false;
        }
        if ("about".equalsIgnoreCase(scheme) && "blank".equalsIgnoreCase(uri.getSchemeSpecificPart())) {
            return false;
        }
        String host = uri.getHost();
        String path = uri.getPath();
        return !("https".equalsIgnoreCase(scheme)
                && host != null
                && (host.equalsIgnoreCase("www.youtube.com")
                || host.equalsIgnoreCase("youtube.com")
                || host.equalsIgnoreCase("www.youtube-nocookie.com"))
                && path != null
                && path.startsWith("/embed/"));
    }

    @SuppressLint("NotifyDataSetChanged")
    public void setVideos(List<Video> newVideos) {
        stopActivePlayback();
        videos.clear();
        if (newVideos != null) {
            videos.addAll(newVideos);
        }
        notifyDataSetChanged();
    }

    public void pauseActivePlayback() {
        if (activeViewHolder != null) {
            activeViewHolder.pauseVideo();
        }
    }

    public void resumeActivePlayback() {
        if (activeViewHolder != null) {
            activeViewHolder.resumeVideo();
        }
    }

    public void stopActivePlayback() {
        if (activeViewHolder != null) {
            activeViewHolder.stopVideo();
            activeViewHolder = null;
        }
    }

    @NonNull
    @Override
    public VideoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemVideoBinding binding = ItemVideoBinding.inflate(
                LayoutInflater.from(parent.getContext()),
                parent,
                false
        );
        return new VideoViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull VideoViewHolder holder, int position) {
        holder.bind(videos.get(position));
    }

    @Override
    public void onViewRecycled(@NonNull VideoViewHolder holder) {
        holder.stopVideo();
        super.onViewRecycled(holder);
    }

    @Override
    public int getItemCount() {
        return videos.size();
    }

    public interface VideoCallback {
        void onPlayVideo(Video video);

        void onShowCustomView(View view, WebChromeClient.CustomViewCallback callback);

        void onHideCustomView();
    }

    class VideoViewHolder extends RecyclerView.ViewHolder {
        private final ItemVideoBinding binding;
        @Nullable
        private Video video;
        private boolean isWebViewConfigured = false;

        VideoViewHolder(@NonNull ItemVideoBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Video video) {
            if (activeViewHolder == this) {
                stopVideo();
            }
            this.video = video;
            binding.tvVideoTitle.setText(video.getTitle());

            Glide.with(binding.ivThumbnail)
                    .load(video.getThumbnailUrl())
                    .centerCrop()
                    .placeholder(R.drawable.ic_logo)
                    .into(binding.ivThumbnail);

            binding.ivThumbnail.setVisibility(View.VISIBLE);
            binding.thumbnailOverlay.setVisibility(View.VISIBLE);
            binding.btnPlayVideo.setVisibility(View.VISIBLE);
            binding.webViewPlayer.setVisibility(View.GONE);

            View.OnClickListener playListener = v -> startVideo();
            binding.btnPlayVideo.setOnClickListener(playListener);
            binding.ivThumbnail.setOnClickListener(playListener);
        }

        @SuppressLint("SetJavaScriptEnabled")
        private void configureWebView(@NonNull WebView webView) {
            if (isWebViewConfigured) {
                return;
            }
            isWebViewConfigured = true;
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
                    return shouldBlockNavigation(request.getUrl(), request.isForMainFrame());
                }
            });

            webView.setWebChromeClient(new WebChromeClient() {
                @Override
                public void onShowCustomView(View view, CustomViewCallback customViewCallback) {
                    callback.onShowCustomView(view, customViewCallback);
                }

                @Override
                public void onHideCustomView() {
                    callback.onHideCustomView();
                }

                @NonNull
                @Override
                public Bitmap getDefaultVideoPoster() {
                    Bitmap bitmap = Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888);
                    bitmap.eraseColor(Color.BLACK);
                    return bitmap;
                }
            });
        }

        private void startVideo() {
            if (video == null) {
                return;
            }
            if (activeViewHolder != null && activeViewHolder != this) {
                activeViewHolder.stopVideo();
            }
            activeViewHolder = this;

            callback.onPlayVideo(video);

            binding.ivThumbnail.setVisibility(View.GONE);
            binding.thumbnailOverlay.setVisibility(View.GONE);
            binding.btnPlayVideo.setVisibility(View.GONE);
            binding.webViewPlayer.setVisibility(View.VISIBLE);

            WebView webView = binding.webViewPlayer;
            configureWebView(webView);
            webView.onResume();

            String origin = "https://" + webView.getContext().getPackageName();
            String html = buildEmbedHtml(video.getEmbedUrl(origin), video.getTitle());
            webView.loadDataWithBaseURL(origin, html, "text/html", "UTF-8", null);
        }

        void pauseVideo() {
            binding.webViewPlayer.onPause();
        }

        void resumeVideo() {
            binding.webViewPlayer.onResume();
        }

        void stopVideo() {
            if (activeViewHolder == this) {
                activeViewHolder = null;
            }
            binding.webViewPlayer.stopLoading();
            binding.webViewPlayer.loadUrl("about:blank");
            binding.webViewPlayer.onPause();
            binding.webViewPlayer.setVisibility(View.GONE);
            binding.ivThumbnail.setVisibility(View.VISIBLE);
            binding.thumbnailOverlay.setVisibility(View.VISIBLE);
            binding.btnPlayVideo.setVisibility(View.VISIBLE);
        }
    }
}
