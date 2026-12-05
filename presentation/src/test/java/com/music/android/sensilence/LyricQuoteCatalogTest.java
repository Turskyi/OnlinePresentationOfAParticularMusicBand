package com.music.android.sensilence;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import com.music.android.sensilence.features.widget.LyricQuoteCatalog;

import org.junit.Test;

import java.util.List;
import java.util.Random;

import io.github.turskyi.domain.entities.enums.Album;

public class LyricQuoteCatalogTest {

    @Test
    public void catalogContainsValidQuotesOnly() {
        List<LyricQuoteCatalog.LyricQuote> quotes = LyricQuoteCatalog.getAllQuotes();
        assertFalse(quotes.isEmpty());

        for (LyricQuoteCatalog.LyricQuote quote : quotes) {
            assertNotNull(quote.getQuote());
            assertFalse(quote.getQuote().trim().isEmpty());
            assertNotNull(quote.getAlbum());
            assertNotEquals(Album.ZIGMUND_AFRAID, quote.getAlbum());
            assertTrue(quote.getAlbumTitleResId() != 0);
            assertTrue(quote.getSongTitleResId() != 0);
            assertTrue(quote.getAudioLinkResId() != 0);
        }
    }

    @Test
    public void pickNextIndexAvoidsRepeatingCurrentIndex() {
        Random fixedRandom = new Random(0L);
        int size = LyricQuoteCatalog.getAllQuotes().size();
        for (int currentIndex = 0; currentIndex < size; currentIndex++) {
            int nextIndex = LyricQuoteCatalog.pickNextIndex(currentIndex, fixedRandom);
            assertTrue(nextIndex >= 0 && nextIndex < size);
            assertNotEquals(currentIndex, nextIndex);
        }
    }
}
