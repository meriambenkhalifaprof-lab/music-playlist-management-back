package com.backend.playlistApp.infra.config;

import com.backend.playlistApp.application.music.MusicService;
import com.backend.playlistApp.application.music.MusicServiceImpl;
import com.backend.playlistApp.application.playList.export.ExportPlayList;
import com.backend.playlistApp.application.playList.export.ExportPlaylistImpl;
import com.backend.playlistApp.application.playList.play.PlayUseCase;
import com.backend.playlistApp.application.playList.play.PlayUseCaseImpl;
import com.backend.playlistApp.application.playList.recommend.MusicRecommendation;
import com.backend.playlistApp.application.playList.recommend.MusicRecommendationImpl;
import com.backend.playlistApp.application.playList.service.PlayListService;
import com.backend.playlistApp.application.playList.service.PlaylistServiceImpl;
import com.backend.playlistApp.application.playList.shuffle.ShufflePlayList;
import com.backend.playlistApp.application.playList.shuffle.ShufflePlaylistImpl;
import com.backend.playlistApp.domain.music.MusicRepository;
import com.backend.playlistApp.domain.playlist.PlayListRepository;
import com.backend.playlistApp.domain.playlist.player.Player;
import com.backend.playlistApp.domain.playlist.recommendation.PlaylistRecommendation;
import com.backend.playlistApp.domain.playlist.recommendation.RecommendationStrategy;
import com.backend.playlistApp.domain.playlist.shuffle.ShufflePlaylist;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class InfraBeanConfig {

    @Bean
    public MusicService musicService(MusicRepository repository) {
        return new MusicServiceImpl(repository);
    }

    @Bean
    public PlayListService playListService(PlayListRepository playlists, MusicRepository musics) {
        return new PlaylistServiceImpl(playlists, musics);
    }

    @Bean
    public ShufflePlaylist shufflePlaylist() {
        return new ShufflePlaylist();
    }

    @Bean
    public PlaylistRecommendation playlistRecommendation() {
        return new PlaylistRecommendation();
    }

    @Bean
    public Player player() {
        return new Player();
    }

    @Bean
    public ShufflePlayList shufflePlayList(PlayListRepository playlists, MusicRepository musics,
                                          ShufflePlaylist shuffle) {
        return new ShufflePlaylistImpl(playlists, musics, shuffle);
    }

    @Bean
    public MusicRecommendation musicRecommendation(PlayListService playlists, MusicService musics,
                                                   RecommendationStrategy recommendation) {
        return new MusicRecommendationImpl(playlists, musics, recommendation);
    }

    @Bean
    public ExportPlayList exportPlayList(PlayListService playlists, MusicService musics) {
        return new ExportPlaylistImpl(playlists, musics);
    }

    @Bean
    public PlayUseCase playUseCase(PlayListService playlists, Player player) {
        return new PlayUseCaseImpl(playlists, player);
    }


}
