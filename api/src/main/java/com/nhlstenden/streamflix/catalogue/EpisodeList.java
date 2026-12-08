package com.nhlstenden.streamflix.catalogue;

import com.fasterxml.jackson.annotation.JsonRootName;
import java.util.List;
import tools.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import tools.jackson.dataformat.xml.annotation.JacksonXmlProperty;

@JsonRootName("episodes")
public class EpisodeList
{
    private final List<Episode> episodes;

    public EpisodeList(List<Episode> episodes)
    {
        this.episodes = episodes;
    }

    @JacksonXmlElementWrapper(useWrapping = false)
    @JacksonXmlProperty(localName = "episode")
    public List<Episode> getEpisodes()
    {
        return this.episodes;
    }
}
