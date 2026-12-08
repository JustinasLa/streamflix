package com.nhlstenden.streamflix.catalogue;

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

@RestController
public class EpisodeController
{
    private final EpisodeService episodeService;

    public EpisodeController(EpisodeService episodeService)
    {
        this.episodeService = episodeService;
    }

    @GetMapping(value = "/v1/seasons/{seasonId}/episodes", produces = {
        MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE
    })
    public EpisodeList getEpisodes(@PathVariable @Positive int seasonId)
    {
        return new EpisodeList(this.episodeService.getEpisodesBySeason(seasonId));
    }

    @GetMapping(value = "/v1/episodes/{id}", produces = {
        MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE
    })
    public Episode getEpisode(@PathVariable @Positive int id)
    {
        return this.episodeService.getEpisode(id);
    }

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

    @DeleteMapping(value = "/v1/episodes/{id}", produces = {
        MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE
    })
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteEpisode(@PathVariable @Positive int id)
    {
        this.episodeService.deleteEpisode(id);
    }
}
