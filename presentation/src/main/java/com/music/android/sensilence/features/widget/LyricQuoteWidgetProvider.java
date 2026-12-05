package com.music.android.sensilence.features.widget;

import static com.music.android.sensilence.features.senseofsilence.SenseOfSilenceActivity.EXTRA_AUTO_PLAY_AUDIO_LINK;
import static com.music.android.sensilence.features.senseofsilence.SenseOfSilenceActivity.EXTRA_OPEN_LYRICS;
import static com.music.android.sensilence.features.senseofsilence.SenseOfSilenceActivity.EXTRA_SHOULD_AUTO_PLAY;
import static com.music.android.sensilence.features.senseofsilence.SenseOfSilenceFragment.EXTRA_ALBUM;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Bundle;
import android.os.LocaleList;
import android.widget.RemoteViews;

import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.os.LocaleListCompat;

import com.music.android.sensilence.R;
import com.music.android.sensilence.features.senseofsilence.SenseOfSilenceActivity;

import java.security.SecureRandom;
import java.util.Random;

/**
 * A home-screen widget displaying a curated lyric excerpt with quick play and shuffle controls.
 */
public class LyricQuoteWidgetProvider extends AppWidgetProvider {
    public static final String ACTION_SHUFFLE_QUOTE =
            "com.music.android.sensilence.ACTION_SHUFFLE_LYRIC_QUOTE";
    private static final String PREFS_NAME = "lyric_quote_widget_prefs";
    private static final String KEY_QUOTE_INDEX_PREFIX = "quote_index_";
    private static final Random RANDOM = new SecureRandom();

    public static void refreshAll(Context context) {
        AppWidgetManager manager = AppWidgetManager.getInstance(context);
        int[] widgetIds = manager.getAppWidgetIds(
                new ComponentName(context, LyricQuoteWidgetProvider.class)
        );
        for (int appWidgetId : widgetIds) {
            int quoteIndex = getOrPickQuoteIndex(context, appWidgetId, false);
            manager.updateAppWidget(appWidgetId, createRemoteViews(context, appWidgetId, quoteIndex));
        }
    }

    private static int getOrPickQuoteIndex(
            Context context,
            int appWidgetId,
            boolean forceAdvance
    ) {
        SharedPreferences prefs = getPrefs(context);
        String key = KEY_QUOTE_INDEX_PREFIX + appWidgetId;
        int currentIndex = prefs.getInt(key, -1);
        if (!forceAdvance && currentIndex >= 0
                && currentIndex < LyricQuoteCatalog.getAllQuotes().size()) {
            return currentIndex;
        }
        int nextIndex = LyricQuoteCatalog.pickNextIndex(currentIndex, RANDOM);
        prefs.edit().putInt(key, nextIndex).apply();
        return nextIndex;
    }

