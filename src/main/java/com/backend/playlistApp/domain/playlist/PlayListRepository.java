package com.backend.playlistApp.domain.playlist;

import java.util.List;
import java.util.Optional;

public interface PlayListRepository {
    Optional<PlayList> findById(PlayListId id);

    List<PlayList> getAllPlayLists();

    void savePlayList(PlayList playList);

    void deletePlayList(PlayListId id);
}
