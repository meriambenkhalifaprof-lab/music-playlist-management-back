package com.backend.playlistApp.infra.web.playlist;

import com.backend.playlistApp.domain.music.MusicId;
import com.backend.playlistApp.domain.playlist.PlayListId;
import com.backend.playlistApp.infra.transaction.PlayListTransactional;
import com.backend.playlistApp.infra.web.music.dto.MusicResponse;
import com.backend.playlistApp.infra.web.music.mapper.MusicDtoMapper;
import com.backend.playlistApp.infra.web.playlist.dto.AddMusicRequest;
import com.backend.playlistApp.infra.web.playlist.dto.PlayListRequest;
import com.backend.playlistApp.infra.web.playlist.dto.PlayListResponse;
import com.backend.playlistApp.infra.web.playlist.dto.ReorderMusicsRequest;
import com.backend.playlistApp.infra.web.playlist.mapper.PlayListDtoMapper;
import com.backend.playlistApp.infra.web.playlist.mapper.PlayListExportMapper;
import jakarta.validation.Valid;

import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@RestController
@RequestMapping("/api/playlists")
public class PlayListController {


    private final PlayListTransactional playListTransactional;
    private final PlayListDtoMapper playListDtoMapper;
    private final MusicDtoMapper musicDtoMapper;
    private final PlayListExportMapper playListExportMapper;

    public PlayListController(PlayListTransactional playListTransactional,
                              PlayListDtoMapper playListDtoMapper,
                              MusicDtoMapper musicDtoMapper,
                              PlayListExportMapper playListExportMapper) {
        this.playListTransactional = playListTransactional;
        this.playListDtoMapper = playListDtoMapper;
        this.musicDtoMapper = musicDtoMapper;
        this.playListExportMapper = playListExportMapper;
    }

    @PostMapping
    public ResponseEntity<PlayListResponse> create(@Valid @RequestBody PlayListRequest request) {
        PlayListResponse response = playListDtoMapper.toResponse(
                playListTransactional.create(request.name(), request.description()));
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(response.id())
                .toUri();
        return ResponseEntity.created(location).body(response);
    }

    @GetMapping
    public List<PlayListResponse> getAll() {
        return playListDtoMapper.toResponses(playListTransactional.getAll());
    }

    @GetMapping("/{id}")
    public PlayListResponse get(@PathVariable("id") UUID id) {
        return playListDtoMapper.toResponse(playListTransactional.get(new PlayListId(id)));
    }

    @PutMapping({"/{id}", "/{id}/metadata"})
    public PlayListResponse updateMetadata(@PathVariable("id") UUID id,
                                           @Valid @RequestBody PlayListRequest request) {
        return playListDtoMapper.toResponse(
                playListTransactional.updateMetadata(new PlayListId(id), request.name(), request.description()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") UUID id) {
        playListTransactional.delete(new PlayListId(id));
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/musics")
    public PlayListResponse addMusic(@PathVariable("id") UUID id, @Valid @RequestBody AddMusicRequest request) {
        return playListDtoMapper.toResponse(
                playListTransactional.addMusic(new PlayListId(id), new MusicId(request.musicId())));
    }

    @DeleteMapping("/{id}/musics/{musicId}")
    public PlayListResponse removeMusic(@PathVariable("id") UUID id, @PathVariable("musicId") UUID musicId) {
        return playListDtoMapper.toResponse(
                playListTransactional.removeMusic(new PlayListId(id), new MusicId(musicId)));
    }

    @PutMapping("/{id}/musics/order")
    public PlayListResponse reorder(@PathVariable("id") UUID id, @Valid @RequestBody ReorderMusicsRequest request) {
        return playListDtoMapper.toResponse(
                playListTransactional.reorder(new PlayListId(id), playListDtoMapper.toMusicIds(request.musicIds())));
    }

    @GetMapping("/{id}/shuffle")
    public ResponseEntity<List<MusicResponse>> shuffle(@PathVariable("id") UUID id,
                                                       @RequestParam(name = "mode", defaultValue = "random") String mode) {
        List<MusicResponse> musics = musicDtoMapper.toResponses(
                playListTransactional.shuffle(new PlayListId(id), playListDtoMapper.toShuffleMode(mode)));
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(musics);
    }

    @GetMapping("/{id}/recommendations")
    public List<MusicResponse> recommend(@PathVariable("id") UUID id,
                                         @RequestParam(name = "limit", defaultValue = "10") int limit) {
        if (limit < 1 || limit > 50) {
            throw new IllegalArgumentException("limit must be between 1 and 50");
        }
        return musicDtoMapper.toResponses(playListTransactional.recommend(new PlayListId(id), limit));
    }

    @GetMapping("/{id}/export")
    public ResponseEntity<Object> export(@PathVariable("id") UUID id, @RequestParam(name = "format", required = false) String format) {
        if (format == null || format.isBlank()) {
            throw new IllegalArgumentException("Export format is required");
        }
        String normalizedFormat = format.strip().toLowerCase(Locale.ROOT);
        return switch (normalizedFormat) {
            case "json" -> exportResponse("playlist.json", MediaType.APPLICATION_JSON,
                    playListExportMapper.toJson(playListTransactional.export(new PlayListId(id))));
            case "m3u" -> exportResponse("playlist.m3u",
                    new MediaType("audio", "mpegurl", StandardCharsets.UTF_8),
                    playListExportMapper.toM3u(playListTransactional.export(new PlayListId(id))));
            default -> throw new IllegalArgumentException("Unknown export format: " + normalizedFormat);
        };
    }

    private ResponseEntity<Object> exportResponse(String fileName, MediaType mediaType, Object body) {
        return ResponseEntity.ok()
                .contentType(mediaType)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
                .body(body);
    }
}
