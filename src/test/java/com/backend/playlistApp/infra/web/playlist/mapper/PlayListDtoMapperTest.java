package com.backend.playlistApp.infra.web.playlist.mapper;

import com.backend.playlistApp.domain.music.Music;
import com.backend.playlistApp.domain.music.MusicId;
import com.backend.playlistApp.domain.playlist.PlayList;
import com.backend.playlistApp.domain.playlist.shuffle.ShuffleMode;
import com.backend.playlistApp.infra.web.playlist.dto.PlayListResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static com.backend.playlistApp.support.Fixtures.morceau;
import static com.backend.playlistApp.support.Fixtures.playlist;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

class PlayListDtoMapperTest {

    private final PlayListDtoMapper mapper = new PlayListDtoMapper();

    @Test
    void mapsPlaylistFieldsKeepingMusicOrder() {
        Music first = morceau("First", "Artist A", "Rock");
        Music second = morceau("Second", "Artist B", "Pop");
        PlayList playlist = playlist(second, first);

        PlayListResponse response = mapper.toResponse(playlist);

        assertThat(response).isEqualTo(new PlayListResponse(
                playlist.id().value(), playlist.name(), playlist.description(),
                List.of(second.id().value(), first.id().value())));
    }

    @Test
    void mapsEmptyPlaylistWithNoDescription() {
        PlayList playlist = playlist();
        playlist.updatePlayListNameAndDescription("Empty playlist", null);

        PlayListResponse response = mapper.toResponse(playlist);

        assertThat(response.id()).isEqualTo(playlist.id().value());
        assertThat(response.name()).isEqualTo("Empty playlist");
        assertThat(response.description()).isNull();
        assertThat(response.musicIds()).isEmpty();
    }

    @Test
    void mapsPlaylistListKeepingOrder() {
        PlayList first = playlist();
        PlayList second = playlist();

        List<PlayListResponse> responses = mapper.toResponses(List.of(second, first));

        assertThat(responses).extracting(PlayListResponse::id)
                .containsExactly(second.id().value(), first.id().value());
    }

    @Test
    void mapsEmptyPlaylistList() {
        List<PlayListResponse> responses = mapper.toResponses(List.of());

        assertThat(responses).isEmpty();
    }

    @Test
    void convertsMusicIdsKeepingOrder() {
        Music first = morceau("First", "Artist A", "Rock");
        Music second = morceau("Second", "Artist B", "Pop");

        List<MusicId> ids = mapper.toMusicIds(
                List.of(second.id().value(), first.id().value()));

        assertThat(ids).containsExactly(second.id(), first.id());
    }

    @Test
    void convertsEmptyMusicIdList() {
        List<MusicId> ids = mapper.toMusicIds(List.of());

        assertThat(ids).isEmpty();
    }

    @ParameterizedTest
    @CsvSource({
            "random, RANDOM",
            "' RANDOM ', RANDOM",
            "smart, SMART",
            "' SmArT ', SMART"
    })
    void normalizesShuffleMode(String input, ShuffleMode expected) {
        ShuffleMode mode = mapper.toShuffleMode(input);

        assertThat(mode).isEqualTo(expected);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t", "unknown"})
    void rejectsInvalidShuffleMode(String input) {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> mapper.toShuffleMode(input));
    }
}
