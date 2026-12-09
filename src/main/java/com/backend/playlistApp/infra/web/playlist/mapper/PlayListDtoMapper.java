package com.backend.playlistApp.infra.web.playlist.mapper;

import com.backend.playlistApp.domain.music.MusicId;
import com.backend.playlistApp.domain.playlist.PlayList;
import com.backend.playlistApp.domain.playlist.shuffle.ShuffleMode;
import com.backend.playlistApp.infra.web.playlist.dto.PlayListResponse;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Component
public class PlayListDtoMapper {

    public PlayListResponse toResponse(PlayList playList) {
        return new PlayListResponse(
                playList.id().value(),
                playList.name(),
                playList.description(),
                playList.listOfMusicId().stream().map(MusicId::value).toList()
        );
    }

    public List<PlayListResponse> toResponses(List<PlayList> playLists) {
        return playLists.stream().map(this::toResponse).toList();
    }

    public List<MusicId> toMusicIds(List<UUID> ids) {
        return ids.stream().map(MusicId::new).toList();
    }

    public ShuffleMode toShuffleMode(String mode) {
        if (mode == null || mode.isBlank()) {
            throw new IllegalArgumentException("Shuffle mode is required");
        }
        return switch (mode.strip().toLowerCase(Locale.ROOT)) {
            case "random" -> ShuffleMode.RANDOM;
            case "smart" -> ShuffleMode.SMART;
            default -> throw new IllegalArgumentException("Unknown shuffle mode: " + mode);
        };
    }
}
