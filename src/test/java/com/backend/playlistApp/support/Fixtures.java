package com.backend.playlistApp.support;

import com.backend.playlistApp.domain.music.Music;
import com.backend.playlistApp.domain.music.MusicId;
import com.backend.playlistApp.domain.playlist.PlayList;
import com.backend.playlistApp.domain.playlist.PlayListId;

import java.net.URI;
import java.util.Arrays;
import java.util.UUID;

public final class Fixtures {
    private Fixtures() {
    }

    public static Music morceau(String titre, String artiste, String genre) {
        return new Music(MusicId.newMusicId(UUID.randomUUID()), titre, artiste, genre,
                URI.create("https://example.com/audio.mp3"));
    }

    public static PlayList playlist(Music... music) {
        return PlayList.createPlayList(PlayListId.newPlayListId(UUID.randomUUID()), "Ma playlist",
                "Description", Arrays.stream(music).map(Music::id).toList());
    }
}
