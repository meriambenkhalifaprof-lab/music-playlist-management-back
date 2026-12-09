package com.backend.playlistApp.infra.web.playlist.mapper;

import com.backend.playlistApp.application.playList.export.dto.PlayListExportResult;
import com.backend.playlistApp.domain.music.Music;
import com.backend.playlistApp.infra.web.music.mapper.MusicDtoMapper;
import com.backend.playlistApp.infra.web.playlist.dto.PlayListExportResponse;
import org.springframework.stereotype.Component;

@Component
public class PlayListExportMapper {

    private final MusicDtoMapper musicDtoMapper;

    public PlayListExportMapper(MusicDtoMapper musicDtoMapper) {
        this.musicDtoMapper = musicDtoMapper;
    }

    public PlayListExportResponse toJson(PlayListExportResult export) {
        return new PlayListExportResponse(
                export.nom(),
                export.description(),
                musicDtoMapper.toResponses(export.music())
        );
    }

    public String toM3u(PlayListExportResult export) {
        StringBuilder file = new StringBuilder("#EXTM3U\n");
        for (Music music : export.music()) {
            file.append("#EXTINF:-1,")
                    .append(singleLine(music.artist() + " - " + music.title())).append('\n')
                    .append(music.audioUrl().toASCIIString()).append('\n');
        }
        return file.toString();
    }

    private static String singleLine(String value) {
        return value.replace('\r', ' ').replace('\n', ' ');
    }
}
