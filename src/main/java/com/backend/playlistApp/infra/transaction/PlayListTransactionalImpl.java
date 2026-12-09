package com.backend.playlistApp.infra.transaction;

import com.backend.playlistApp.application.music.MusicService;
import com.backend.playlistApp.application.playList.export.ExportPlayList;
import com.backend.playlistApp.application.playList.export.dto.PlayListExportResult;
import com.backend.playlistApp.application.playList.play.PlayUseCase;
import com.backend.playlistApp.application.playList.recommend.MusicRecommendation;
import com.backend.playlistApp.application.playList.service.PlayListService;
import com.backend.playlistApp.application.playList.shuffle.ShufflePlayList;
import com.backend.playlistApp.domain.music.Music;
import com.backend.playlistApp.domain.music.MusicId;
import com.backend.playlistApp.domain.playlist.PlayList;
import com.backend.playlistApp.domain.playlist.PlayListId;
import com.backend.playlistApp.domain.playlist.player.PlayerState;
import com.backend.playlistApp.domain.playlist.shuffle.ShuffleMode;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class PlayListTransactionalImpl implements PlayListTransactional {

    private final PlayListService playlists;
    private final MusicService musics;
    private final ShufflePlayList shuffle;
    private final MusicRecommendation recommendation;
    private final ExportPlayList export;
    private final PlayUseCase play;

    public PlayListTransactionalImpl(PlayListService playlists, MusicService musics,
                                     ShufflePlayList shuffle, MusicRecommendation recommendation,
                                     ExportPlayList export, PlayUseCase play) {
        this.playlists = playlists;
        this.musics = musics;
        this.shuffle = shuffle;
        this.recommendation = recommendation;
        this.export = export;
        this.play = play;
    }

    @Override
    public List<Music> listMusics() {
        return musics.listOfMusic();
    }

    @Override
    public PlayList get(PlayListId id) {
        return playlists.getPlayList(id);
    }
    @Override
    public List<PlayList> getAll() {
        return playlists.getAllPlayLists();
    }
    @Override
    @Transactional
    public PlayList create(String name, String description) {
        return playlists.createPlayList(name, description);
    }
    @Override
    @Transactional
    public PlayList updateMetadata(PlayListId id, String name, String description) {
        return playlists.updateMetadata(id, name, description);
    }

    @Override
    @Transactional
    public PlayList addMusic(PlayListId id, MusicId musicId) {
        return playlists.addTrack(id, musicId);
    }

    @Override
    @Transactional
    public PlayList removeMusic(PlayListId id, MusicId musicId) {
        return playlists.removeTrack(id, musicId);
    }

    @Override
    @Transactional
    public PlayList reorder(PlayListId id, List<MusicId> musicIds) {
        return playlists.reorderTracks(id, musicIds);
    }

    @Override
    @Transactional
    public void delete(PlayListId id) {
        playlists.deletePlayList(id);
    }

    @Override
    public List<Music> shuffle(PlayListId id, ShuffleMode mode) {
        return shuffle.executer(id, mode);
    }

    @Override
    public List<Music> recommend(PlayListId id, int limit) {
        return recommendation.executer(id, limit);
    }

    @Override
    public PlayListExportResult export(PlayListId id) {
        return export.executer(id);
    }

    @Override
    public PlayerState play(PlayListId id) {
        return play.executer(id);
    }
}
