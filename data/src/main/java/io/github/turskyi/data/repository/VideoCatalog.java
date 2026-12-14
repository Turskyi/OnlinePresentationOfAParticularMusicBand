package io.github.turskyi.data.repository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import io.github.turskyi.domain.entities.enums.Band;
import io.github.turskyi.domain.entities.pojo.Video;

public class VideoCatalog {
    public static List<Video> getVideosForBand(Band band) {
        List<Video> videos = new ArrayList<>();
        if (band == Band.SENSE_OF_SILENCE) {
            videos.add(new Video(
                    "1",
                    "«Навесні» (video)",
                    Band.SENSE_OF_SILENCE,
                    "OFyjjMAcnEI"
            ));
            videos.add(new Video(
                    "2",
                    "«Зомбі» (video)",
                    Band.SENSE_OF_SILENCE,
                    "lJ2hAnzpEao"
            ));
            videos.add(new Video(
                    "3",
                    "«ゾンビ» (video)",
                    Band.SENSE_OF_SILENCE,
                    "jxNKNaM9rsA"
            ));
        } else if (band == Band.ZIGMUND_AFRAID) {
            videos.add(new Video(
                    "3",
                    "Pleasure was mine (video)",
                    Band.ZIGMUND_AFRAID,
                    "qP3EHMQeFYM"
            ));
        }
        return Collections.unmodifiableList(videos);
    }
}
