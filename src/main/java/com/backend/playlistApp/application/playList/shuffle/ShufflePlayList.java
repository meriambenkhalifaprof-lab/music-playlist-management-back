package com.backend.playlistApp.application.playList.shuffle;

import com.backend.playlistApp.domain.music.Music;
import com.backend.playlistApp.domain.playlist.PlayListId;
import com.backend.playlistApp.domain.playlist.shuffle.ShuffleMode;

import java.util.List;

public interface ShufflePlayList {
    List<Music> executer(PlayListId id, ShuffleMode mode);
}
