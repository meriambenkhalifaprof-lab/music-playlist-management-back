package com.backend.playlistApp.infra.persistence.music;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "music")
public class MusicEntity {

    @Id
    private UUID id;

    @Column(name = "titre", nullable = false)
    private String title;

    @Column(name = "artiste", nullable = false)
    private String artist;

    @Column(name = "genre", nullable = false)
    private String genre;

    @Column(name = "url_audio", length = 2048, nullable = false)
    private String audioUrl;

    protected MusicEntity() {
    }

    public MusicEntity(UUID id, String title, String artist, String genre, String audioUrl) {
        this.id = id;
        this.title = title;
        this.artist = artist;
        this.genre = genre;
        this.audioUrl = audioUrl;
    }

    public UUID getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getArtist() {
        return artist;
    }

    public String getGenre() {
        return genre;
    }

    public String getAudioUrl() {
        return audioUrl;
    }
}
