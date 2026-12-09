package com.backend.playlistApp.infra.web.player;

import com.backend.playlistApp.domain.playlist.PlayListId;
import com.backend.playlistApp.domain.playlist.player.Player;
import com.backend.playlistApp.infra.transaction.PlayListTransactional;
import com.backend.playlistApp.infra.web.player.dto.PlayerStateResponse;
import com.backend.playlistApp.infra.web.player.mapper.PlayerStateMapper;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/player")
public class PlayerController {

    private final Player player;
    private final PlayListTransactional playListTransactional;
    private final PlayerStateMapper mapper;

    public PlayerController(Player player, PlayListTransactional playListTransactional, PlayerStateMapper mapper) {
        this.player = player;
        this.playListTransactional = playListTransactional;
        this.mapper = mapper;
    }

    @GetMapping
    public PlayerStateResponse state() {
        return mapper.toResponse(player.playerState());
    }

    @PostMapping("/play/{id}")
    public PlayerStateResponse play(@PathVariable("id") UUID id) {
        return mapper.toResponse(playListTransactional.play(new PlayListId(id)));
    }

    @PostMapping("/pause")
    public PlayerStateResponse pause() {
        return mapper.toResponse(player.pause());
    }

    @PostMapping("/resume")
    public PlayerStateResponse resume() {
        return mapper.toResponse(player.resume());
    }

    @PostMapping("/next")
    public PlayerStateResponse next() {
        return mapper.toResponse(player.next());
    }

    @PostMapping("/stop")
    public PlayerStateResponse stop() {
        return mapper.toResponse(player.stop());
    }
}
