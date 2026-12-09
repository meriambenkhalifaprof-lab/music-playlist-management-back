package com.backend.playlistApp.infra.web.playlist.dto;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record AddMusicRequest(@NotNull UUID musicId) {
}
