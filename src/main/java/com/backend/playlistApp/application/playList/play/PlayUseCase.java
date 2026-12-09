package com.backend.playlistApp.application.playList.play;

import com.backend.playlistApp.domain.playlist.PlayListId;
import com.backend.playlistApp.domain.playlist.player.PlayerState;

public interface PlayUseCase {
    PlayerState executer(PlayListId id);
}
