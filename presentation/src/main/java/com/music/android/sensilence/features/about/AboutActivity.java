package com.music.android.sensilence.features.about;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;

import androidx.appcompat.app.AppCompatActivity;
import androidx.browser.customtabs.CustomTabsIntent;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import com.music.android.sensilence.BuildConfig;
import com.music.android.sensilence.R;
import com.music.android.sensilence.databinding.ActivityAboutBinding;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class AboutActivity extends AppCompatActivity {
    private static final String TAG = "AboutActivity";
    private static final String URL_OFFICIAL_WEBSITE = "https://sensilence.com";
    private static final String URL_LYRICS_ARCHIVE = "https://vidchuttiatyshi.com";
    private static final String URL_YOUTUBE = "https://www.youtube.com/@sensilence";
    private static final String URL_INSTAGRAM = "https://www.instagram.com/sensilence/";
    private static final String URL_FACEBOOK = "https://www.facebook.com/sensilence";
    private static final String URL_APPLE_MUSIC = "https://music.apple.com/ca/artist/vidchuttya-tyshi/668763802";
    private static final String URL_BANDCAMP = "https://sensilence.bandcamp.com";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setBackgroundDrawableResource(android.R.color.black);
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);

        WindowInsetsControllerCompat insetsController =
                WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        insetsController.setAppearanceLightStatusBars(false);
        insetsController.setAppearanceLightNavigationBars(false);

        ActivityAboutBinding binding = ActivityAboutBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(
                binding.getRoot(),
                (v, windowInsets) -> {
                    Insets bars = windowInsets.getInsets(
                            WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout()
                    );
                    v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
                    return windowInsets;
                }
        );
        ViewCompat.requestApplyInsets(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
            getSupportActionBar().setTitle(R.string.about_band);
        }
        binding.toolbar.setNavigationIcon(R.drawable.ic_arrow_back);
        binding.toolbar.setNavigationOnClickListener(v -> finish());

        binding.tvAppVersion.setText(getString(R.string.about_app_version, BuildConfig.VERSION_NAME));

        binding.btnOfficialWebsite.setOnClickListener(v -> openUrl(URL_OFFICIAL_WEBSITE));
        binding.btnLyricsArchive.setOnClickListener(v -> openUrl(URL_LYRICS_ARCHIVE));
        binding.btnYoutube.setOnClickListener(v -> openUrl(URL_YOUTUBE));
        binding.btnInstagram.setOnClickListener(v -> openUrl(URL_INSTAGRAM));
        binding.btnFacebook.setOnClickListener(v -> openUrl(URL_FACEBOOK));
        binding.btnAppleMusic.setOnClickListener(v -> openUrl(URL_APPLE_MUSIC));
        binding.btnBandcamp.setOnClickListener(v -> openUrl(URL_BANDCAMP));
    }

    private void openUrl(String url) {
        try {
            CustomTabsIntent customTabsIntent = new CustomTabsIntent.Builder().build();
            customTabsIntent.launchUrl(this, Uri.parse(url));
        } catch (Exception e) {
            try {
                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                startActivity(intent);
            } catch (Exception ex) {
                Log.e(TAG, "Error opening URL: " + url, ex);
            }
        }
    }
}
