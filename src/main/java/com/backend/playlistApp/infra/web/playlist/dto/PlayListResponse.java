package com.backend.playlistApp.infra.web.playlist.dto;

import java.util.List;
import java.util.UUID;

public record PlayListResponse(
        UUID id,
        String name,
        String description,
        List<UUID> musicIds
) {
}
