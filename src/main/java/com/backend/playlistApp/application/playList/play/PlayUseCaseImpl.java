package com.backend.playlistApp.application.playList.play;

import com.backend.playlistApp.application.playList.service.PlayListService;
import com.backend.playlistApp.domain.playlist.PlayList;
import com.backend.playlistApp.domain.playlist.PlayListId;
import com.backend.playlistApp.domain.playlist.player.Player;
import com.backend.playlistApp.domain.playlist.player.PlayerState;

public class PlayUseCaseImpl implements PlayUseCase {

    private final PlayListService playListService;
    private final Player player;

    public PlayUseCaseImpl(PlayListService playListService, Player player) {
        this.playListService = playListService;
        this.player = player;
    }

    public PlayerState executer(PlayListId id) {
        PlayList playlist = playListService.getPlayList(id);
        return player.play(playlist.id(), playlist.listOfMusicId());
    }
}
