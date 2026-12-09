package com.backend.playlistApp.infra.persistence.music;

import com.backend.playlistApp.domain.music.Music;
import com.backend.playlistApp.domain.music.MusicId;
import org.springframework.stereotype.Component;

import java.net.URI;

@Component
public class MusicEntityMapper {

    public Music toDomain(MusicEntity entity) {
        return new Music(
                new MusicId(entity.getId()),
                entity.getTitle(),
                entity.getArtist(),
                entity.getGenre(),
                entity.getAudioUrl() == null ? null : URI.create(entity.getAudioUrl())
        );
    }

    public MusicEntity toEntity(Music music) {
        return new MusicEntity(
                music.id().value(),
                music.title(),
                music.artist(),
                music.genre(),
                music.audioUrl().toString()
        );
    }
}
