package com.backend.playlistApp.infra.web.playlist;

import com.backend.playlistApp.application.exception.RessourceNotFoundException;
import com.backend.playlistApp.application.playList.export.dto.PlayListExportResult;
import com.backend.playlistApp.domain.music.Music;
import com.backend.playlistApp.domain.playlist.PlayList;
import com.backend.playlistApp.domain.playlist.shuffle.ShuffleMode;
import com.backend.playlistApp.infra.transaction.PlayListTransactional;
import com.backend.playlistApp.infra.transaction.PlayListTransactionalImpl;
import com.backend.playlistApp.infra.web.exception.GlobalExceptionHandler;
import com.backend.playlistApp.infra.web.music.mapper.MusicDtoMapper;
import com.backend.playlistApp.infra.web.playlist.mapper.PlayListDtoMapper;
import com.backend.playlistApp.infra.web.playlist.mapper.PlayListExportMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static com.backend.playlistApp.support.Fixtures.morceau;
import static com.backend.playlistApp.support.Fixtures.playlist;
import static org.hamcrest.Matchers.nullValue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class PlayListControllerTest {

    @Mock
    private PlayListTransactional playListTransactional;

    private final Music first = morceau("First", "Artist A", "Rock");
    private final Music second = morceau("Second", "Artist B", "Pop");
    private final PlayList playlist = playlist(first, second);

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        MusicDtoMapper musicMapper = new MusicDtoMapper();
        PlayListController controller = new PlayListController(
                playListTransactional, new PlayListDtoMapper(), musicMapper,
                new PlayListExportMapper(musicMapper));
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void createsPlaylistr() throws Exception {
        PlayList created = PlayList.createPlayList(
                playlist.id(), "Road trip", null, List.of());
        when(playListTransactional.create("Road trip", null)).thenReturn(created);

        mockMvc.perform(post("/api/playlists")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Road trip"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(created.id().value().toString()))
                .andExpect(jsonPath("$.name").value("Road trip"))
                .andExpect(jsonPath("$.description").value(nullValue()))
                .andExpect(jsonPath("$.musicIds").isEmpty());
    }

    @Test
    void listsPlaylists() throws Exception {
        PlayList empty = playlist();
        when(playListTransactional.getAll()).thenReturn(List.of(playlist, empty));

        mockMvc.perform(get("/api/playlists"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(playlist.id().value().toString()))
                .andExpect(jsonPath("$[1].id").value(empty.id().value().toString()));
    }

    @Test
    void getsPlaylistKeepingMusicOrder() throws Exception {
        when(playListTransactional.get(playlist.id())).thenReturn(playlist);

        mockMvc.perform(get("/api/playlists/{id}", playlist.id().value()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(playlist.id().value().toString()))
                .andExpect(jsonPath("$.name").value(playlist.name()))
                .andExpect(jsonPath("$.description").value(playlist.description()))
                .andExpect(jsonPath("$.musicIds.length()").value(2))
                .andExpect(jsonPath("$.musicIds[0]").value(first.id().value().toString()))
                .andExpect(jsonPath("$.musicIds[1]").value(second.id().value().toString()));
    }

    @ParameterizedTest
    @ValueSource(strings = {"/{id}", "/{id}/metadata"})
    void updatesMetadata(String route) throws Exception {
        playlist.updatePlayListNameAndDescription("Updated", null);
        when(playListTransactional.updateMetadata(playlist.id(), "Updated", null)).thenReturn(playlist);

        mockMvc.perform(put("/api/playlists" + route, playlist.id().value())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Updated"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(playlist.id().value().toString()))
                .andExpect(jsonPath("$.name").value("Updated"))
                .andExpect(jsonPath("$.description").value(nullValue()));
    }

    @Test
    void deletesPlaylistWithoutResponseBody() throws Exception {
        mockMvc.perform(delete("/api/playlists/{id}", playlist.id().value()))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        verify(playListTransactional).delete(playlist.id());
    }

    @Test
    void addsMusic() throws Exception {
        Music added = morceau("Third", "Artist C", "Jazz");
        playlist.addMusicToPlayList(added.id());
        when(playListTransactional.addMusic(playlist.id(), added.id())).thenReturn(playlist);

        mockMvc.perform(post("/api/playlists/{id}/musics", playlist.id().value())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"musicId":"%s"}
                                """.formatted(added.id().value())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.musicIds.length()").value(3))
                .andExpect(jsonPath("$.musicIds[0]").value(first.id().value().toString()))
                .andExpect(jsonPath("$.musicIds[1]").value(second.id().value().toString()))
                .andExpect(jsonPath("$.musicIds[2]").value(added.id().value().toString()));
    }

    @Test
    void removesMusic() throws Exception {
        playlist.removeMusicFromPlayList(first.id());
        when(playListTransactional.removeMusic(playlist.id(), first.id())).thenReturn(playlist);

        mockMvc.perform(delete("/api/playlists/{id}/musics/{musicId}",
                        playlist.id().value(), first.id().value()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.musicIds.length()").value(1))
                .andExpect(jsonPath("$.musicIds[0]").value(second.id().value().toString()));
    }

    @Test
    void reordersMusic() throws Exception {
        playlist.reorder(List.of(second.id(), first.id()));
        when(playListTransactional.reorder(playlist.id(), List.of(second.id(), first.id())))
                .thenReturn(playlist);

        mockMvc.perform(put("/api/playlists/{id}/musics/order", playlist.id().value())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"musicIds":["%s","%s"]}
                                """.formatted(second.id().value(), first.id().value())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.musicIds.length()").value(2))
                .andExpect(jsonPath("$.musicIds[0]").value(second.id().value().toString()))
                .andExpect(jsonPath("$.musicIds[1]").value(first.id().value().toString()));
    }

    @ParameterizedTest
    @CsvSource({"random, RANDOM", "smart, SMART"})
    void shufflesWithNoStoreHeader(String mode, ShuffleMode expectedMode) throws Exception {
        when(playListTransactional.shuffle(playlist.id(), expectedMode)).thenReturn(List.of(second, first));

        mockMvc.perform(get("/api/playlists/{id}/shuffle", playlist.id().value())
                        .param("mode", mode))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CACHE_CONTROL, "no-store"))
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(second.id().value().toString()))
                .andExpect(jsonPath("$[1].id").value(first.id().value().toString()));
    }

    @Test
    void usesRandomShuffleByDefault() throws Exception {
        when(playListTransactional.shuffle(playlist.id(), ShuffleMode.RANDOM)).thenReturn(List.of(first));

        mockMvc.perform(get("/api/playlists/{id}/shuffle", playlist.id().value()))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CACHE_CONTROL, "no-store"))
                .andExpect(jsonPath("$[0].id").value(first.id().value().toString()));
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 50})
    void acceptsRecommendationLimit(int limit) throws Exception {
        when(playListTransactional.recommend(playlist.id(), limit)).thenReturn(List.of(second));

        mockMvc.perform(get("/api/playlists/{id}/recommendations", playlist.id().value())
                        .param("limit", Integer.toString(limit)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(second.id().value().toString()));
    }

    @Test
    void usesDefaultRecommendationLimit() throws Exception {
        when(playListTransactional.recommend(playlist.id(), 10)).thenReturn(List.of());

        mockMvc.perform(get("/api/playlists/{id}/recommendations", playlist.id().value()))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }


    @Test
    void exportsJsonAttachment() throws Exception {
        when(playListTransactional.export(playlist.id())).thenReturn(new PlayListExportResult(
                playlist.name(), playlist.description(), List.of(second, first)));

        mockMvc.perform(get("/api/playlists/{id}/export", playlist.id().value())
                        .param("format", "json"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"playlist.json\""))
                .andExpect(jsonPath("$.name").value(playlist.name()))
                .andExpect(jsonPath("$.description").value(playlist.description()))
                .andExpect(jsonPath("$.musics.length()").value(2))
                .andExpect(jsonPath("$.musics[0].id").value(second.id().value().toString()))
                .andExpect(jsonPath("$.musics[1].id").value(first.id().value().toString()));
    }

    @Test
    void exportsM3uAttachment() throws Exception {
        when(playListTransactional.export(playlist.id())).thenReturn(new PlayListExportResult(
                playlist.name(), playlist.description(), List.of(second, first)));
        String expected = "#EXTM3U\n"
                + "#EXTINF:-1,Artist B - Second\n" + second.audioUrl() + "\n"
                + "#EXTINF:-1,Artist A - First\n" + first.audioUrl() + "\n";

        mockMvc.perform(get("/api/playlists/{id}/export", playlist.id().value())
                        .param("format", "m3u"))
                .andExpect(status().isOk())
                .andExpect(content().contentType("audio/mpegurl;charset=UTF-8"))
                .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"playlist.m3u\""))
                .andExpect(content().string(expected));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "unknown"})
    void rejectsInvalidExportFormat(String format) throws Exception {
        mockMvc.perform(get("/api/playlists/{id}/export", playlist.id().value())
                        .param("format", format))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        verifyNoInteractions(playListTransactional);
    }

    @Test
    void rejectsMissingExportFormat() throws Exception {
        mockMvc.perform(get("/api/playlists/{id}/export", playlist.id().value()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        verifyNoInteractions(playListTransactional);
    }

    @ParameterizedTest
    @ValueSource(strings = {"{}", "{\"name\":\" \"}"})
    void rejectsInvalidPlaylist(String body) throws Exception {
        mockMvc.perform(post("/api/playlists")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors").isNotEmpty());

        verifyNoInteractions(playListTransactional);
    }

    @Test
    void rejectsMissingMusicId() throws Exception {
        mockMvc.perform(post("/api/playlists/{id}/musics", playlist.id().value())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors").isNotEmpty());

        verifyNoInteractions(playListTransactional);
    }


    @Test
    void returnsNotFoundForMissingPlaylist() throws Exception {
        when(playListTransactional.get(playlist.id()))
                .thenThrow(new RessourceNotFoundException("Playlist not found"));

        mockMvc.perform(get("/api/playlists/{id}", playlist.id().value()))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail").value("Playlist not found"));
    }
}
