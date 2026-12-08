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
public class SeasonController
{
    private final SeasonService seasonService;

    public SeasonController(SeasonService seasonService)
    {
        this.seasonService = seasonService;
    }

    @GetMapping(value = "/v1/titles/{titleId}/seasons", produces = {
        MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE
    })
    public SeasonList getSeasons(@PathVariable @Positive int titleId)
    {
        return new SeasonList(this.seasonService.getSeasonsByTitle(titleId));
    }

    @GetMapping(value = "/v1/seasons/{id}", produces = {
        MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE
    })
    public Season getSeason(@PathVariable @Positive int id)
    {
        return this.seasonService.getSeason(id);
    }

    @PostMapping(
        value = "/v1/titles/{titleId}/seasons",
        consumes = {
            MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE
        },
        produces = {
            MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE
        })
    public ResponseEntity<Season> addSeason(
        @PathVariable @Positive int titleId,
        @Valid @RequestBody SeasonRequest request)
    {
        Season createdSeason = this.seasonService.addSeason(titleId, request.getSeasonNumber());
        URI location = URI.create("/v1/seasons/" + createdSeason.getId());

        return ResponseEntity.created(location).body(createdSeason);
    }

    @PutMapping(
        value = "/v1/seasons/{id}",
        consumes = {
            MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE
        },
        produces = {
            MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE
        })
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void updateSeason(
        @PathVariable @Positive int id,
        @Valid @RequestBody SeasonRequest request)
    {
        this.seasonService.updateSeason(id, request.getSeasonNumber());
    }

    @DeleteMapping(value = "/v1/seasons/{id}", produces = {
        MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE
    })
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteSeason(@PathVariable @Positive int id)
    {
        this.seasonService.deleteSeason(id);
    }
}
