package com.backend.playlistApp.infra.persistence.music;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface MusicJpaRepository extends JpaRepository<MusicEntity, UUID> {
}
