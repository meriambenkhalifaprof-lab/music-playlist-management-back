package com.backend.playlistApp.infra.persistence.playlist;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface PlayListJpaRepository extends JpaRepository<PlayListEntity, UUID> {
}
