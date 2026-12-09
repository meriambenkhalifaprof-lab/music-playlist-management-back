package com.backend.playlistApp.application.playList.service;

import com.backend.playlistApp.application.exception.RessourceNotFoundException;
import com.backend.playlistApp.domain.music.MusicId;
import com.backend.playlistApp.domain.music.MusicRepository;
import com.backend.playlistApp.domain.playlist.PlayList;
import com.backend.playlistApp.domain.playlist.PlayListId;
import com.backend.playlistApp.domain.playlist.PlayListRepository;

import java.util.List;
import java.util.UUID;

public class PlaylistServiceImpl implements PlayListService {
    private final PlayListRepository playListRepository;
    private final MusicRepository musicRepository;

    public PlaylistServiceImpl(PlayListRepository playListRepository, MusicRepository musicRepository) {
        this.playListRepository = playListRepository;
        this.musicRepository = musicRepository;
    }

    @Override
    public PlayList createPlayList(String nom, String description) {
        PlayList playlist = PlayList.createPlayList(PlayListId.newPlayListId(UUID.randomUUID()), nom, description, List.of());
        playListRepository.savePlayList(playlist);
        return playlist;
    }

    @Override
    public PlayList getPlayList(PlayListId id) {
        return loadPlayList(id);
    }

    @Override
    public List<PlayList> getAllPlayLists() {
        return playListRepository.getAllPlayLists();
    }

    @Override
    public PlayList updateMetadata(PlayListId id, String name, String description) {
        PlayList playlist = getPlayList(id);
        playlist.updatePlayListNameAndDescription(name, description);
        playListRepository.savePlayList(playlist);
        return playlist;
    }

    @Override
    public PlayList addTrack(PlayListId id, MusicId musicId) {
        PlayList playlist = loadPlayList(id);

        if (!musicRepository.findById(musicId)) {
            throw new RessourceNotFoundException(
                    "Morceau introuvable : " + musicId.value()
            );
        }

        playlist.addMusicToPlayList(musicId);
        playListRepository.savePlayList(playlist);
        return playlist;
    }

    @Override
    public PlayList removeTrack(PlayListId id, MusicId musicId) {
        PlayList playlist = loadPlayList(id);
        playlist.removeMusicFromPlayList(musicId);
        playListRepository.savePlayList(playlist);
        return playlist;
    }

    @Override
    public PlayList reorderTracks(PlayListId id, List<MusicId> newOrder) {
        PlayList playlist = loadPlayList(id);
        playlist.reorder(newOrder);
        playListRepository.savePlayList(playlist);
        return playlist;
    }

    @Override
    public void deletePlayList(PlayListId id) {
        loadPlayList(id);
        playListRepository.deletePlayList(id);
    }

    private PlayList loadPlayList(PlayListId id) {
        return playListRepository.findById(id).orElseThrow(() -> new RessourceNotFoundException(
                        "Playlist not found : " + id.value()
                ));
    }


}
