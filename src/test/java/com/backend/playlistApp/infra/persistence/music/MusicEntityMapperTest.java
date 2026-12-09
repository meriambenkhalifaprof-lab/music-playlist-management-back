package com.backend.playlistApp.infra.persistence.music;

import com.backend.playlistApp.domain.music.Music;
import org.junit.jupiter.api.Test;

import static com.backend.playlistApp.support.Fixtures.morceau;
import static org.assertj.core.api.Assertions.assertThat;

class MusicEntityMapperTest {

    private final MusicEntityMapper mapper = new MusicEntityMapper();

    @Test
    void mapsEntityToDomain() {
        Music expected = morceau("Title", "Artist", "Rock");
        MusicEntity entity = new MusicEntity(
                expected.id().value(),
                expected.title(),
                expected.artist(),
                expected.genre(),
                expected.audioUrl().toString()
        );

        Music music = mapper.toDomain(entity);

        assertThat(music).usingRecursiveComparison().isEqualTo(expected);
    }

    @Test
    void mapsDomainToEntity() {
        Music music = morceau("Title", "Artist", "Rock");

        MusicEntity entity = mapper.toEntity(music);

        assertThat(entity)
                .extracting(
                        MusicEntity::getId,
                        MusicEntity::getTitle,
                        MusicEntity::getArtist,
                        MusicEntity::getGenre,
                        MusicEntity::getAudioUrl
                )
                .containsExactly(
                        music.id().value(),
                        music.title(),
                        music.artist(),
                        music.genre(),
                        music.audioUrl().toString()
                );
    }
}
