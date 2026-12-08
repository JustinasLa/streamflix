package com.nhlstenden.streamflix.catalogue;

import com.nhlstenden.streamflix.openapi.OpenApiConfiguration;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import java.net.URI;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Episodes", description = "Episodes of a season")
@RestController
public class EpisodeController
{
    private final EpisodeService episodeService;

    public EpisodeController(EpisodeService episodeService)
    {
        this.episodeService = episodeService;
    }

    @Operation(summary = "List the episodes of a season")
    @ApiResponse(responseCode = "200", description = "The episodes, empty if there are none")
    @ApiResponse(responseCode = "400", description = "An id is not a positive number")
    @GetMapping(value = "/v1/seasons/{seasonId}/episodes", produces = {
        MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE
    })
    public EpisodeList getEpisodes(@PathVariable @Positive int seasonId)
    {
        return new EpisodeList(this.episodeService.getEpisodesBySeason(seasonId));
    }

    @Operation(summary = "Get one episode")
    @ApiResponse(responseCode = "200", description = "The episode")
    @ApiResponse(responseCode = "400", description = "An id is not a positive number")
    @ApiResponse(responseCode = "404", description = "Episode not found")
    @GetMapping(value = "/v1/episodes/{id}", produces = {
        MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE
    })
    public Episode getEpisode(@PathVariable @Positive int id)
    {
        return this.episodeService.getEpisode(id);
    }

    @Operation(summary = "Add an episode to a season")
    @ApiResponse(responseCode = "201", description = "Episode created, the Location header holds its URL")
    @ApiResponse(responseCode = "400", description = "Invalid episode number, name or duration")
    @ApiResponse(responseCode = "401", description = "No valid token")
    @ApiResponse(responseCode = "403", description = "Not a content manager")
    @ApiResponse(responseCode = "404", description = "Season not found")
    @ApiResponse(responseCode = "409", description = "This season already has an episode with this number")
    @SecurityRequirement(name = OpenApiConfiguration.BEARER_SCHEME_NAME)
    @PostMapping(
        value = "/v1/seasons/{seasonId}/episodes",
        consumes = {
            MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE
        },
        produces = {
            MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE
        })
    public ResponseEntity<Episode> addEpisode(
        @PathVariable @Positive int seasonId,
        @Valid @RequestBody EpisodeRequest request)
    {
        Episode createdEpisode = this.episodeService.addEpisode(
            seasonId,
            request.getEpisodeNumber(),
            request.getName(),
            request.getDurationMinutes());
        URI location = URI.create("/v1/episodes/" + createdEpisode.getId());

        return ResponseEntity.created(location).body(createdEpisode);
    }

    @Operation(summary = "Change an episode")
    @ApiResponse(responseCode = "204", description = "Episode changed")
    @ApiResponse(responseCode = "400", description = "Invalid id, episode number, name or duration")
    @ApiResponse(responseCode = "401", description = "No valid token")
    @ApiResponse(responseCode = "403", description = "Not a content manager")
    @ApiResponse(responseCode = "404", description = "Episode not found")
    @ApiResponse(responseCode = "409", description = "This season already has an episode with this number")
    @SecurityRequirement(name = OpenApiConfiguration.BEARER_SCHEME_NAME)
    @PutMapping(
        value = "/v1/episodes/{id}",
        consumes = {
            MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE
        },
        produces = {
            MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE
        })
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void updateEpisode(
        @PathVariable @Positive int id,
        @Valid @RequestBody EpisodeRequest request)
    {
        this.episodeService.updateEpisode(
            id,
            request.getEpisodeNumber(),
            request.getName(),
            request.getDurationMinutes());
    }

    @Operation(summary = "Delete an episode")
    @ApiResponse(responseCode = "204", description = "Episode deleted")
    @ApiResponse(responseCode = "400", description = "An id is not a positive number")
    @ApiResponse(responseCode = "401", description = "No valid token")
    @ApiResponse(responseCode = "403", description = "Not a content manager")
    @ApiResponse(responseCode = "404", description = "Episode not found")
    @ApiResponse(responseCode = "409", description = "Episode has been watched, so it can't be deleted")
    @SecurityRequirement(name = OpenApiConfiguration.BEARER_SCHEME_NAME)
    @DeleteMapping(value = "/v1/episodes/{id}", produces = {
        MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE
    })
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteEpisode(@PathVariable @Positive int id)
    {
        this.episodeService.deleteEpisode(id);
    }
}
