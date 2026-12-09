package com.backend.playlistApp.domain.playlist.recommandation;

import com.backend.playlistApp.domain.music.Music;
import com.backend.playlistApp.domain.music.MusicId;
import com.backend.playlistApp.domain.playlist.recommendation.PlaylistRecommendation;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.net.URI;
import java.util.List;
import java.util.UUID;

import static com.backend.playlistApp.support.Fixtures.morceau;
import static org.assertj.core.api.Assertions.*;

class PlaylistRecommendationTest {
    private final PlaylistRecommendation recommandation = new PlaylistRecommendation();
    private final URI audioUrl = URI.create("https://example.com/audio.mp3");

    @Test
    void exclutLesMorceauxPresentsEtLesGenresNonSelectionnes() {
        Music selectionne = morceau("Selection", "A", " \u2003ROCK\u2003 ");
        Music candidat = morceau("Candidat", "B", "rock");
        Music autreGenre = morceau("Jazz", "C", "Jazz");
        Music memeId = new Music(selectionne.id(), "Autre titre", "D", "Rock", audioUrl);

        assertThat(recommandation.recommend(List.of(selectionne),
                List.of(selectionne, memeId, autreGenre, candidat), 10)).containsExactly(candidat);
    }

    @Test
    void classeParFrequenceDeGenrePuisTitreEtLimiteLeResultat() {
        List<Music> selection = List.of(
                morceau("R1", "A", "Rock"), morceau("R2", "B", "rock"),
                morceau("P1", "C", "Pop"));
        Music rockZ = morceau("Z", "D", "Rock");
        Music rockA = morceau("A", "E", "Rock");
        Music popA = morceau("A", "F", "Pop");
        List<Music> catalogue = List.of(popA, rockZ, rockA);

        assertThat(recommandation.recommend(selection, catalogue, 10))
                .containsExactly(rockA, rockZ, popA);
        assertThat(recommandation.recommend(selection, catalogue, 2))
                .containsExactly(rockA, rockZ);
    }

    @Test
    void departageLesTitresIdentiquesParIdentifiant() {
        Music premier = new Music(MusicId.newMusicId(new UUID(0, 1)), "Titre", "A", "Rock", audioUrl);
        Music second = new Music(MusicId.newMusicId(new UUID(0, 2)), "Titre", "B", "Rock", audioUrl);
        assertThat(recommandation.recommend(List.of(morceau("Selection", "C", "Rock")),
                List.of(second, premier), 10)).containsExactly(premier, second);
    }

    @Test
    void retourneUneListeVideSansSelectionOuSansCandidat() {
        Music titre = morceau("Titre", "A", "Rock");
        assertThat(recommandation.recommend(List.of(), List.of(titre), 10)).isEmpty();
        assertThat(recommandation.recommend(List.of(titre), List.of(), 10)).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    void rejetteUneLimiteNonPositive(int limite) {
        assertThatIllegalArgumentException().isThrownBy(
                () -> recommandation.recommend(List.of(), List.of(), limite));
    }

    @Test
    void retourneUneListeImmuableSansModifierLeCatalogue() {
        Music selection = morceau("Selection", "A", "Rock");
        Music candidat = morceau("Candidat", "B", "Rock");
        List<Music> catalogue = List.of(candidat, selection);
        List<Music> resultat = recommandation.recommend(List.of(selection), catalogue, 10);
        assertThat(resultat).containsExactly(candidat);
        assertThatExceptionOfType(UnsupportedOperationException.class)
                .isThrownBy(resultat::clear);
        assertThat(catalogue).containsExactly(candidat, selection);
    }
}
