package com.backend.playlistApp.infra.web.playlist.dto;

import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.UUID;

public record ReorderMusicsRequest(@NotNull List<@NotNull UUID> musicIds) {
}
