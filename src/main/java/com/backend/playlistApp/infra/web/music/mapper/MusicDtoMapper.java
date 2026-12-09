package com.backend.playlistApp.infra.web.music.mapper;

import com.backend.playlistApp.domain.music.Music;
import com.backend.playlistApp.infra.web.music.dto.MusicResponse;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class MusicDtoMapper {

    public MusicResponse toResponse(Music music) {
        return new MusicResponse(music.id().value(), music.title(), music.artist(), music.genre(),
                music.audioUrl().toString());
    }

    public List<MusicResponse> toResponses(List<Music> musics) {
        return musics.stream().map(this::toResponse).toList();
    }
}
