package com.nhlstenden.streamflix.catalogue;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public class TitleUpdateRequest
{
    @NotBlank
    @Size(max = 200)
    private String name;

    @NotNull
    @Positive
    private Integer ageClassificationId;

    @Positive
    private Integer durationMinutes;

    @Positive
    private Integer tvmazeId;

    public TitleUpdateRequest()
    {
    }

    public String getName()
    {
        return this.name;
    }

    public void setName(String name)
    {
        this.name = name;
    }

    public Integer getAgeClassificationId()
    {
        return this.ageClassificationId;
    }

    public void setAgeClassificationId(Integer ageClassificationId)
    {
        this.ageClassificationId = ageClassificationId;
    }

    public Integer getDurationMinutes()
    {
        return this.durationMinutes;
    }

    public void setDurationMinutes(Integer durationMinutes)
    {
        this.durationMinutes = durationMinutes;
    }

    public Integer getTvmazeId()
    {
        return this.tvmazeId;
    }

    public void setTvmazeId(Integer tvmazeId)
    {
        this.tvmazeId = tvmazeId;
    }
}
