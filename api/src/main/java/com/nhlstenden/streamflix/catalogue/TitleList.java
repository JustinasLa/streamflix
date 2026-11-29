package com.nhlstenden.streamflix.catalogue;

import com.fasterxml.jackson.annotation.JsonRootName;
import java.util.List;
import tools.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import tools.jackson.dataformat.xml.annotation.JacksonXmlProperty;

@JsonRootName("titles")
public class TitleList
{
    private final List<Title> titles;

    public TitleList(List<Title> titles)
    {
        this.titles = titles;
    }

    @JacksonXmlElementWrapper(useWrapping = false)
    @JacksonXmlProperty(localName = "title")
    public List<Title> getTitles()
    {
        return this.titles;
    }
}
