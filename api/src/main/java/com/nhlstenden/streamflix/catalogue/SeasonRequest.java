package com.nhlstenden.streamflix.catalogue;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class SeasonRequest
{
    @NotNull
    @Positive
    private Integer seasonNumber;

    public SeasonRequest()
    {
    }

    public Integer getSeasonNumber()
    {
        return this.seasonNumber;
    }

    public void setSeasonNumber(Integer seasonNumber)
    {
        this.seasonNumber = seasonNumber;
    }
}
