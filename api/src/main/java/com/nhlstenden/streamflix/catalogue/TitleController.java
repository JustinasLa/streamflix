package com.nhlstenden.streamflix.catalogue;

import jakarta.validation.constraints.Positive;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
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
}
