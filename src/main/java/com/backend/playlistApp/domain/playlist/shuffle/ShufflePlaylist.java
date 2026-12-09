package com.backend.playlistApp.domain.playlist.shuffle;

import com.backend.playlistApp.domain.music.Music;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Deque;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.TreeMap;

public class ShufflePlaylist {
    public List<Music> ApplyShuffle(List<Music> music, ShuffleMode mode) {
        if (mode == null) {
            throw new IllegalArgumentException("Unknown shuffle mode: " + mode);
        }
        var shuffled = new ArrayList<>(List.copyOf(music));
        Collections.shuffle(shuffled);
        return switch (mode) {
            case RANDOM -> List.copyOf(shuffled);
            case SMART -> smartShuffle(shuffled);
        };
    }

    private List<Music> smartShuffle(List<Music> music) {
        var resultat = new ArrayList<Music>(music.size());
        String lastArtist = null;

        while (!music.isEmpty()) {
            int chosenIndex = 0;

            for (int i = 0; i < music.size(); i++) {
                if (!music.get(i).artist().equalsIgnoreCase(lastArtist)) {
                    chosenIndex = i;
                    break;
                }
            }

            var chosen = music.remove(chosenIndex);
            resultat.add(chosen);
            lastArtist = chosen.artist();
        }

        return List.copyOf(resultat);
    }
}
