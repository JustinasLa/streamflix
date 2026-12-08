package com.nhlstenden.streamflix.catalogue;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public class TitleCreationRequest
{
    @NotBlank
    @Size(max = 200)
    private String name;

    @NotBlank
    private String type;

    @NotNull
    @Positive
    private Integer ageClassificationId;

    @Positive
    private Integer durationMinutes;

    @Positive
    private Integer tvmazeId;

    public TitleCreationRequest()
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

    public String getType()
    {
        return this.type;
    }

    public void setType(String type)
    {
        this.type = type;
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
