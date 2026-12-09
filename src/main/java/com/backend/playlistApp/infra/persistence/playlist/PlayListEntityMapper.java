package com.backend.playlistApp.infra.persistence.playlist;

import com.backend.playlistApp.domain.music.MusicId;
import com.backend.playlistApp.domain.playlist.PlayList;
import com.backend.playlistApp.domain.playlist.PlayListId;
import org.springframework.stereotype.Component;

@Component
public class PlayListEntityMapper {

    public PlayList toDomain(PlayListEntity entity) {
        return PlayList.createPlayList(
                new PlayListId(entity.getId()),
                entity.getName(),
                entity.getDescription(),
                entity.getMusicIds().stream().map(MusicId::new).toList()
        );
    }

    public PlayListEntity toEntity(PlayList playList) {
        PlayListEntity entity = new PlayListEntity(playList.id().value());
        updateEntity(playList, entity);
        return entity;
    }

    public void updateEntity(PlayList playList, PlayListEntity target) {
        target.setName(playList.name());
        target.setDescription(playList.description());
        target.replaceMusicIds(playList.listOfMusicId().stream().map(MusicId::value).toList());
    }
}
