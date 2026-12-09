package com.backend.playlistApp.infra.transaction;

import com.backend.playlistApp.application.playList.export.dto.PlayListExportResult;
import com.backend.playlistApp.domain.music.Music;
import com.backend.playlistApp.domain.music.MusicId;
import com.backend.playlistApp.domain.playlist.PlayList;
import com.backend.playlistApp.domain.playlist.PlayListId;
import com.backend.playlistApp.domain.playlist.player.PlayerState;
import com.backend.playlistApp.domain.playlist.shuffle.ShuffleMode;

import java.util.List;

public interface PlayListTransactional {
     List<Music> listMusics() ;

     PlayList get(PlayListId id) ;

     List<PlayList> getAll() ;

     PlayList create(String name, String description) ;

    PlayList updateMetadata(PlayListId id, String name, String description) ;

    PlayList addMusic(PlayListId id, MusicId musicId) ;

    PlayList removeMusic(PlayListId id, MusicId musicId) ;


     PlayList reorder(PlayListId id, List<MusicId> musicIds) ;

     void delete(PlayListId id) ;


     List<Music> shuffle(PlayListId id, ShuffleMode mode) ;

     List<Music> recommend(PlayListId id, int limit) ;

      PlayListExportResult export(PlayListId id) ;
      PlayerState play(PlayListId id) ;
}
