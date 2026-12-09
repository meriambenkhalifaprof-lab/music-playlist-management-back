package com.backend.playlistApp.domain.playlist;

import java.util.Objects;
import java.util.UUID;

public record PlayListId(UUID value) {
    public PlayListId {
        Objects.requireNonNull(value, "id is required !");
    }

    public static PlayListId newPlayListId(UUID value) {
        return new PlayListId(value);
    }
}
