package com.backend.playlistApp.application.playList;

import com.backend.playlistApp.application.exception.RessourceNotFoundException;
import com.backend.playlistApp.application.music.MusicServiceImpl;
import com.backend.playlistApp.domain.music.Music;
import com.backend.playlistApp.domain.music.MusicRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static com.backend.playlistApp.support.Fixtures.morceau;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class MorceauxDePlaylistTest {
    @Mock
    private MusicRepository morceaux;
    @InjectMocks
    private MusicServiceImpl service;
    private final Music premier = morceau("Premier", "A", "Rock");
    private final Music second = morceau("Second", "B", "Pop");

    @Test
    void resoutLesMorceauxDansOrdreDeLaPlaylist() {
        assertThat(service.getMusicByIdsFromCatalog(
                List.of(second.id(), premier.id()), List.of(premier, second)))
                .containsExactly(second, premier);
        verifyNoInteractions(morceaux);
    }

    @Test
    void rejetteUnMorceauAbsentDuCatalogue() {
        assertThatThrownBy(() -> service.getMusicByIdsFromCatalog(
                List.of(second.id()), List.of(premier)))
                .isInstanceOf(RessourceNotFoundException.class)
                .hasMessageContaining(second.id().toString());
        verifyNoInteractions(morceaux);
    }

    @Test
    void accepteUneSelectionVide() {
        assertThat(service.getMusicByIdsFromCatalog(List.of(), List.of(premier))).isEmpty();
        verifyNoInteractions(morceaux);
    }

    @Test
    void exposeUneSelectionImmuableSansModifierLeCatalogue() {
        List<Music> catalogue = List.of(premier, second);
        List<Music> selection = service.getMusicByIdsFromCatalog(
                List.of(second.id(), premier.id()), catalogue);
        assertThat(selection).containsExactly(second, premier);
        assertThatExceptionOfType(UnsupportedOperationException.class).isThrownBy(selection::clear);
        assertThat(catalogue).containsExactly(premier, second);
        verifyNoInteractions(morceaux);
    }
}
