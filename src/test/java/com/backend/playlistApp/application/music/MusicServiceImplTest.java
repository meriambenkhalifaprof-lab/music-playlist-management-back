package com.backend.playlistApp.application.music;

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
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MusicServiceImplTest {
    @Mock
    private MusicRepository morceaux;
    @InjectMocks
    private MusicServiceImpl service;

    @Test
    void retourneLeCatalogueDuRepository() {
        List<Music> catalogue = List.of(morceau("Titre", "Artiste", "Rock"));
        when(morceaux.getListOfMusic()).thenReturn(catalogue);
        assertThat(service.listOfMusic()).isSameAs(catalogue);
        verify(morceaux).getListOfMusic();
    }

    @Test
    void accepteUnCatalogueVide() {
        when(morceaux.getListOfMusic()).thenReturn(List.of());
        assertThat(service.listOfMusic()).isEmpty();
    }

    @Test
    void propageLesErreursDuRepository() {
        var erreur = new IllegalStateException("Catalogue indisponible");
        when(morceaux.getListOfMusic()).thenThrow(erreur);
        assertThatThrownBy(service::listOfMusic).isSameAs(erreur);
    }
}
