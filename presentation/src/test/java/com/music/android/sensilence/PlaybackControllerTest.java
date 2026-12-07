package com.music.android.sensilence;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.music.android.sensilence.player.PlaybackController;

import org.junit.Test;

import io.github.turskyi.domain.entities.pojo.Song;

public class PlaybackControllerTest {

    @Test
    public void isSameSong_matchesByAudioLink() {
        Song first = new Song("Band", "Album", "Song A", 1, "img", "https://example.com/a.mp3");
        Song second = new Song("Band", "Album", "Song A (copy)", 1, "img", "https://example.com/a.mp3");

        assertTrue(PlaybackController.isSameSong(first, second));
    }

    @Test
    public void isSameSong_returnsFalseForDifferentAudioLinks() {
        Song first = new Song("Band", "Album", "Song A", 1, "img", "https://example.com/a.mp3");
        Song second = new Song("Band", "Album", "Song B", 1, "img", "https://example.com/b.mp3");

        assertFalse(PlaybackController.isSameSong(first, second));
    }

    @Test
    public void isSameSong_handlesNullsSafely() {
        Song song = new Song("Band", "Album", "Song A", 1, "img", "https://example.com/a.mp3");

        assertTrue(PlaybackController.isSameSong(null, null));
        assertFalse(PlaybackController.isSameSong(song, null));
        assertFalse(PlaybackController.isSameSong(null, song));
    }
}
