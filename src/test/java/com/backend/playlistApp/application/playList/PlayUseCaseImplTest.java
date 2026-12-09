package com.backend.playlistApp.application.playList;

import com.backend.playlistApp.application.exception.RessourceNotFoundException;
import com.backend.playlistApp.application.playList.play.PlayUseCaseImpl;
import com.backend.playlistApp.application.playList.service.PlayListService;
import com.backend.playlistApp.domain.playlist.PlayList;
import com.backend.playlistApp.domain.playlist.player.Player;
import com.backend.playlistApp.domain.playlist.player.PlayerState;
import com.backend.playlistApp.domain.playlist.player.PlayerStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static com.backend.playlistApp.support.Fixtures.*;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PlayUseCaseImplTest {
    @Mock
    private PlayListService playlists;
    private final Player player = new Player();
    private PlayUseCaseImpl lecture;

    @BeforeEach
    void preparerLecture() {
        lecture = new PlayUseCaseImpl(playlists, player);
    }

    @Test
    void transmetLaPlaylistEtSonOrdreAuLecteur() {
        PlayList playlist = playlist(morceau("Premier", "A", "Rock"), morceau("Second", "B", "Pop"));
        PlayerState etat = new PlayerState(
                playlist.id(), playlist.listOfMusicId().get(0), PlayerStatus.IN_PROGRESS);
        when(playlists.getPlayList(playlist.id())).thenReturn(playlist);
        assertThat(lecture.executer(playlist.id())).isEqualTo(etat);
        assertThat(player.playerState()).isEqualTo(etat);
        assertThat(player.next()).isEqualTo(new PlayerState(
                playlist.id(), playlist.listOfMusicId().get(1), PlayerStatus.IN_PROGRESS));
    }

    @Test
    void propageLeRefusDUnePlaylistVide() {
        PlayList playlist = playlist();
        PlayList enCours = playlist(morceau("En cours", "A", "Rock"));
        PlayerState avant = player.play(enCours.id(), enCours.listOfMusicId());
        when(playlists.getPlayList(playlist.id())).thenReturn(playlist);
        assertThatIllegalStateException().isThrownBy(() -> lecture.executer(playlist.id()))
                .withMessage("this playlist is empty");
        assertThat(player.playerState()).isEqualTo(avant);
    }

    @Test
    void neLancePasLeLecteurSiLaPlaylistEstIntrouvable() {
        PlayList absente = playlist();
        PlayList enCours = playlist(morceau("En cours", "A", "Rock"));
        PlayerState avant = player.play(enCours.id(), enCours.listOfMusicId());
        when(playlists.getPlayList(absente.id()))
                .thenThrow(new RessourceNotFoundException("Playlist introuvable"));
        assertThatThrownBy(() -> lecture.executer(absente.id()))
                .isInstanceOf(RessourceNotFoundException.class);
        assertThat(player.playerState()).isEqualTo(avant);
    }
}
