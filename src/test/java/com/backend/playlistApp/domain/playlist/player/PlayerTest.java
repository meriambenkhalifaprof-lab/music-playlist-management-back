package com.backend.playlistApp.domain.playlist.player;

import com.backend.playlistApp.domain.music.MusicId;
import com.backend.playlistApp.domain.playlist.PlayListId;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.*;

class PlayerTest {
    private final Player player = new Player();
    private final PlayListId playlistId = new PlayListId(UUID.randomUUID());
    private final MusicId premier = new MusicId(UUID.randomUUID());
    private final MusicId second = new MusicId(UUID.randomUUID());

    @Test
    void commenceArreteEtIgnoreLesCommandesSansLecture() {
        PlayerState arrete = new PlayerState(null, null, PlayerStatus.STOPPED);
        assertThat(player.playerState()).isEqualTo(arrete);
        assertThat(player.pause()).isEqualTo(arrete);
        assertThat(player.resume()).isEqualTo(arrete);
        assertThat(player.next()).isEqualTo(arrete);
        assertThat(player.stop()).isEqualTo(arrete);
    }

    @Test
    void joueLePremierMorceauEnCopiantLaFile() {
        var file = new ArrayList<>(List.of(premier, second));
        assertThat(player.play(playlistId, file))
                .isEqualTo(new PlayerState(playlistId, premier, PlayerStatus.IN_PROGRESS));
        file.clear();
        assertThat(player.next().currentMusic()).isEqualTo(second);
    }

    @Test
    void pauseEtRepriseConserventLeMorceauCourant() {
        player.play(playlistId, List.of(premier));
        PlayerState pause = new PlayerState(playlistId, premier, PlayerStatus.PAUSED);
        assertThat(player.pause()).isEqualTo(pause);
        assertThat(player.pause()).isEqualTo(pause);
        PlayerState lecture = new PlayerState(playlistId, premier, PlayerStatus.IN_PROGRESS);
        assertThat(player.resume()).isEqualTo(lecture);
        assertThat(player.resume()).isEqualTo(lecture);
    }

    @Test
    void suivantConserveLaPauseEtArreteEnFinDeFile() {
        player.play(playlistId, List.of(premier, second));
        player.pause();
        assertThat(player.next())
                .isEqualTo(new PlayerState(playlistId, second, PlayerStatus.PAUSED));
        assertThat(player.next())
                .isEqualTo(new PlayerState(null, null, PlayerStatus.STOPPED));
        assertThat(player.next()).isEqualTo(player.playerState());
    }

    @Test
    void nouvelleLectureRemplaceLaFileEtLaPause() {
        player.play(playlistId, List.of(premier, second));
        player.pause();
        PlayListId autreId = new PlayListId(UUID.randomUUID());
        assertThat(player.play(autreId, List.of(second)))
                .isEqualTo(new PlayerState(autreId, second, PlayerStatus.IN_PROGRESS));
        assertThat(player.next().status()).isEqualTo(PlayerStatus.STOPPED);
    }

    @Test
    void rejetteUneFileVideSansInterrompreLaLecture() {
        PlayerState avant = player.play(playlistId, List.of(premier));
        assertThatIllegalStateException().isThrownBy(() -> player.play(playlistId, List.of()));
        assertThat(player.playerState()).isEqualTo(avant);
    }

    @Test
    void rejetteLesParametresAbsents() {
        PlayerState avant = player.play(playlistId, List.of(premier));
        assertThatNullPointerException().isThrownBy(() -> player.play(null, List.of(premier)));
        assertThatNullPointerException().isThrownBy(() -> player.play(playlistId, null));
        var file = new ArrayList<MusicId>();
        file.add(null);
        assertThatNullPointerException().isThrownBy(() -> player.play(playlistId, file));
        assertThat(player.playerState()).isEqualTo(avant);
    }

    @Test
    void stopVideLaFileEtEmpecheLaReprise() {
        player.play(playlistId, List.of(premier, second));
        player.pause();
        PlayerState arrete = new PlayerState(null, null, PlayerStatus.STOPPED);

        assertThat(player.stop()).isEqualTo(arrete);
        assertThat(player.playerState()).isEqualTo(arrete);
        assertThat(player.stop()).isEqualTo(arrete);
        assertThat(player.resume()).isEqualTo(arrete);
        assertThat(player.next()).isEqualTo(arrete);
        assertThat(player.play(playlistId, List.of(second)))
                .isEqualTo(new PlayerState(playlistId, second, PlayerStatus.IN_PROGRESS));
        assertThat(player.next()).isEqualTo(arrete);
    }

    @Test
    void deuxCommandesSuivantConcurrentesAvancentChacuneUneFois() throws Exception {
        MusicId troisieme = MusicId.newMusicId(UUID.randomUUID());
        player.play(playlistId, List.of(premier, second, troisieme));
        ExecutorService executeur = Executors.newFixedThreadPool(2);
        CyclicBarrier depart = new CyclicBarrier(3);
        try {
            Future<PlayerState> premierAppel = executeur.submit(() -> {
                depart.await(5, TimeUnit.SECONDS);
                return player.next();
            });
            Future<PlayerState> secondAppel = executeur.submit(() -> {
                depart.await(5, TimeUnit.SECONDS);
                return player.next();
            });
            depart.await(5, TimeUnit.SECONDS);

            assertThat(List.of(premierAppel.get(5, TimeUnit.SECONDS),
                    secondAppel.get(5, TimeUnit.SECONDS)))
                    .containsExactlyInAnyOrder(
                            new PlayerState(playlistId, second, PlayerStatus.IN_PROGRESS),
                            new PlayerState(playlistId, troisieme, PlayerStatus.IN_PROGRESS));
            assertThat(player.playerState())
                    .isEqualTo(new PlayerState(playlistId, troisieme, PlayerStatus.IN_PROGRESS));
            assertThat(player.next()).isEqualTo(new PlayerState(null, null, PlayerStatus.STOPPED));
        } finally {
            executeur.shutdownNow();
            assertThat(executeur.awaitTermination(5, TimeUnit.SECONDS)).isTrue();
        }
    }
}
