package com.backend.playlistApp.infra.persistence.music;

import com.backend.playlistApp.domain.music.Music;
import com.backend.playlistApp.domain.music.MusicId;
import com.backend.playlistApp.domain.music.MusicRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
@Transactional(readOnly = true)
public class MusicRepositoryAdapter implements MusicRepository {

    private final MusicJpaRepository musicJpaRepository;
    private final MusicEntityMapper musicEntityMapper;

    public MusicRepositoryAdapter(MusicJpaRepository musicJpaRepository, MusicEntityMapper musicEntityMapper) {
        this.musicJpaRepository = musicJpaRepository;
        this.musicEntityMapper = musicEntityMapper;
    }

    @Override
    public boolean findById(MusicId id) {
        return musicJpaRepository.existsById(id.value());
    }

    @Override
    public List<Music> getListOfMusic() {
        return musicJpaRepository.findAll().stream()
                .map(musicEntityMapper::toDomain)
                .toList();
    }
}
