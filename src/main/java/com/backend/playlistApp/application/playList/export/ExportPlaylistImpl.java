package com.backend.playlistApp.application.playList.export;
import com.backend.playlistApp.application.music.MusicService;
import com.backend.playlistApp.application.playList.service.PlayListService;
import com.backend.playlistApp.application.playList.export.dto.PlayListExportResult;
import com.backend.playlistApp.domain.music.Music;
import com.backend.playlistApp.domain.playlist.PlayList;
import com.backend.playlistApp.domain.playlist.PlayListId;

import java.util.List;

public class ExportPlaylistImpl implements ExportPlayList {

    private final PlayListService playListService;
    private final MusicService musicService;

    public ExportPlaylistImpl(PlayListService playListService, MusicService musicService) {
        this.playListService = playListService;
        this.musicService = musicService;
    }
    @Override
    public PlayListExportResult executer(PlayListId id) {
        PlayList playlist = playListService.getPlayList(id);
        List<Music> selection = playlist.listOfMusicId().isEmpty()
                ? List.of()
                : musicService.getMusicByIdsFromCatalog(
                playlist.listOfMusicId(), musicService.listOfMusic()
        );

        return new PlayListExportResult(playlist.name(), playlist.description(), selection);
    }
}
