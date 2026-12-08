package com.nhlstenden.streamflix.catalogue;

import com.fasterxml.jackson.annotation.JsonRootName;

@JsonRootName("title")
public class Title
{
    private final int id;
    private final String name;
    private final String type;
    private final int minimumAge;
    private final int ageClassificationId;
    private final Integer durationMinutes;
    private final Integer tvmazeId;

    public Title(
        int id,
        String name,
        String type,
        int minimumAge,
        int ageClassificationId,
        Integer durationMinutes,
        Integer tvmazeId)
    {
        this.id = id;
        this.name = name;
        this.type = type;
        this.minimumAge = minimumAge;
        this.ageClassificationId = ageClassificationId;
        this.durationMinutes = durationMinutes;
        this.tvmazeId = tvmazeId;
    }

    public int getId()
    {
        return this.id;
    }

    public String getName()
    {
        return this.name;
    }

    public String getType()
    {
        return this.type;
    }

    public int getMinimumAge()
    {
        return this.minimumAge;
    }

    public int getAgeClassificationId()
    {
        return this.ageClassificationId;
    }

    public Integer getDurationMinutes()
    {
        return this.durationMinutes;
    }

    public Integer getTvmazeId()
    {
        return this.tvmazeId;
    }
}
