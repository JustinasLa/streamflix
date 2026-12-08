package com.nhlstenden.streamflix.catalogue;

import com.fasterxml.jackson.annotation.JsonRootName;

@JsonRootName("episode")
public class Episode
{
    private final int id;
    private final int seasonId;
    private final int episodeNumber;
    private final String name;
    private final int durationMinutes;

    public Episode(int id, int seasonId, int episodeNumber, String name, int durationMinutes)
    {
        this.id = id;
        this.seasonId = seasonId;
        this.episodeNumber = episodeNumber;
        this.name = name;
        this.durationMinutes = durationMinutes;
    }

    public int getId()
    {
        return this.id;
    }

    public int getSeasonId()
    {
        return this.seasonId;
    }

    public int getEpisodeNumber()
    {
        return this.episodeNumber;
    }

    public String getName()
    {
        return this.name;
    }

    public int getDurationMinutes()
    {
        return this.durationMinutes;
    }
}
