package com.backend.playlistApp.domain.playlist.recommendation;

import com.backend.playlistApp.domain.music.Music;

import java.util.List;

public interface RecommendationStrategy {
     List<Music> recommend(List<Music> musicSelection, List<Music> catalog, int limit);

}