    private static SharedPreferences getPrefs(Context context) {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    private static RemoteViews createRemoteViews(
            Context context,
            int appWidgetId,
            int quoteIndex
    ) {
        Context localizedContext = getLocalizedContext(context);
        LyricQuoteCatalog.LyricQuote quote = LyricQuoteCatalog.getQuote(quoteIndex);
        String audioLink = localizedContext.getString(quote.getAudioLinkResId()).trim();

        RemoteViews views = new RemoteViews(
                context.getPackageName(),
                R.layout.widget_lyric_quote
        );
        views.setTextViewText(R.id.widget_lyric_quote, quote.getQuote());
        views.setTextViewText(
                R.id.widget_lyric_song_title,
                localizedContext.getString(quote.getSongTitleResId())
        );
        views.setTextViewText(
                R.id.widget_lyric_album_title,
                localizedContext.getString(quote.getAlbumTitleResId())
        );

        PendingIntent playIntent = songDeepLinkPendingIntent(
                context,
                quote,
                audioLink,
                true,
                false,
                appWidgetId * 10 + 1
        );
        PendingIntent lyricsIntent = songDeepLinkPendingIntent(
                context,
                quote,
                audioLink,
                false,
                true,
                appWidgetId * 10 + 2
        );
        PendingIntent shuffleIntent = shufflePendingIntent(context, appWidgetId);

        views.setOnClickPendingIntent(R.id.widget_lyric_play_button, playIntent);
        views.setOnClickPendingIntent(R.id.widget_lyric_content, lyricsIntent);
        views.setOnClickPendingIntent(R.id.widget_lyric_meta, lyricsIntent);
        views.setOnClickPendingIntent(R.id.widget_lyric_shuffle_button, shuffleIntent);

        return views;
    }

    private static PendingIntent songDeepLinkPendingIntent(
            Context context,
            LyricQuoteCatalog.LyricQuote quote,
            String audioLink,
            boolean autoPlay,
            boolean openLyrics,
            int requestCode
    ) {
        Intent intent = new Intent(context, SenseOfSilenceActivity.class)
                .putExtra(EXTRA_ALBUM, quote.getAlbum())
                .putExtra(EXTRA_AUTO_PLAY_AUDIO_LINK, audioLink)
                .putExtra(EXTRA_OPEN_LYRICS, openLyrics)
                .putExtra(EXTRA_SHOULD_AUTO_PLAY, autoPlay)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        return PendingIntent.getActivity(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
    }

    private static PendingIntent shufflePendingIntent(Context context, int appWidgetId) {
        Intent intent = new Intent(context, LyricQuoteWidgetProvider.class)
                .setAction(ACTION_SHUFFLE_QUOTE)
                .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId);
        return PendingIntent.getBroadcast(
                context,
                appWidgetId * 10 + 3,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
    }

    private static Context getLocalizedContext(Context context) {
        LocaleListCompat locales = AppCompatDelegate.getApplicationLocales();
        if (locales.isEmpty()) {
            return context;
        }
        Configuration config = new Configuration(context.getResources().getConfiguration());
        config.setLocales((LocaleList) locales.unwrap());
        return context.createConfigurationContext(config);
    }

    @Override
    public void onUpdate(
            Context context,
            AppWidgetManager appWidgetManager,
            int[] appWidgetIds
    ) {
        for (int appWidgetId : appWidgetIds) {
            int quoteIndex = getOrPickQuoteIndex(context, appWidgetId, true);
            appWidgetManager.updateAppWidget(
                    appWidgetId,
                    createRemoteViews(context, appWidgetId, quoteIndex)
            );
        }
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        String action = intent.getAction();
        if (ACTION_SHUFFLE_QUOTE.equals(action)) {
            int appWidgetId = intent.getIntExtra(
                    AppWidgetManager.EXTRA_APPWIDGET_ID,
                    AppWidgetManager.INVALID_APPWIDGET_ID
            );
            if (appWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
                int quoteIndex = getOrPickQuoteIndex(context, appWidgetId, true);
                AppWidgetManager.getInstance(context).updateAppWidget(
                        appWidgetId,
                        createRemoteViews(context, appWidgetId, quoteIndex)
                );
            }
        } else if (Intent.ACTION_LOCALE_CHANGED.equals(action)) {
            refreshAll(context);
        }
    }

    @Override
    public void onAppWidgetOptionsChanged(
            Context context,
            AppWidgetManager appWidgetManager,
            int appWidgetId,
            Bundle newOptions
    ) {
        int quoteIndex = getOrPickQuoteIndex(context, appWidgetId, false);
        appWidgetManager.updateAppWidget(
                appWidgetId,
                createRemoteViews(context, appWidgetId, quoteIndex)
        );
    }

    @Override
    public void onDeleted(Context context, int[] appWidgetIds) {
        SharedPreferences.Editor editor = getPrefs(context).edit();
        for (int appWidgetId : appWidgetIds) {
            editor.remove(KEY_QUOTE_INDEX_PREFIX + appWidgetId);
        }
        editor.apply();
    }
}
