package com.backend.playlistApp.application.playList.recommend;

import com.backend.playlistApp.domain.music.Music;
import com.backend.playlistApp.domain.playlist.PlayListId;

import java.util.List;

public interface MusicRecommendation {
    List<Music> executer(PlayListId id, int limite);

}
