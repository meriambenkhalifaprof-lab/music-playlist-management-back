package com.backend.playlistApp.application.playList.shuffle;

import com.backend.playlistApp.application.exception.RessourceNotFoundException;
import com.backend.playlistApp.domain.music.Music;
import com.backend.playlistApp.domain.music.MusicId;
import com.backend.playlistApp.domain.music.MusicRepository;
import com.backend.playlistApp.domain.playlist.PlayList;
import com.backend.playlistApp.domain.playlist.PlayListId;
import com.backend.playlistApp.domain.playlist.PlayListRepository;
import com.backend.playlistApp.domain.playlist.shuffle.ShuffleMode;
import com.backend.playlistApp.domain.playlist.shuffle.ShufflePlaylist;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public class ShufflePlaylistImpl implements ShufflePlayList {

    private final PlayListRepository playListRepository;
    private final MusicRepository musicRepository;

    private final ShufflePlaylist shufflePlayList;
    public ShufflePlaylistImpl(PlayListRepository playListRepository, MusicRepository musicRepository, ShufflePlaylist shufflePlayList
    ) {
        this.playListRepository = playListRepository;
        this.musicRepository = musicRepository;
        this.shufflePlayList = shufflePlayList;
    }
    @Override
    public List<Music> executer(PlayListId id, ShuffleMode mode) {
        if (mode == null) {
            throw new IllegalArgumentException("Shuffle mode is required");
        }
        PlayList playlist = playListRepository.findById(id)
                .orElseThrow(() -> new RessourceNotFoundException(
                        "Playlist introuvable : " + id
                ));

        if (playlist.listOfMusicId().isEmpty()) {
            return List.of();
        }


        Map<MusicId, Music> morceauxParId = musicRepository.getListOfMusic().stream()
                .collect(Collectors.toMap(Music::id, Function.identity()));

        List<Music> selection = playlist.listOfMusicId().stream()
                .map(morceauId -> {
                    Music music = morceauxParId.get(morceauId);
                    if (music == null) {
                        throw new RessourceNotFoundException(
                                "Morceau introuvable : " + morceauId
                        );
                    }
                    return music;
                })
                .toList();

        return shufflePlayList.ApplyShuffle(selection, mode);
    }
}
