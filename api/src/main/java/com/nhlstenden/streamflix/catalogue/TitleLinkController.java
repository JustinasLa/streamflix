package com.nhlstenden.streamflix.catalogue;

import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TitleLinkController
{
    private final TitleLinkService titleLinkService;

    public TitleLinkController(TitleLinkService titleLinkService)
    {
        this.titleLinkService = titleLinkService;
    }

    @GetMapping(value = "/v1/titles/{titleId}/genres", produces = {
        MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE
    })
    public GenreList getGenres(@PathVariable @Positive int titleId)
    {
        return new GenreList(this.titleLinkService.getGenres(titleId));
    }

    @PutMapping(value = "/v1/titles/{titleId}/genres/{genreId}", produces = {
        MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE
    })
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void addGenre(@PathVariable @Positive int titleId, @PathVariable @Positive int genreId)
    {
        this.titleLinkService.addGenre(titleId, genreId);
    }

    @DeleteMapping(value = "/v1/titles/{titleId}/genres/{genreId}", produces = {
        MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE
    })
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeGenre(@PathVariable @Positive int titleId, @PathVariable @Positive int genreId)
    {
        this.titleLinkService.removeGenre(titleId, genreId);
    }

    @GetMapping(value = "/v1/titles/{titleId}/viewing-guidelines", produces = {
        MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE
    })
    public ViewingGuidelineList getViewingGuidelines(@PathVariable @Positive int titleId)
    {
        return new ViewingGuidelineList(this.titleLinkService.getViewingGuidelines(titleId));
    }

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

    @GetMapping(value = "/v1/titles/{titleId}/qualities", produces = {
        MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE
    })
    public QualityList getQualities(@PathVariable @Positive int titleId)
    {
        return new QualityList(this.titleLinkService.getQualities(titleId));
    }

    @PutMapping(value = "/v1/titles/{titleId}/qualities/{qualityId}", produces = {
        MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE
    })
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void addQuality(@PathVariable @Positive int titleId, @PathVariable @Positive int qualityId)
    {
        this.titleLinkService.addQuality(titleId, qualityId);
    }

    @DeleteMapping(value = "/v1/titles/{titleId}/qualities/{qualityId}", produces = {
        MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE
    })
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeQuality(@PathVariable @Positive int titleId, @PathVariable @Positive int qualityId)
    {
        this.titleLinkService.removeQuality(titleId, qualityId);
    }
}
