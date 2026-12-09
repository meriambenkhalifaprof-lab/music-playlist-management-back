package com.backend.playlistApp.domain.playlist;

import com.backend.playlistApp.domain.music.MusicId;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;

public class PlayList   {
    private final PlayListId id;
    private final List<MusicId> listOfMusicId;
    private String name;
    private String description;

    private PlayList(PlayListId id, String name, String description, List<MusicId> listOfMusicId) {
        this.id = Objects.requireNonNull(id, "id is required !");

        var copie = List.copyOf(listOfMusicId);
        if (new HashSet<>(copie).size() != copie.size()) {
            throw new IllegalArgumentException("A playlist cannot contain duplicates");
        }

        this.listOfMusicId = new ArrayList<>(copie);
        updatePlayListNameAndDescription(name, description);
    }

    public static PlayList createPlayList(PlayListId id, String name, String description,List<MusicId> listOfMusicId) {
        return new PlayList(id, name, description, listOfMusicId);
    }

    public void updatePlayListNameAndDescription(String name, String description) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name is required !");
        }
        this.name = name.strip();
        this.description = description;
    }

    public void addMusicToPlayList(MusicId musicId) {
        Objects.requireNonNull(musicId, "MusicId is required !");

        if (listOfMusicId.contains(musicId)) {
            throw new IllegalArgumentException("The music is already in the playlist");
        }

        listOfMusicId.add(musicId);
    }

    public void removeMusicFromPlayList(MusicId musicId) {
        Objects.requireNonNull(musicId, "this musicId is required !");

        if (!listOfMusicId.remove(musicId)) {
            throw new IllegalArgumentException("The music is not in the playlist");
        }
    }

    public void reorder(List<MusicId> newOrder) {
        var requestedOrder = List.copyOf(newOrder);

        if (requestedOrder.size() != listOfMusicId.size() || !new HashSet<>(requestedOrder).equals(new HashSet<>(listOfMusicId))) {
            throw new IllegalArgumentException(
                    "The new order must contain each music exactly once"
            );
        }

        listOfMusicId.clear();
        listOfMusicId.addAll(requestedOrder);
    }

    public PlayListId id() {
        return id;
    }

    public String name() {
        return name;
    }

    public String description() {
        return description;
    }

    public List<MusicId> listOfMusicId() {
        return List.copyOf(listOfMusicId);
    }
}
