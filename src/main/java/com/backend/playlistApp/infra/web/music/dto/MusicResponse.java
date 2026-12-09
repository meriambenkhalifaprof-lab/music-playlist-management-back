package com.backend.playlistApp.infra.web.music.dto;

import java.util.UUID;

public record MusicResponse(UUID id, String title, String artist, String genre, String audioUrl) {
}
