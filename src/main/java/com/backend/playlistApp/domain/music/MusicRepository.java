package com.backend.playlistApp.domain.music;

import java.util.List;

public interface MusicRepository {
    boolean findById(MusicId id);
    List<Music> getListOfMusic();
}
