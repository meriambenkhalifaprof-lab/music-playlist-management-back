package com.backend.playlistApp.application.music;
import com.backend.playlistApp.application.exception.RessourceNotFoundException;
import com.backend.playlistApp.domain.music.Music;
import com.backend.playlistApp.domain.music.MusicId;
import com.backend.playlistApp.domain.music.MusicRepository;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
public class MusicServiceImpl implements MusicService{
    private final MusicRepository musicRepository;

    public MusicServiceImpl(MusicRepository musicRepository) {
        this.musicRepository = musicRepository;
    }

    @Override
    public List<Music> listOfMusic(){
        return musicRepository.getListOfMusic();
    }
    @Override
    public  List<Music> getMusicByIdsFromCatalog(List<MusicId> ids, List<Music> catalog) {
        Map<MusicId, Music> MapOfMusicMusicId = catalog.stream()
                .collect(Collectors.toMap(Music::id, Function.identity()));

        return ids.stream()
                .map(id -> {
                    Music music = MapOfMusicMusicId.get(id);
                    if (music == null) {
                        throw new RessourceNotFoundException(" music not found : " + id);
                    }
                    return music;
                })
                .toList();
    }
}
