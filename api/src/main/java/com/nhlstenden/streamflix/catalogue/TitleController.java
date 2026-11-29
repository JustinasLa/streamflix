package com.nhlstenden.streamflix.catalogue;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TitleController
{
    private final TitleRepository titleRepository;

    public TitleController(TitleRepository titleRepository)
    {
        this.titleRepository = titleRepository;
    }

    @GetMapping(value = "/v1/titles", produces = {
        MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE
    })
    public TitleList getTitles()
    {
        return new TitleList(this.titleRepository.findAll());
    }
}
