package com.backend.playlistApp.domain.playlist.player;

import com.backend.playlistApp.domain.music.MusicId;
import com.backend.playlistApp.domain.playlist.PlayListId;

public record PlayerState(PlayListId playlistId, MusicId currentMusic, PlayerStatus status) {
}
