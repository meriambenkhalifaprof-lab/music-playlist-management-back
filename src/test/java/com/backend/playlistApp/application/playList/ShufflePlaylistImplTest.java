package com.backend.playlistApp.application.playList;

import com.backend.playlistApp.application.exception.RessourceNotFoundException;
import com.backend.playlistApp.application.playList.shuffle.ShufflePlaylistImpl;
import com.backend.playlistApp.domain.music.Music;
import com.backend.playlistApp.domain.music.MusicRepository;
import com.backend.playlistApp.domain.playlist.PlayList;
import com.backend.playlistApp.domain.playlist.PlayListRepository;
import com.backend.playlistApp.domain.playlist.shuffle.ShuffleMode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static com.backend.playlistApp.support.Fixtures.*;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ShufflePlaylistImplTest {
    @Mock
    private PlayListRepository playlists;
    @Mock
    private MusicRepository morceaux;
    @Mock
    private com.backend.playlistApp.domain.playlist.shuffle.ShufflePlaylist melange;
    @InjectMocks
    private ShufflePlaylistImpl service;

    @ParameterizedTest
    @EnumSource(ShuffleMode.class)
    void resoutLaSelectionEtDelegueLeModeSansSauvegarder(ShuffleMode mode) {
        Music premier = morceau("Premier", "A", "Rock");
        Music second = morceau("Second", "B", "Pop");
        PlayList playlist = playlist(second, premier);
        List<Music> resultat = List.of(premier, second);
        when(playlists.findById(playlist.id())).thenReturn(Optional.of(playlist));
        when(morceaux.getListOfMusic()).thenReturn(List.of(premier, second));
        when(melange.ApplyShuffle(List.of(second, premier), mode)).thenReturn(resultat);

        assertThat(service.executer(playlist.id(), mode)).isSameAs(resultat);
        assertThat(playlist.listOfMusicId()).containsExactly(second.id(), premier.id());
        verify(melange).ApplyShuffle(List.of(second, premier), mode);
        verify(playlists, never()).savePlayList(any());
    }

    @Test
    void playlistVideNeChargePasLeCatalogueEtNeMelangePas() {
        PlayList playlist = playlist();
        when(playlists.findById(playlist.id())).thenReturn(Optional.of(playlist));
        assertThat(service.executer(playlist.id(), ShuffleMode.RANDOM)).isEmpty();
        verifyNoInteractions(morceaux, melange);
    }

    @Test
    void rejetteUnModeAbsentAvantDeChargerLaPlaylist() {
        PlayList playlist = playlist();
        assertThatThrownBy(() -> service.executer(playlist.id(), null))
                .isInstanceOf(IllegalArgumentException.class);
        verifyNoInteractions(playlists, morceaux, melange);
    }

    @Test
    void playlistAbsenteEchoueAvantDeChargerLeCatalogue() {
        PlayList playlist = playlist();
        when(playlists.findById(playlist.id())).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.executer(playlist.id(), ShuffleMode.SMART))
                .isInstanceOf(RessourceNotFoundException.class);
        verifyNoInteractions(morceaux, melange);
    }

    @Test
    void morceauAbsentEchoueAvantLeMelange() {
        PlayList playlist = playlist(morceau("Absent", "A", "Rock"));
        when(playlists.findById(playlist.id())).thenReturn(Optional.of(playlist));
        when(morceaux.getListOfMusic()).thenReturn(List.of());
        assertThatThrownBy(() -> service.executer(playlist.id(), ShuffleMode.RANDOM))
                .isInstanceOf(RessourceNotFoundException.class);
        verifyNoInteractions(melange);
    }
}
