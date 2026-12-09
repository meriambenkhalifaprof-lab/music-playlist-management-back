package com.backend.playlistApp.infra.persistence.playlist;

import com.backend.playlistApp.domain.music.Music;
import com.backend.playlistApp.domain.playlist.PlayList;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.backend.playlistApp.support.Fixtures.morceau;
import static com.backend.playlistApp.support.Fixtures.playlist;
import static org.assertj.core.api.Assertions.assertThat;

class PlayListEntityMapperTest {

    private final PlayListEntityMapper mapper = new PlayListEntityMapper();
    private final Music first = morceau("First", "Artist A", "Rock");
    private final Music second = morceau("Second", "Artist B", "Pop");

    @Test
    void mapsEntityToDomainKeepingMusicOrder() {
        PlayList expected = playlist(second, first);
        PlayListEntity entity = new PlayListEntity(expected.id().value());
        entity.setName(expected.name());
        entity.setDescription(expected.description());
        entity.replaceMusicIds(List.of(second.id().value(), first.id().value()));

        PlayList result = mapper.toDomain(entity);

        assertThat(result).usingRecursiveComparison().isEqualTo(expected);
    }

    @Test
    void mapsDomainToEntityKeepingMusicOrder() {
        PlayList playlist = playlist(second, first);

        PlayListEntity entity = mapper.toEntity(playlist);

        assertThat(entity.getId()).isEqualTo(playlist.id().value());
        assertThat(entity.getName()).isEqualTo(playlist.name());
        assertThat(entity.getDescription()).isEqualTo(playlist.description());
        assertThat(entity.getMusicIds())
                .containsExactly(second.id().value(), first.id().value());
    }

    @Test
    void updatesExistingEntityReplacingMusicIds() {
        PlayList original = playlist(first, second);
        PlayListEntity entity = mapper.toEntity(original);
        PlayList updated = PlayList.createPlayList(
                original.id(), "Updated", null, List.of(second.id()));

        mapper.updateEntity(updated, entity);

        assertThat(entity.getId()).isEqualTo(original.id().value());
        assertThat(entity.getName()).isEqualTo("Updated");
        assertThat(entity.getDescription()).isNull();
        assertThat(entity.getMusicIds()).containsExactly(second.id().value());
    }

    @Test
    void mapsEmptyEntityWithNoDescription() {
        PlayListEntity entity = new PlayListEntity(playlist().id().value());
        entity.setName("Empty playlist");

        PlayList result = mapper.toDomain(entity);

        assertThat(result.id().value()).isEqualTo(entity.getId());
        assertThat(result.name()).isEqualTo("Empty playlist");
        assertThat(result.description()).isNull();
        assertThat(result.listOfMusicId()).isEmpty();
    }
}
