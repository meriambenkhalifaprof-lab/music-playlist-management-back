package com.backend.playlistApp.application.playList;

import com.backend.playlistApp.application.exception.RessourceNotFoundException;
import com.backend.playlistApp.application.music.MusicService;
import com.backend.playlistApp.application.playList.export.ExportPlaylistImpl;
import com.backend.playlistApp.application.playList.export.dto.PlayListExportResult;
import com.backend.playlistApp.application.playList.service.PlayListService;
import com.backend.playlistApp.domain.music.Music;
import com.backend.playlistApp.domain.playlist.PlayList;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static com.backend.playlistApp.support.Fixtures.*;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ExportPlaylistImplTest {
    @Mock
    private PlayListService playlists;
    @Mock
    private MusicService morceaux;
    @InjectMocks
    private ExportPlaylistImpl exporter;

    @Test
    void exporteLesMetadonneesEtLesMorceauxDansOrdre() {
        Music premier = morceau("Premier", "A", "Rock");
        Music second = morceau("Second", "B", "Pop");
        PlayList playlist = playlist(second, premier);
        List<Music> catalogue = List.of(premier, second);
        when(playlists.getPlayList(playlist.id())).thenReturn(playlist);
        when(morceaux.listOfMusic()).thenReturn(catalogue);
        when(morceaux.getMusicByIdsFromCatalog(playlist.listOfMusicId(), catalogue))
                .thenReturn(List.of(second, premier));

        PlayListExportResult resultat = exporter.executer(playlist.id());

        assertThat(resultat.nom()).isEqualTo(playlist.name());
        assertThat(resultat.description()).isEqualTo(playlist.description());
        assertThat(resultat.music()).containsExactly(second, premier);
        assertThatExceptionOfType(UnsupportedOperationException.class)
                .isThrownBy(() -> resultat.music().clear());
        verify(morceaux).listOfMusic();
        verify(morceaux).getMusicByIdsFromCatalog(playlist.listOfMusicId(), catalogue);
    }

    @Test
    void exporteUnePlaylistVideSansChargerLeCatalogue() {
        PlayList playlist = playlist();
        when(playlists.getPlayList(playlist.id())).thenReturn(playlist);
        PlayListExportResult resultat = exporter.executer(playlist.id());
        assertThat(resultat.nom()).isEqualTo(playlist.name());
        assertThat(resultat.description()).isEqualTo(playlist.description());
        assertThat(resultat.music()).isEmpty();
        verifyNoInteractions(morceaux);
    }

    @Test
    void rejetteUnMorceauIntrouvable() {
        PlayList playlist = playlist(morceau("Absent", "A", "Rock"));
        when(playlists.getPlayList(playlist.id())).thenReturn(playlist);
        when(morceaux.listOfMusic()).thenReturn(List.of());
        var erreur = new RessourceNotFoundException("Morceau introuvable : "
                + playlist.listOfMusicId().get(0));
        when(morceaux.getMusicByIdsFromCatalog(playlist.listOfMusicId(), List.of()))
                .thenThrow(erreur);
        assertThatThrownBy(() -> exporter.executer(playlist.id()))
                .isSameAs(erreur);
    }

    @Test
    void propageUnePlaylistIntrouvableSansChargerLeCatalogue() {
        PlayList playlist = playlist();
        var erreur = new RessourceNotFoundException("Playlist introuvable");
        when(playlists.getPlayList(playlist.id())).thenThrow(erreur);
        assertThatThrownBy(() -> exporter.executer(playlist.id())).isSameAs(erreur);
        verifyNoInteractions(morceaux);
    }
}
