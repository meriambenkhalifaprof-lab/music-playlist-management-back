package com.backend.playlistApp.infra.persistence.playlist;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "playlist")
public class PlayListEntity {

    @Id
    private UUID id;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "description", columnDefinition = "text")
    private String description;

    @ElementCollection
    @CollectionTable(name = "playlist_morceau", joinColumns = @JoinColumn(name = "playlist_id"))
    @OrderColumn(name = "position", nullable = false)
    @Column(name = "morceau_id", nullable = false)
    private List<UUID> musicIds = new ArrayList<>();

    protected PlayListEntity() {
    }

    public PlayListEntity(UUID id) {
        this.id = id;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<UUID> getMusicIds() {
        return List.copyOf(musicIds);
    }

    // Mutates the managed collection in place so Hibernate keeps tracking it.
    public void replaceMusicIds(List<UUID> newMusicIds) {
        musicIds.clear();
        musicIds.addAll(newMusicIds);
    }
}
