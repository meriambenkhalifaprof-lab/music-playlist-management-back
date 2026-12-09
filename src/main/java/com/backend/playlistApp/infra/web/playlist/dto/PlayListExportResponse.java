package com.backend.playlistApp.infra.web.playlist.dto;

import com.backend.playlistApp.infra.web.music.dto.MusicResponse;

import java.util.List;

public record PlayListExportResponse(
        String name,
        String description,
        List<MusicResponse> musics
) {
}
