package com.backend.playlistApp.domain.morcreau;

import com.backend.playlistApp.domain.music.Music;
import com.backend.playlistApp.domain.music.MusicId;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.net.URI;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

class MusicTest {
    private final MusicId id = new MusicId(UUID.randomUUID());
    private final URI url = URI.create("https://example.com/audio.mp3");

    @Test
    void conserveIdentifiantEtUrlEtNormaliseLesTextes() {
        Music music = new Music(id, " Titre ", " Artiste ", " Rock ", url);

        assertThat(music.id()).isEqualTo(id);
        assertThat(music.title()).isEqualTo("Titre");
        assertThat(music.artist()).isEqualTo("Artiste");
        assertThat(music.genre()).isEqualTo("Rock");
        assertThat(music.audioUrl()).isEqualTo(url);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t\n"})
    void rejetteLesTextesObligatoiresInvalides(String texte) {
        assertThatIllegalArgumentException().isThrownBy(
                () -> new Music(id, texte, "Artiste", "Rock", url));
        assertThatIllegalArgumentException().isThrownBy(
                () -> new Music(id, "Titre", texte, "Rock", url));
        assertThatIllegalArgumentException().isThrownBy(
                () -> new Music(id, "Titre", "Artiste", texte, url));
    }

    @Test
    void rejetteUnIdentifiantAbsent() {
        assertThatNullPointerException().isThrownBy(
                () -> new Music(null, "Titre", "Artiste", "Rock", url));
        assertThatNullPointerException().isThrownBy(() -> new MusicId(null));
        assertThatNullPointerException().isThrownBy(() -> MusicId.newMusicId(null));
    }

    @Test
    void rejetteUneUrlAudioAbsente() {
        assertThatNullPointerException()
                .isThrownBy(() -> new Music(id, "Titre", "Artiste", "Rock", null))
                .withMessage("audioUrl is required !");
    }

    @Test
    void identifiantsDeMemeValeurSontEgaux() {
        assertThat(MusicId.newMusicId(id.value())).isEqualTo(id).hasSameHashCodeAs(id);
    }
}
