package com.backend.playlistApp.infra.web.playlist.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;
import java.util.UUID;

public record CreateRecommendPlayRequest(
        @NotBlank @Size(max = 255) String name,
        String description,
        @NotEmpty List<@NotNull UUID> musicIds,
        @Min(1) @Max(50) Integer limit
) {
    public CreateRecommendPlayRequest {
        limit = limit == null ? 10 : limit;
    }
}
