package com.backend.playlistApp.infra.web.player;

import com.backend.playlistApp.application.exception.RessourceNotFoundException;
import com.backend.playlistApp.domain.music.Music;
import com.backend.playlistApp.domain.playlist.PlayList;
import com.backend.playlistApp.domain.playlist.player.Player;
import com.backend.playlistApp.domain.playlist.player.PlayerState;
import com.backend.playlistApp.domain.playlist.player.PlayerStatus;
import com.backend.playlistApp.infra.transaction.PlayListTransactional;
import com.backend.playlistApp.infra.web.exception.GlobalExceptionHandler;
import com.backend.playlistApp.infra.web.player.mapper.PlayerStateMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static com.backend.playlistApp.support.Fixtures.morceau;
import static com.backend.playlistApp.support.Fixtures.playlist;
import static org.hamcrest.Matchers.nullValue;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class PlayerControllerTest {

    @Mock
    private PlayListTransactional playListTransactional;

    private final Music first = morceau("First", "Artist A", "Rock");
    private final Music second = morceau("Second", "Artist B", "Pop");
    private final PlayList playlist = playlist(first, second);

    private Player player;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        player = new Player();
        mockMvc = MockMvcBuilders
                .standaloneSetup(new PlayerController(player, playListTransactional, new PlayerStateMapper()))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void returnsInitialStoppedState() throws Exception {
        mockMvc.perform(get("/api/player"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value("STOPPED"))
                .andExpect(jsonPath("$.playlistId").value(nullValue()))
                .andExpect(jsonPath("$.currentMusicId").value(nullValue()));

        verifyNoInteractions(playListTransactional);
    }

    @Test
    void playsPlaylistThroughFacade() throws Exception {
        PlayerState state = new PlayerState(
                playlist.id(), first.id(), PlayerStatus.IN_PROGRESS);
        when(playListTransactional.play(playlist.id())).thenReturn(state);

        mockMvc.perform(post("/api/player/play/{id}", playlist.id().value()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"))
                .andExpect(jsonPath("$.playlistId").value(playlist.id().value().toString()))
                .andExpect(jsonPath("$.currentMusicId").value(first.id().value().toString()));
    }

    @Test
    void pausesCurrentMusic() throws Exception {
        player.play(playlist.id(), playlist.listOfMusicId());

        mockMvc.perform(post("/api/player/pause"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PAUSED"))
                .andExpect(jsonPath("$.playlistId").value(playlist.id().value().toString()))
                .andExpect(jsonPath("$.currentMusicId").value(first.id().value().toString()));

        verifyNoInteractions(playListTransactional);
    }

    @Test
    void resumesPausedMusic() throws Exception {
        player.play(playlist.id(), playlist.listOfMusicId());
        player.pause();

        mockMvc.perform(post("/api/player/resume"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"))
                .andExpect(jsonPath("$.currentMusicId").value(first.id().value().toString()));

        verifyNoInteractions(playListTransactional);
    }

    @Test
    void movesToNextMusic() throws Exception {
        player.play(playlist.id(), playlist.listOfMusicId());

        mockMvc.perform(post("/api/player/next"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"))
                .andExpect(jsonPath("$.currentMusicId").value(second.id().value().toString()));

        verifyNoInteractions(playListTransactional);
    }

    @Test
    void stopsAfterLastMusic() throws Exception {
        player.play(playlist.id(), playlist.listOfMusicId());
        player.next();

        mockMvc.perform(post("/api/player/next"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("STOPPED"))
                .andExpect(jsonPath("$.playlistId").value(nullValue()))
                .andExpect(jsonPath("$.currentMusicId").value(nullValue()));

        verifyNoInteractions(playListTransactional);
    }

    @Test
    void stopsPlayback() throws Exception {
        player.play(playlist.id(), playlist.listOfMusicId());

        mockMvc.perform(post("/api/player/stop"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("STOPPED"))
                .andExpect(jsonPath("$.playlistId").value(nullValue()))
                .andExpect(jsonPath("$.currentMusicId").value(nullValue()));

        verifyNoInteractions(playListTransactional);
    }

    @Test
    void returnsNotFoundForMissingPlaylist() throws Exception {
        when(playListTransactional.play(playlist.id()))
                .thenThrow(new RessourceNotFoundException("Playlist not found"));

        mockMvc.perform(post("/api/player/play/{id}", playlist.id().value()))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail").value("Playlist not found"));
    }

    @Test
    void returnsConflictForEmptyPlaylist() throws Exception {
        when(playListTransactional.play(playlist.id()))
                .thenThrow(new IllegalStateException("Playlist is empty"));

        mockMvc.perform(post("/api/player/play/{id}", playlist.id().value()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.detail").value("Playlist is empty"));
    }

}
