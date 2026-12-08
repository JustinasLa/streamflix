package com.nhlstenden.streamflix.catalogue;

import com.fasterxml.jackson.annotation.JsonRootName;
import java.util.List;
import tools.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import tools.jackson.dataformat.xml.annotation.JacksonXmlProperty;

@JsonRootName("seasons")
public class SeasonList
{
    private final List<Season> seasons;

    public SeasonList(List<Season> seasons)
    {
        this.seasons = seasons;
    }

    @JacksonXmlElementWrapper(useWrapping = false)
    @JacksonXmlProperty(localName = "season")
    public List<Season> getSeasons()
    {
        return this.seasons;
    }
}
