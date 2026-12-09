package com.backend.playlistApp.application.playList;

import com.backend.playlistApp.application.exception.RessourceNotFoundException;
import com.backend.playlistApp.application.playList.service.PlaylistServiceImpl;
import com.backend.playlistApp.domain.music.Music;
import com.backend.playlistApp.domain.music.MusicId;
import com.backend.playlistApp.domain.music.MusicRepository;
import com.backend.playlistApp.domain.playlist.PlayList;
import com.backend.playlistApp.domain.playlist.PlayListRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static com.backend.playlistApp.support.Fixtures.*;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PlaylistServiceImplTest {
    @Mock
    private PlayListRepository playlists;
    @Mock
    private MusicRepository morceaux;
    @InjectMocks
    private PlaylistServiceImpl service;

    private final Music premier = morceau("Premier", "A", "Rock");
    private final Music second = morceau("Second", "B", "Pop");
    private final PlayList playlist = playlist(premier);

    @Test
    void creeEtSauvegardeUnePlaylistVide() {
        PlayList resultat = service.createPlayList(" Nouveau nom ", "Description");
        assertThat(resultat.id()).isNotNull();
        assertThat(resultat.name()).isEqualTo("Nouveau nom");
        assertThat(resultat.description()).isEqualTo("Description");
        assertThat(resultat.listOfMusicId()).isEmpty();
        verify(playlists).savePlayList(resultat);
        verifyNoInteractions(morceaux);
    }

    @Test
    void neSauvegardePasUneCreationInvalide() {
        assertThatIllegalArgumentException().isThrownBy(() -> service.createPlayList(" ", null));
        verifyNoInteractions(playlists, morceaux);
    }

    @Test
    void consulteUnePlaylistExistante() {
        when(playlists.findById(playlist.id())).thenReturn(Optional.of(playlist));
        assertThat(service.getPlayList(playlist.id())).isSameAs(playlist);
    }

    @Test
    void listeLesPlaylists() {
        List<PlayList> resultat = List.of(playlist);
        when(playlists.getAllPlayLists()).thenReturn(resultat);
        assertThat(service.getAllPlayLists()).isSameAs(resultat);
    }

    @Test
    void modifieEtSauvegardeLesMetadonnees() {
        when(playlists.findById(playlist.id())).thenReturn(Optional.of(playlist));
        assertThat(service.updateMetadata(playlist.id(), " Nouveau ", null))
                .isSameAs(playlist);
        assertThat(playlist.name()).isEqualTo("Nouveau");
        assertThat(playlist.description()).isNull();
        verify(playlists).savePlayList(playlist);
    }

    @Test
    void ajouteUnMorceauExistantEtSauvegarde() {
        when(playlists.findById(playlist.id())).thenReturn(Optional.of(playlist));
        when(morceaux.findById(second.id())).thenReturn(true);
        assertThat(service.addTrack(playlist.id(), second.id())).isSameAs(playlist);
        assertThat(playlist.listOfMusicId()).containsExactly(premier.id(), second.id());
        verify(playlists).savePlayList(playlist);
    }

    @Test
    void rejetteUnMorceauIntrouvableSansSauvegarder() {
        when(playlists.findById(playlist.id())).thenReturn(Optional.of(playlist));
        when(morceaux.findById(second.id())).thenReturn(false);
        assertThatThrownBy(() -> service.addTrack(playlist.id(), second.id()))
                .isInstanceOf(RessourceNotFoundException.class)
                .hasMessageContaining(second.id().value().toString());
        assertThat(playlist.listOfMusicId()).containsExactly(premier.id());
        verify(playlists, never()).savePlayList(any());
    }

    @Test
    void neSauvegardePasUnAjoutEnDouble() {
        when(playlists.findById(playlist.id())).thenReturn(Optional.of(playlist));
        when(morceaux.findById(premier.id())).thenReturn(true);
        assertThatIllegalArgumentException().isThrownBy(
                () -> service.addTrack(playlist.id(), premier.id()));
        assertThat(playlist.listOfMusicId()).containsExactly(premier.id());
        verify(playlists, never()).savePlayList(any());
    }

    @Test
    void retireUnMorceauEtSauvegarde() {
        when(playlists.findById(playlist.id())).thenReturn(Optional.of(playlist));
        assertThat(service.removeTrack(playlist.id(), premier.id())).isSameAs(playlist);
        assertThat(playlist.listOfMusicId()).isEmpty();
        verify(playlists).savePlayList(playlist);
        verifyNoInteractions(morceaux);
    }

    @Test
    void neSauvegardePasUnRetraitInvalide() {
        when(playlists.findById(playlist.id())).thenReturn(Optional.of(playlist));
        assertThatIllegalArgumentException().isThrownBy(
                () -> service.removeTrack(playlist.id(), second.id()));
        assertThat(playlist.listOfMusicId()).containsExactly(premier.id());
        verify(playlists, never()).savePlayList(any());
    }

    @Test
    void reordonneEtSauvegarde() {
        playlist.addMusicToPlayList(second.id());
        when(playlists.findById(playlist.id())).thenReturn(Optional.of(playlist));
        List<MusicId> ordre = List.of(second.id(), premier.id());
        assertThat(service.reorderTracks(playlist.id(), ordre)).isSameAs(playlist);
        assertThat(playlist.listOfMusicId()).containsExactlyElementsOf(ordre);
        verify(playlists).savePlayList(playlist);
        verifyNoInteractions(morceaux);
    }

    @Test
    void neSauvegardePasUnOrdreInvalide() {
        when(playlists.findById(playlist.id())).thenReturn(Optional.of(playlist));
        assertThatIllegalArgumentException().isThrownBy(
                () -> service.reorderTracks(playlist.id(), List.of()));
        assertThat(playlist.listOfMusicId()).containsExactly(premier.id());
        verify(playlists, never()).savePlayList(any());
    }

    @Test
    void supprimeUnePlaylistExistante() {
        when(playlists.findById(playlist.id())).thenReturn(Optional.of(playlist));
        service.deletePlayList(playlist.id());
        var ordre = inOrder(playlists);
        ordre.verify(playlists).findById(playlist.id());
        ordre.verify(playlists).deletePlayList(playlist.id());
    }

    @Test
    void toutesLesOperationsSurUnePlaylistAbsenteEchouentSansEcriture() {
        when(playlists.findById(playlist.id())).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.getPlayList(playlist.id()))
                .isInstanceOf(RessourceNotFoundException.class)
                .hasMessageContaining(playlist.id().value().toString());
        assertThatThrownBy(() -> service.updateMetadata(playlist.id(), "Nom", null))
                .isInstanceOf(RessourceNotFoundException.class);
        assertThatThrownBy(() -> service.addTrack(playlist.id(), second.id()))
                .isInstanceOf(RessourceNotFoundException.class);
        assertThatThrownBy(() -> service.removeTrack(playlist.id(), premier.id()))
                .isInstanceOf(RessourceNotFoundException.class);
        assertThatThrownBy(() -> service.reorderTracks(playlist.id(), List.of()))
                .isInstanceOf(RessourceNotFoundException.class);
        assertThatThrownBy(() -> service.deletePlayList(playlist.id()))
                .isInstanceOf(RessourceNotFoundException.class);
        verify(playlists, never()).savePlayList(any());
        verify(playlists, never()).deletePlayList(any());
        verifyNoInteractions(morceaux);
    }

    @Test
    void neSauvegardePasDesMetadonneesInvalidesEtConserveLesValeurs() {
        when(playlists.findById(playlist.id())).thenReturn(Optional.of(playlist));
        assertThatIllegalArgumentException().isThrownBy(
                () -> service.updateMetadata(playlist.id(), " ", "Nouvelle description"));
        assertThat(playlist.name()).isEqualTo("Ma playlist");
        assertThat(playlist.description()).isEqualTo("Description");
        assertThat(playlist.listOfMusicId()).containsExactly(premier.id());
        verify(playlists, never()).savePlayList(any());
        verifyNoInteractions(morceaux);
    }
}
