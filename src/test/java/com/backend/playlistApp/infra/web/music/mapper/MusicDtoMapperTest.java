package com.backend.playlistApp.infra.web.music.mapper;

import com.backend.playlistApp.domain.music.Music;
import com.backend.playlistApp.infra.web.music.dto.MusicResponse;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.backend.playlistApp.support.Fixtures.morceau;
import static org.assertj.core.api.Assertions.assertThat;

class MusicDtoMapperTest {

    private final MusicDtoMapper mapper = new MusicDtoMapper();

    @Test
    void mapsAllMusicFieldsToResponse() {
        Music music = morceau("Title", "Artist", "Rock");

        MusicResponse response = mapper.toResponse(music);

        assertThat(response).isEqualTo(new MusicResponse(
                music.id().value(), "Title", "Artist", "Rock",
                music.audioUrl().toString()));
    }

    @Test
    void mapsMusicListKeepingOrder() {
        Music first = morceau("First", "Artist A", "Rock");
        Music second = morceau("Second", "Artist B", "Pop");

        List<MusicResponse> responses = mapper.toResponses(List.of(second, first));

        assertThat(responses).extracting(MusicResponse::id)
                .containsExactly(second.id().value(), first.id().value());
    }

    @Test
    void mapsEmptyMusicList() {
        List<MusicResponse> responses = mapper.toResponses(List.of());

        assertThat(responses).isEmpty();
    }
}
