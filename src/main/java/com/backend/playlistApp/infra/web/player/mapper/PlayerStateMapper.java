package com.backend.playlistApp.infra.web.player.mapper;

import com.backend.playlistApp.domain.playlist.player.PlayerState;
import com.backend.playlistApp.infra.web.player.dto.PlayerStateResponse;
import org.springframework.stereotype.Component;

@Component
public class PlayerStateMapper {

    public PlayerStateResponse toResponse(PlayerState state) {
        return new PlayerStateResponse(
                state.playlistId() == null ? null : state.playlistId().value(),
                state.currentMusic() == null ? null : state.currentMusic().value(),
                state.status().name());
    }
}
