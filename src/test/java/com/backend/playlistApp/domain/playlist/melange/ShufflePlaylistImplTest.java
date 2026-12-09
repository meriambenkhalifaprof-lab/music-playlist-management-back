package com.backend.playlistApp.domain.playlist.melange;

import com.backend.playlistApp.domain.music.Music;
import com.backend.playlistApp.domain.playlist.shuffle.ShuffleMode;
import com.backend.playlistApp.domain.playlist.shuffle.ShufflePlaylist;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.ArrayList;
import java.util.List;

import static com.backend.playlistApp.support.Fixtures.morceau;
import static org.assertj.core.api.Assertions.*;

class ShufflePlaylistImplTest {
    private final ShufflePlaylist melange = new ShufflePlaylist();

    @ParameterizedTest
    @EnumSource(ShuffleMode.class)
    void conserveTousLesMorceauxSansModifierLaSource(ShuffleMode mode) {
        Music premier = morceau("Premier", "Artiste A", "Rock");
        Music second = morceau("Second", "Artiste B", "Pop");
        Music troisieme = morceau("Troisieme", "Artiste A", "Rock");
        var source = new ArrayList<>(List.of(premier, second, troisieme));

        List<Music> resultat = melange.ApplyShuffle(source, mode);

        assertThat(resultat).containsExactlyInAnyOrder(premier, second, troisieme);
        assertThat(source).containsExactly(premier, second, troisieme);
        assertThatExceptionOfType(UnsupportedOperationException.class)
                .isThrownBy(() -> resultat.add(premier));
    }

    @ParameterizedTest
    @EnumSource(ShuffleMode.class)
    void accepteUneSelectionVideOuUnSeulMorceau(ShuffleMode mode) {
        Music unique = morceau("Unique", "Artiste", "Rock");
        assertThat(melange.ApplyShuffle(List.of(), mode)).isEmpty();
        assertThat(melange.ApplyShuffle(List.of(unique), mode)).containsExactly(unique);
    }

    @Test
    void smartEspaceLesArtistesQuandCelaEstPossibleSansTenirCompteDeLaCasse() {
        List<Music> source = List.of(
                morceau("A1", "Artiste A", "Rock"), morceau("A2", "artiste a", "Rock"),
                morceau("B1", "Artiste B", "Rock"), morceau("B2", "artiste b", "Rock"));
        List<Music> resultat = melange.ApplyShuffle(source, ShuffleMode.SMART);
        assertThat(resultat).containsExactlyInAnyOrderElementsOf(source);
        for (int i = 1; i < resultat.size(); i++) {
            assertThat(resultat.get(i).artist())
                    .isNotEqualToIgnoringCase(resultat.get(i - 1).artist());
        }
    }

    @Test
    void smartConserveLesMorceauxQuandTousLesArtistesSontIdentiques() {
        List<Music> source = List.of(
                morceau("A1", "Artiste", "Rock"), morceau("A2", "Artiste", "Rock"));
        assertThat(melange.ApplyShuffle(source, ShuffleMode.SMART))
                .containsExactlyInAnyOrderElementsOf(source);
    }
}
