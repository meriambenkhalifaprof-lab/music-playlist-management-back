package com.backend.playlistApp.infra.persistence.playlist;

import com.backend.playlistApp.domain.playlist.PlayList;
import com.backend.playlistApp.domain.playlist.PlayListId;
import com.backend.playlistApp.domain.playlist.PlayListRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
@Transactional
public class PlayListRepositoryAdapter implements PlayListRepository {

    private final PlayListJpaRepository playListJpaRepository;
    private final PlayListEntityMapper playListEntityMapper;

    public PlayListRepositoryAdapter(PlayListJpaRepository playListJpaRepository,
                                     PlayListEntityMapper playListEntityMapper) {
        this.playListJpaRepository = playListJpaRepository;
        this.playListEntityMapper = playListEntityMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<PlayList> findById(PlayListId id) {
        return playListJpaRepository.findById(id.value()).map(playListEntityMapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PlayList> getAllPlayLists() {
        return playListJpaRepository.findAll().stream()
                .map(playListEntityMapper::toDomain)
                .toList();
    }

    @Override
    public void savePlayList(PlayList playList) {
        PlayListEntity entity = playListJpaRepository.findById(playList.id().value())
                .orElseGet(() -> new PlayListEntity(playList.id().value()));
        playListEntityMapper.updateEntity(playList, entity);
        playListJpaRepository.save(entity);
    }

    @Override
    public void deletePlayList(PlayListId id) {
        playListJpaRepository.deleteById(id.value());
    }
}
