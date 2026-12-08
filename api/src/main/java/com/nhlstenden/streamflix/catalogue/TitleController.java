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

@Tag(name = "Titles", description = "Films and series")
@RestController
public class TitleController
{
    private final TitleService titleService;

    public TitleController(TitleService titleService)
    {
        this.titleService = titleService;
    }

    @Operation(summary = "List all titles")
    @ApiResponse(responseCode = "200", description = "All titles")
    @GetMapping(value = "/v1/titles", produces = {
        MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE
    })
    public TitleList getTitles()
    {
        return new TitleList(this.titleService.getAllTitles());
    }

    @Operation(summary = "Get one title")
    @ApiResponse(responseCode = "200", description = "The title")
    @ApiResponse(responseCode = "400", description = "An id is not a positive number")
    @ApiResponse(responseCode = "404", description = "Title not found")
    @GetMapping(value = "/v1/titles/{id}", produces = {
        MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE
    })
    public Title getTitle(@PathVariable @Positive int id)
    {
        return this.titleService.getTitle(id);
    }

    @Operation(summary = "Add a film or series")
    @ApiResponse(responseCode = "201", description = "Title created, the Location header holds its URL")
    @ApiResponse(responseCode = "400", description = "Invalid name, type, duration or age classification")
    @ApiResponse(responseCode = "401", description = "No valid token")
    @ApiResponse(responseCode = "403", description = "Not a content manager")
    @ApiResponse(responseCode = "409", description = "Another title already uses this TVmaze id")
    @SecurityRequirement(name = OpenApiConfiguration.BEARER_SCHEME_NAME)
    @PostMapping(
        value = "/v1/titles",
        consumes = {
            MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE
        },
        produces = {
            MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE
        })
    public ResponseEntity<Title> addTitle(@Valid @RequestBody TitleCreationRequest request)
    {
        Title createdTitle = this.titleService.addTitle(
            request.getName(),
            request.getType(),
            request.getAgeClassificationId(),
            request.getDurationMinutes(),
            request.getTvmazeId());

        URI location = URI.create("/v1/titles/" + createdTitle.getId());

        return ResponseEntity.created(location).body(createdTitle);
    }

    @Operation(summary = "Change a title")
    @ApiResponse(responseCode = "204", description = "Title changed")
    @ApiResponse(responseCode = "400", description = "Invalid id, name, duration or age classification")
    @ApiResponse(responseCode = "401", description = "No valid token")
    @ApiResponse(responseCode = "403", description = "Not a content manager")
    @ApiResponse(responseCode = "404", description = "Title not found")
    @ApiResponse(responseCode = "409", description = "Another title already uses this TVmaze id")
    @SecurityRequirement(name = OpenApiConfiguration.BEARER_SCHEME_NAME)
    @PutMapping(
        value = "/v1/titles/{id}",
        consumes = {
            MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE
        },
        produces = {
            MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE
        })
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void updateTitle(
        @PathVariable @Positive int id,
        @Valid @RequestBody TitleUpdateRequest request)
    {
        this.titleService.updateTitle(
            id,
            request.getName(),
            request.getAgeClassificationId(),
            request.getDurationMinutes(),
            request.getTvmazeId());
    }

    @Operation(summary = "Delete a title with its seasons and episodes")
    @ApiResponse(responseCode = "204", description = "Title deleted")
    @ApiResponse(responseCode = "400", description = "An id is not a positive number")
    @ApiResponse(responseCode = "401", description = "No valid token")
    @ApiResponse(responseCode = "403", description = "Not a content manager")
    @ApiResponse(responseCode = "404", description = "Title not found")
    @ApiResponse(responseCode = "409", description = "Title has been watched, so it can't be deleted")
    @SecurityRequirement(name = OpenApiConfiguration.BEARER_SCHEME_NAME)
    @DeleteMapping(
        value = "/v1/titles/{id}",
        produces = {
            MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE
        })
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTitle(@PathVariable @Positive int id)
    {
        this.titleService.deleteTitle(id);
    }
}
