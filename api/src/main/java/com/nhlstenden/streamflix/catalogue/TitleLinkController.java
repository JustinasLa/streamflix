package com.nhlstenden.streamflix.catalogue;

import com.nhlstenden.streamflix.openapi.OpenApiConfiguration;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Title links", description = "Genres, viewing guidelines and qualities of a title")
@RestController
public class TitleLinkController
{
    private final TitleLinkService titleLinkService;

    public TitleLinkController(TitleLinkService titleLinkService)
    {
        this.titleLinkService = titleLinkService;
    }

    @Operation(summary = "List the genres of a title")
    @ApiResponse(responseCode = "200", description = "The genres, empty if there are none")
    @ApiResponse(responseCode = "400", description = "An id is not a positive number")
    @GetMapping(value = "/v1/titles/{titleId}/genres", produces = {
        MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE
    })
    public GenreList getGenres(@PathVariable @Positive int titleId)
    {
        return new GenreList(this.titleLinkService.getGenres(titleId));
    }

    @Operation(summary = "Link a genre to a title")
    @ApiResponse(responseCode = "204", description = "Linked")
    @ApiResponse(responseCode = "400", description = "Invalid id, or this genre does not exist")
    @ApiResponse(responseCode = "401", description = "No valid token")
    @ApiResponse(responseCode = "403", description = "Not a content manager")
    @ApiResponse(responseCode = "404", description = "Title not found")
    @ApiResponse(responseCode = "409", description = "Already linked to this title")
    @SecurityRequirement(name = OpenApiConfiguration.BEARER_SCHEME_NAME)
    @PutMapping(value = "/v1/titles/{titleId}/genres/{genreId}", produces = {
        MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE
    })
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void addGenre(@PathVariable @Positive int titleId, @PathVariable @Positive int genreId)
    {
        this.titleLinkService.addGenre(titleId, genreId);
    }

    @Operation(summary = "Unlink a genre from a title")
    @ApiResponse(responseCode = "204", description = "Unlinked")
    @ApiResponse(responseCode = "400", description = "An id is not a positive number")
    @ApiResponse(responseCode = "401", description = "No valid token")
    @ApiResponse(responseCode = "403", description = "Not a content manager")
    @ApiResponse(responseCode = "404", description = "This genre is not linked to the title")
    @SecurityRequirement(name = OpenApiConfiguration.BEARER_SCHEME_NAME)
    @DeleteMapping(value = "/v1/titles/{titleId}/genres/{genreId}", produces = {
        MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE
    })
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeGenre(@PathVariable @Positive int titleId, @PathVariable @Positive int genreId)
    {
        this.titleLinkService.removeGenre(titleId, genreId);
    }

    @Operation(summary = "List the viewing guidelines of a title")
    @ApiResponse(responseCode = "200", description = "The viewing guidelines, empty if there are none")
    @ApiResponse(responseCode = "400", description = "An id is not a positive number")
    @GetMapping(value = "/v1/titles/{titleId}/viewing-guidelines", produces = {
        MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE
    })
    public ViewingGuidelineList getViewingGuidelines(@PathVariable @Positive int titleId)
    {
        return new ViewingGuidelineList(this.titleLinkService.getViewingGuidelines(titleId));
    }

    @Operation(summary = "Link a viewing guideline to a title")
    @ApiResponse(responseCode = "204", description = "Linked")
    @ApiResponse(responseCode = "400", description = "Invalid id, or this viewing guideline does not exist")
    @ApiResponse(responseCode = "401", description = "No valid token")
    @ApiResponse(responseCode = "403", description = "Not a content manager")
    @ApiResponse(responseCode = "404", description = "Title not found")
    @ApiResponse(responseCode = "409", description = "Already linked to this title")
    @SecurityRequirement(name = OpenApiConfiguration.BEARER_SCHEME_NAME)
    @PutMapping(value = "/v1/titles/{titleId}/viewing-guidelines/{viewingGuidelineId}", produces = {
        MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE
    })
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void addViewingGuideline(
        @PathVariable @Positive int titleId,
        @PathVariable @Positive int viewingGuidelineId)
    {
        this.titleLinkService.addViewingGuideline(titleId, viewingGuidelineId);
    }

    @Operation(summary = "Unlink a viewing guideline from a title")
    @ApiResponse(responseCode = "204", description = "Unlinked")
    @ApiResponse(responseCode = "400", description = "An id is not a positive number")
    @ApiResponse(responseCode = "401", description = "No valid token")
    @ApiResponse(responseCode = "403", description = "Not a content manager")
    @ApiResponse(responseCode = "404", description = "This viewing guideline is not linked to the title")
    @SecurityRequirement(name = OpenApiConfiguration.BEARER_SCHEME_NAME)
    @DeleteMapping(value = "/v1/titles/{titleId}/viewing-guidelines/{viewingGuidelineId}", produces = {
        MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE
    })
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeViewingGuideline(
        @PathVariable @Positive int titleId,
        @PathVariable @Positive int viewingGuidelineId)
    {
        this.titleLinkService.removeViewingGuideline(titleId, viewingGuidelineId);
    }

    @Operation(summary = "List the qualities of a title")
    @ApiResponse(responseCode = "200", description = "The qualities, empty if there are none")
    @ApiResponse(responseCode = "400", description = "An id is not a positive number")
    @GetMapping(value = "/v1/titles/{titleId}/qualities", produces = {
        MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE
    })
    public QualityList getQualities(@PathVariable @Positive int titleId)
    {
        return new QualityList(this.titleLinkService.getQualities(titleId));
    }

    @Operation(summary = "Link a quality to a title")
    @ApiResponse(responseCode = "204", description = "Linked")
    @ApiResponse(responseCode = "400", description = "Invalid id, or this quality does not exist")
    @ApiResponse(responseCode = "401", description = "No valid token")
    @ApiResponse(responseCode = "403", description = "Not a content manager")
    @ApiResponse(responseCode = "404", description = "Title not found")
    @ApiResponse(responseCode = "409", description = "Already linked to this title")
    @SecurityRequirement(name = OpenApiConfiguration.BEARER_SCHEME_NAME)
    @PutMapping(value = "/v1/titles/{titleId}/qualities/{qualityId}", produces = {
        MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE
    })
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void addQuality(@PathVariable @Positive int titleId, @PathVariable @Positive int qualityId)
    {
        this.titleLinkService.addQuality(titleId, qualityId);
    }

    @Operation(summary = "Unlink a quality from a title")
    @ApiResponse(responseCode = "204", description = "Unlinked")
    @ApiResponse(responseCode = "400", description = "An id is not a positive number")
    @ApiResponse(responseCode = "401", description = "No valid token")
    @ApiResponse(responseCode = "403", description = "Not a content manager")
    @ApiResponse(responseCode = "404", description = "This quality is not linked to the title")
    @SecurityRequirement(name = OpenApiConfiguration.BEARER_SCHEME_NAME)
    @DeleteMapping(value = "/v1/titles/{titleId}/qualities/{qualityId}", produces = {
        MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE
    })
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeQuality(@PathVariable @Positive int titleId, @PathVariable @Positive int qualityId)
    {
        this.titleLinkService.removeQuality(titleId, qualityId);
    }
}
