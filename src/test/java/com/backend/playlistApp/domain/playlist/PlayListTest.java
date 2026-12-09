package com.backend.playlistApp.domain.playlist;

import com.backend.playlistApp.domain.music.MusicId;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

class PlayListTest {
    private final PlayListId id = new PlayListId(UUID.randomUUID());
    private final MusicId premier = new MusicId(UUID.randomUUID());
    private final MusicId second = new MusicId(UUID.randomUUID());
    private final PlayList playlist = PlayList.createPlayList(id, " Ma playlist ", null, List.of());

    @Test
    void creeUnePlaylistVideAvecNomNormalise() {
        assertThat(playlist.id()).isEqualTo(id);
        assertThat(playlist.name()).isEqualTo("Ma playlist");
        assertThat(playlist.description()).isNull();
        assertThat(playlist.listOfMusicId()).isEmpty();
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t\n"})
    void rejetteUnNomInvalideSansModifierLesMetadonnees(String nom) {
        assertThatIllegalArgumentException().isThrownBy(
                () -> PlayList.createPlayList(id, nom, null, List.of()));
        assertThatIllegalArgumentException().isThrownBy(
                () -> playlist.updatePlayListNameAndDescription(nom, "Nouvelle description"));
        assertThat(playlist.name()).isEqualTo("Ma playlist");
        assertThat(playlist.description()).isNull();
    }

    @Test
    void modifieLesMetadonnees() {
        playlist.updatePlayListNameAndDescription(" Nouveau nom ", "Description");
        assertThat(playlist.name()).isEqualTo("Nouveau nom");
        assertThat(playlist.description()).isEqualTo("Description");
    }

    @Test
    void rejetteLesIdentifiantsAbsents() {
        assertThatNullPointerException().isThrownBy(
                () -> PlayList.createPlayList(null, "Nom", null, List.of()));
        assertThatNullPointerException().isThrownBy(() -> new PlayListId(null));
        assertThatNullPointerException().isThrownBy(() -> playlist.addMusicToPlayList(null));
        assertThatNullPointerException().isThrownBy(() -> playlist.removeMusicFromPlayList(null));
    }

    @Test
    void identifiantsDeMemeValeurSontEgaux() {
        assertThat(PlayListId.newPlayListId(id.value())).isEqualTo(id).hasSameHashCodeAs(id);
    }

    @Test
    void ajouteEtRetireUnMorceauEnConservantOrdre() {
        playlist.addMusicToPlayList(premier);
        playlist.addMusicToPlayList(second);
        assertThat(playlist.listOfMusicId()).containsExactly(premier, second);
        playlist.removeMusicFromPlayList(premier);
        assertThat(playlist.listOfMusicId()).containsExactly(second);
    }

    @Test
    void rejetteUnAjoutEnDoubleSansModifierLaSelection() {
        playlist.addMusicToPlayList(premier);
        assertThatIllegalArgumentException().isThrownBy(() -> playlist.addMusicToPlayList(premier));
        assertThat(playlist.listOfMusicId()).containsExactly(premier);
    }

    @Test
    void rejetteLeRetraitDUnMorceauAbsent() {
        assertThatIllegalArgumentException().isThrownBy(() -> playlist.removeMusicFromPlayList(premier));
        assertThat(playlist.listOfMusicId()).isEmpty();
    }

    @Test
    void creationCopieLaListeEtExposeUneVueImmuable() {
        var source = new ArrayList<>(List.of(premier, second));
        PlayList creee = PlayList.createPlayList(id, "Nom", "Description", source);
        source.clear();
        assertThat(creee.listOfMusicId()).containsExactly(premier, second);
        assertThatExceptionOfType(UnsupportedOperationException.class)
                .isThrownBy(() -> creee.listOfMusicId().clear());
    }

    @Test
    void rejetteLesDoublonsALaCreation() {
        assertThatIllegalArgumentException().isThrownBy(
                () -> PlayList.createPlayList(id, "Nom", null, List.of(premier, premier)));
    }

    @Test
    void reordonneSansChangerLeContenuEtCopieLeNouvelOrdre() {
        playlist.addMusicToPlayList(premier);
        playlist.addMusicToPlayList(second);
        var ordre = new ArrayList<>(List.of(second, premier));
        playlist.reorder(ordre);
        ordre.clear();
        assertThat(playlist.listOfMusicId()).containsExactly(second, premier);
    }

    @Test
    void rejetteLesOrdresIncompletsAvecDoublonsOuMorceauxEtrangers() {
        playlist.addMusicToPlayList(premier);
        playlist.addMusicToPlayList(second);
        MusicId etranger = new MusicId(UUID.randomUUID());
        for (List<MusicId> ordre : List.of(
                List.of(premier), List.of(premier, premier), List.of(premier, etranger),
                List.of(premier, second, etranger))) {
            assertThatIllegalArgumentException().isThrownBy(() -> playlist.reorder(ordre));
            assertThat(playlist.listOfMusicId()).containsExactly(premier, second);
        }
    }

    @Test
    void rejetteLesListesEtElementsAbsentsSansModifierLaSelection() {
        assertThatNullPointerException().isThrownBy(
                () -> PlayList.createPlayList(id, "Nom", null, null));
        var source = new ArrayList<MusicId>();
        source.add(null);
        assertThatNullPointerException().isThrownBy(
                () -> PlayList.createPlayList(id, "Nom", null, source));
        playlist.addMusicToPlayList(premier);
        assertThatNullPointerException().isThrownBy(() -> playlist.reorder(null));
        assertThatNullPointerException().isThrownBy(() -> playlist.reorder(source));
        assertThat(playlist.listOfMusicId()).containsExactly(premier);
    }
}
