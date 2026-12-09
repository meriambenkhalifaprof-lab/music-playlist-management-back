package com.backend.playlistApp.application.playList.service;

import com.backend.playlistApp.domain.music.MusicId;
import com.backend.playlistApp.domain.playlist.PlayList;
import com.backend.playlistApp.domain.playlist.PlayListId;

import java.util.List;

public interface PlayListService {
    PlayList createPlayList(String name, String description);

    PlayList getPlayList(PlayListId id);

    List<PlayList> getAllPlayLists();

    PlayList updateMetadata(
            PlayListId id, String name, String description
    );

    PlayList addTrack(PlayListId id, MusicId musicId);

    PlayList removeTrack(PlayListId id, MusicId musicId);

    PlayList reorderTracks(PlayListId id, List<MusicId> newOrder);

    void deletePlayList(PlayListId id);


}
