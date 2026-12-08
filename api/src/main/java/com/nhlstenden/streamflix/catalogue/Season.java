package com.nhlstenden.streamflix.catalogue;

import com.fasterxml.jackson.annotation.JsonRootName;

@JsonRootName("season")
public class Season
{
    private final int id;
    private final int titleId;
    private final int seasonNumber;

    public Season(int id, int titleId, int seasonNumber)
    {
        this.id = id;
        this.titleId = titleId;
        this.seasonNumber = seasonNumber;
    }

    public int getId()
    {
        return this.id;
    }

    public int getTitleId()
    {
        return this.titleId;
    }

    public int getSeasonNumber()
    {
        return this.seasonNumber;
    }
}
