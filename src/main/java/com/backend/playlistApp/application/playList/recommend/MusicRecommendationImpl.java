package com.backend.playlistApp.application.playList.recommend;

import com.backend.playlistApp.application.music.MusicService;
import com.backend.playlistApp.application.playList.service.PlayListService;
import com.backend.playlistApp.domain.music.Music;
import com.backend.playlistApp.domain.playlist.PlayList;
import com.backend.playlistApp.domain.playlist.PlayListId;
import com.backend.playlistApp.domain.playlist.recommendation.RecommendationStrategy;

import java.util.List;

public class MusicRecommendationImpl implements MusicRecommendation {
    private final PlayListService playListService;
    private final MusicService musicService;
    private final RecommendationStrategy playlistRecommendation;

    public MusicRecommendationImpl(
            PlayListService playListService,
            MusicService musicService,
            RecommendationStrategy playlistRecommendation
    ) {
        this.playListService = playListService;
        this.musicService = musicService;
        this.playlistRecommendation = playlistRecommendation;
    }

    @Override
    public List<Music> executer(PlayListId id, int limite) {
        if (limite < 1) {
            throw new IllegalArgumentException("limit must be greater than 0");
        }
        PlayList playlist = playListService.getPlayList(id);
        if (playlist.listOfMusicId().isEmpty()) {
            return List.of();
        }

        List<Music> catalogue = musicService.listOfMusic();
        List<Music> selection = musicService.getMusicByIdsFromCatalog(playlist.listOfMusicId(), catalogue);
        return playlistRecommendation.recommend(selection, catalogue, limite);
    }


}
