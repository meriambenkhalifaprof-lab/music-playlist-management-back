package com.backend.playlistApp.application.music;

import com.backend.playlistApp.domain.music.Music;
import com.backend.playlistApp.domain.music.MusicId;

import java.util.List;

public interface MusicService {
    List<Music> listOfMusic();
    List<Music> getMusicByIdsFromCatalog(List<MusicId> ids, List<Music> catalog);
}
