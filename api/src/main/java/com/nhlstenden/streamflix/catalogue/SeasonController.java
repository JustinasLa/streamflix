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

@Tag(name = "Seasons", description = "Seasons of a series")
@RestController
public class SeasonController
{
    private final SeasonService seasonService;

    public SeasonController(SeasonService seasonService)
    {
        this.seasonService = seasonService;
    }

    @Operation(summary = "List the seasons of a title")
    @ApiResponse(responseCode = "200", description = "The seasons, empty if there are none")
    @ApiResponse(responseCode = "400", description = "An id is not a positive number")
    @GetMapping(value = "/v1/titles/{titleId}/seasons", produces = {
        MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE
    })
    public SeasonList getSeasons(@PathVariable @Positive int titleId)
    {
        return new SeasonList(this.seasonService.getSeasonsByTitle(titleId));
    }

    @Operation(summary = "Get one season")
    @ApiResponse(responseCode = "200", description = "The season")
    @ApiResponse(responseCode = "400", description = "An id is not a positive number")
    @ApiResponse(responseCode = "404", description = "Season not found")
    @GetMapping(value = "/v1/seasons/{id}", produces = {
        MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE
    })
    public Season getSeason(@PathVariable @Positive int id)
    {
        return this.seasonService.getSeason(id);
    }

    @Operation(summary = "Add a season to a series")
    @ApiResponse(responseCode = "201", description = "Season created, the Location header holds its URL")
    @ApiResponse(responseCode = "400", description = "Invalid season number, or the title is not a series")
    @ApiResponse(responseCode = "401", description = "No valid token")
    @ApiResponse(responseCode = "403", description = "Not a content manager")
    @ApiResponse(responseCode = "404", description = "Title not found")
    @ApiResponse(responseCode = "409", description = "This series already has a season with this number")
    @SecurityRequirement(name = OpenApiConfiguration.BEARER_SCHEME_NAME)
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

    @Operation(summary = "Change a season number")
    @ApiResponse(responseCode = "204", description = "Season changed")
    @ApiResponse(responseCode = "400", description = "Invalid id or season number")
    @ApiResponse(responseCode = "401", description = "No valid token")
    @ApiResponse(responseCode = "403", description = "Not a content manager")
    @ApiResponse(responseCode = "404", description = "Season not found")
    @ApiResponse(responseCode = "409", description = "This series already has a season with this number")
    @SecurityRequirement(name = OpenApiConfiguration.BEARER_SCHEME_NAME)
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

    @Operation(summary = "Delete a season with its episodes")
    @ApiResponse(responseCode = "204", description = "Season deleted")
    @ApiResponse(responseCode = "400", description = "An id is not a positive number")
    @ApiResponse(responseCode = "401", description = "No valid token")
    @ApiResponse(responseCode = "403", description = "Not a content manager")
    @ApiResponse(responseCode = "404", description = "Season not found")
    @ApiResponse(responseCode = "409", description = "Season has been watched, so it can't be deleted")
    @SecurityRequirement(name = OpenApiConfiguration.BEARER_SCHEME_NAME)
    @DeleteMapping(value = "/v1/seasons/{id}", produces = {
        MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE
    })
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteSeason(@PathVariable @Positive int id)
    {
        this.seasonService.deleteSeason(id);
    }
}
