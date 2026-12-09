package com.backend.playlistApp.application.playList;

import com.backend.playlistApp.application.exception.RessourceNotFoundException;
import com.backend.playlistApp.application.music.MusicService;
import com.backend.playlistApp.application.playList.recommend.MusicRecommendationImpl;
import com.backend.playlistApp.application.playList.service.PlayListService;
import com.backend.playlistApp.domain.music.Music;
import com.backend.playlistApp.domain.playlist.PlayList;
import com.backend.playlistApp.domain.playlist.recommendation.RecommendationStrategy;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static com.backend.playlistApp.support.Fixtures.*;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MusicRecommendationImplTest {
    @Mock
    private PlayListService playlists;
    @Mock
    private MusicService morceaux;
    @Mock
    private RecommendationStrategy recommandation;
    @InjectMocks
    private MusicRecommendationImpl service;

    @Test
    void transmetLaSelectionLeCatalogueEtLaLimite() {
        Music premier = morceau("Premier", "A", "Rock");
        Music second = morceau("Second", "B", "Rock");
        Music candidat = morceau("Candidat", "C", "Rock");
        PlayList playlist = playlist(second, premier);
        List<Music> catalogue = List.of(premier, candidat, second);
        List<Music> resultat = List.of(candidat);
        when(playlists.getPlayList(playlist.id())).thenReturn(playlist);
        when(morceaux.listOfMusic()).thenReturn(catalogue);
        when(morceaux.getMusicByIdsFromCatalog(playlist.listOfMusicId(), catalogue))
                .thenReturn(List.of(second, premier));
        when(recommandation.recommend(List.of(second, premier), catalogue, 5)).thenReturn(resultat);
        assertThat(service.executer(playlist.id(), 5)).isSameAs(resultat);
        verify(morceaux).listOfMusic();
        verify(morceaux).getMusicByIdsFromCatalog(playlist.listOfMusicId(), catalogue);
        verify(recommandation).recommend(List.of(second, premier), catalogue, 5);
    }

    @Test
    void playlistVideNeChargePasLeCatalogue() {
        PlayList playlist = playlist();
        when(playlists.getPlayList(playlist.id())).thenReturn(playlist);
        assertThat(service.executer(playlist.id(), 10)).isEmpty();
        verifyNoInteractions(morceaux, recommandation);
    }

    @Test
    void rejetteUnMorceauIntrouvableAvantLaRecommandation() {
        PlayList playlist = playlist(morceau("Absent", "A", "Rock"));
        when(playlists.getPlayList(playlist.id())).thenReturn(playlist);
        when(morceaux.listOfMusic()).thenReturn(List.of());
        var erreur = new RessourceNotFoundException("Morceau introuvable : "
                + playlist.listOfMusicId().get(0));
        when(morceaux.getMusicByIdsFromCatalog(playlist.listOfMusicId(), List.of()))
                .thenThrow(erreur);
        assertThatThrownBy(() -> service.executer(playlist.id(), 10))
                .isSameAs(erreur);
        verifyNoInteractions(recommandation);
    }

    @Test
    void propageUnePlaylistIntrouvable() {
        PlayList playlist = playlist();
        var erreur = new RessourceNotFoundException("Playlist introuvable");
        when(playlists.getPlayList(playlist.id())).thenThrow(erreur);
        assertThatThrownBy(() -> service.executer(playlist.id(), 10)).isSameAs(erreur);
        verifyNoInteractions(morceaux, recommandation);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    void rejetteUneLimiteNonPositiveMemePourUnePlaylistVide(int limite) {
        PlayList vide = playlist();
        PlayList nonVide = playlist(morceau("Titre", "A", "Rock"));
        assertThatIllegalArgumentException().isThrownBy(() -> service.executer(vide.id(), limite));
        assertThatIllegalArgumentException().isThrownBy(() -> service.executer(nonVide.id(), limite));
        verifyNoInteractions(playlists, morceaux, recommandation);
    }

    @Test
    void propageUneErreurDuCatalogueSansRecommander() {
        PlayList playlist = playlist(morceau("Titre", "A", "Rock"));
        var erreur = new IllegalStateException("Catalogue indisponible");
        when(playlists.getPlayList(playlist.id())).thenReturn(playlist);
        when(morceaux.listOfMusic()).thenThrow(erreur);
        assertThatThrownBy(() -> service.executer(playlist.id(), 10)).isSameAs(erreur);
        verify(morceaux, never()).getMusicByIdsFromCatalog(anyList(), anyList());
        verifyNoInteractions(recommandation);
    }
}
