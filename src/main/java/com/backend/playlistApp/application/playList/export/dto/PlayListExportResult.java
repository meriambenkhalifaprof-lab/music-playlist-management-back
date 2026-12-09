package com.backend.playlistApp.application.playList.export.dto;

import com.backend.playlistApp.domain.music.Music;

import java.util.List;

public record PlayListExportResult(String nom, String description, List<Music> music) {
    public PlayListExportResult {
        music = List.copyOf(music);
    }
}
