package com.backend.playlistApp.domain.playlist.player;

import com.backend.playlistApp.domain.music.MusicId;
import com.backend.playlistApp.domain.playlist.PlayListId;

import java.util.List;
import java.util.Objects;
public class Player {

    private List<MusicId> MusicToPlay = List.of();
    private int position = -1;
    private PlayerState playerState = new PlayerState(null, null, PlayerStatus.STOPPED);

    public synchronized PlayerState play(PlayListId playlistId, List<MusicId> musicIds) {
        Objects.requireNonNull(playlistId);
        List<MusicId> newMusicId = List.copyOf(musicIds);
        if (newMusicId.isEmpty()) {
            throw new IllegalStateException("this playlist is empty");
        }

        MusicToPlay = newMusicId;
        position = 0;
        playerState = new PlayerState(playlistId, MusicToPlay.get(position), PlayerStatus.IN_PROGRESS);
        return playerState;
    }

    public synchronized PlayerState pause() {
        if (playerState.status() == PlayerStatus.IN_PROGRESS) {
            playerState = new PlayerState(playerState.playlistId(), playerState.currentMusic(), PlayerStatus.PAUSED);
        }
        return playerState;
    }

    public synchronized PlayerState resume() {
        if (playerState.status() == PlayerStatus.PAUSED) {
            playerState = new PlayerState(playerState.playlistId(), playerState.currentMusic(), PlayerStatus.IN_PROGRESS);
        }
        return playerState;
    }

    public synchronized PlayerState next() {
        if (playerState.status() == PlayerStatus.STOPPED) {
            return playerState;
        }

        position++;
        if (position == MusicToPlay.size()) {
            return stop();
        } else {
            playerState = new PlayerState(playerState.playlistId(), MusicToPlay.get(position), playerState.status());
        }
        return playerState;
    }

    public synchronized PlayerState playerState() {
        return playerState;
    }

    public synchronized PlayerState stop() {
        MusicToPlay = List.of();
        position = -1;
        playerState = new PlayerState(null, null, PlayerStatus.STOPPED);
        return playerState;
    }
}
