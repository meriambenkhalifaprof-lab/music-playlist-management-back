package com.backend.playlistApp.infra.web.music;

import com.backend.playlistApp.domain.music.Music;
import com.backend.playlistApp.infra.transaction.PlayListTransactional;
import com.backend.playlistApp.infra.web.exception.GlobalExceptionHandler;
import com.backend.playlistApp.infra.web.music.mapper.MusicDtoMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static com.backend.playlistApp.support.Fixtures.morceau;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class MusicControllerTest {

    @Mock
    private PlayListTransactional playListTransactional;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(new MusicController(playListTransactional, new MusicDtoMapper()))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void returnsCatalogueWithMusicFieldsAndOrder() throws Exception {
        Music first = morceau("First", "Artist A", "Rock");
        Music second = morceau("Second", "Artist B", "Pop");
        when(playListTransactional.listMusics()).thenReturn(List.of(second, first));

        mockMvc.perform(get("/api/musics"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(second.id().value().toString()))
                .andExpect(jsonPath("$[0].title").value("Second"))
                .andExpect(jsonPath("$[0].artist").value("Artist B"))
                .andExpect(jsonPath("$[0].genre").value("Pop"))
                .andExpect(jsonPath("$[0].audioUrl").value(second.audioUrl().toString()))
                .andExpect(jsonPath("$[1].id").value(first.id().value().toString()));
    }

    @Test
    void returnsEmptyCatalogue() throws Exception {
        when(playListTransactional.listMusics()).thenReturn(List.of());

        mockMvc.perform(get("/api/musics"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }
}
