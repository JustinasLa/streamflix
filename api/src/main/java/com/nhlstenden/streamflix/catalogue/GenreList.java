package com.nhlstenden.streamflix.catalogue;

import com.fasterxml.jackson.annotation.JsonRootName;
import java.util.List;
import tools.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import tools.jackson.dataformat.xml.annotation.JacksonXmlProperty;

@JsonRootName("genres")
public class GenreList
{
    private final List<Genre> genres;

    public GenreList(List<Genre> genres)
    {
        this.genres = genres;
    }

    @JacksonXmlElementWrapper(useWrapping = false)
    @JacksonXmlProperty(localName = "genre")
    public List<Genre> getGenres()
    {
        return this.genres;
    }
}
