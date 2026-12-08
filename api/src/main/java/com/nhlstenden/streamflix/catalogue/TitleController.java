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
public class TitleController
{
    private final TitleService titleService;

    public TitleController(TitleService titleService)
    {
        this.titleService = titleService;
    }

    @GetMapping(value = "/v1/titles", produces = {
        MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE
    })
    public TitleList getTitles()
    {
        return new TitleList(this.titleService.getAllTitles());
    }

    @GetMapping(value = "/v1/titles/{id}", produces = {
        MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE
    })
    public Title getTitle(@PathVariable @Positive int id)
    {
        return this.titleService.getTitle(id);
    }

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
