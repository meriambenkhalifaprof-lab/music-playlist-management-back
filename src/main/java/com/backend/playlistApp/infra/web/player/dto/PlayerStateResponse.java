package com.backend.playlistApp.infra.web.player.dto;

import java.util.UUID;

public record PlayerStateResponse(UUID playlistId, UUID currentMusicId, String status) {
}
