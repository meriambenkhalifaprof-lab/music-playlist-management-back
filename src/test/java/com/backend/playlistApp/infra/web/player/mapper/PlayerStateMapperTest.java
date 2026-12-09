package com.backend.playlistApp.infra.web.player.mapper;

import com.backend.playlistApp.domain.music.Music;
import com.backend.playlistApp.domain.playlist.PlayList;
import com.backend.playlistApp.domain.playlist.player.PlayerState;
import com.backend.playlistApp.domain.playlist.player.PlayerStatus;
import com.backend.playlistApp.infra.web.player.dto.PlayerStateResponse;
import org.junit.jupiter.api.Test;

import static com.backend.playlistApp.support.Fixtures.morceau;
import static com.backend.playlistApp.support.Fixtures.playlist;
import static org.assertj.core.api.Assertions.assertThat;

class PlayerStateMapperTest {

    private final PlayerStateMapper mapper = new PlayerStateMapper();

    @Test
    void mapsPlayingStateWithPlaylistAndMusicIds() {
        Music music = morceau("Title", "Artist", "Rock");
        PlayList playlist = playlist(music);
        PlayerState state = new PlayerState(
                playlist.id(), music.id(), PlayerStatus.IN_PROGRESS);

        PlayerStateResponse response = mapper.toResponse(state);

        assertThat(response).isEqualTo(new PlayerStateResponse(
                playlist.id().value(), music.id().value(), "IN_PROGRESS"));
    }

    @Test
    void mapsStoppedStateWithNullIds() {
        PlayerState state = new PlayerState(null, null, PlayerStatus.STOPPED);

        PlayerStateResponse response = mapper.toResponse(state);

        assertThat(response).isEqualTo(new PlayerStateResponse(null, null, "STOPPED"));
    }
}
