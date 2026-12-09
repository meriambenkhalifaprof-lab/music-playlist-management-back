package com.backend.playlistApp.infra.web.playlist.dto;

import com.backend.playlistApp.infra.web.music.dto.MusicResponse;
import com.backend.playlistApp.infra.web.player.dto.PlayerStateResponse;

import java.util.List;

public record CreateRecommendPlayResponse(
        PlayListResponse playlist, List<MusicResponse> recommendations, PlayerStateResponse player
) {
    public CreateRecommendPlayResponse {
        recommendations = List.copyOf(recommendations);
    }
}
