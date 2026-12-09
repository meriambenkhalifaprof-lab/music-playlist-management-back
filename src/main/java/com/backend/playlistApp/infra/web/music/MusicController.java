package com.backend.playlistApp.infra.web.music;

import com.backend.playlistApp.infra.transaction.PlayListTransactional;
import com.backend.playlistApp.infra.web.music.dto.MusicResponse;
import com.backend.playlistApp.infra.web.music.mapper.MusicDtoMapper;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/musics")
public class MusicController {


    private final PlayListTransactional playListTransactional;
    private final MusicDtoMapper mapper;

    public MusicController(PlayListTransactional playListTransactional, MusicDtoMapper mapper) {
        this.playListTransactional = playListTransactional;
        this.mapper = mapper;
    }

    @GetMapping
    public List<MusicResponse> getAll() {
        return mapper.toResponses(playListTransactional.listMusics());
    }
}
