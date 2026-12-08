package com.nhlstenden.streamflix.catalogue;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public class EpisodeRequest
{
    @NotNull
    @Positive
    private Integer episodeNumber;

    @NotBlank
    @Size(max = 200)
    private String name;

    @NotNull
    @Positive
    private Integer durationMinutes;

    public EpisodeRequest()
    {
    }

    public Integer getEpisodeNumber()
    {
        return this.episodeNumber;
    }

    public void setEpisodeNumber(Integer episodeNumber)
    {
        this.episodeNumber = episodeNumber;
    }

    public String getName()
    {
        return this.name;
    }

    public void setName(String name)
    {
        this.name = name;
    }

    public Integer getDurationMinutes()
    {
        return this.durationMinutes;
    }

    public void setDurationMinutes(Integer durationMinutes)
    {
        this.durationMinutes = durationMinutes;
    }
}
