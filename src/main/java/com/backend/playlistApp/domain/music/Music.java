package com.backend.playlistApp.domain.music;

import java.net.URI;
import java.util.Objects;

public class Music {
    private final MusicId id;
    private final String title;
    private final String artist;
    private final String genre;
    private final URI audioUrl;

    public Music(MusicId id, String title, String artist, String genre, URI audioUrl) {
        this.id = Objects.requireNonNull(id, "id is required !");
        this.title = requiredText(title, "title is required !");
        this.artist = requiredText(artist, "artist is required !");
        this.genre = requiredText(genre, "genre is required !");
        this.audioUrl = Objects.requireNonNull(audioUrl, "audioUrl is required !");
    }

    public MusicId id() {
        return id;
    }

    public String title() {
        return title;
    }

    public String artist() {
        return artist;
    }

    public String genre() {
        return genre;
    }

    public URI audioUrl() {
        return audioUrl;
    }

    private static String requiredText(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
        }
        return value.trim();
    }
}
