package com.backend.playlistApp.domain.playlist.recommendation;
import com.backend.playlistApp.domain.music.Music;
import com.backend.playlistApp.domain.music.MusicId;

import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class PlaylistRecommendation implements RecommendationStrategy {

    @Override
    public List<Music> recommend(List<Music> musicSelection, List<Music> catalog, int limit) {
        if (limit < 1) {
            throw new IllegalArgumentException("limit must be greater than 0");
        }

        Set<MusicId> idsPresents = new HashSet<>();
        Map<String, Integer> scores = new HashMap<>();

        for (Music music : musicSelection) {
            idsPresents.add(music.id());
            scores.merge(genreNormalise(music), 1, Integer::sum);
        }

        return catalog.stream()
                .filter(music -> !idsPresents.contains(music.id()))
                .filter(music -> scores.containsKey(genreNormalise(music)))
                .sorted(Comparator
                        .<Music>comparingInt(music -> scores.get(genreNormalise(music)))
                        .reversed()
                        .thenComparing(Music::title)
                        .thenComparing(music -> music.id().value()))
                .limit(limit)
                .toList();
    }

    private String genreNormalise(Music music) {
        return music.genre().strip().toLowerCase();
    }
}
