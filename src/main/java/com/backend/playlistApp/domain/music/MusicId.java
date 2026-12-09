package com.backend.playlistApp.domain.music;

import java.util.Objects;
import java.util.UUID;

public record MusicId(UUID value){
    public MusicId {
        Objects.requireNonNull(value, "id is required !");
    }
    public static MusicId newMusicId(UUID value) {
        return new MusicId(value);
    }
}
