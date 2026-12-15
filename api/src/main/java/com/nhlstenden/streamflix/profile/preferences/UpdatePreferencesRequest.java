package com.nhlstenden.streamflix.profile.preferences;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

public class UpdatePreferencesRequest
{
    @Pattern(regexp = "FILM|SERIES", message = "Title type must be FILM or SERIES")
    private String preferredTitleType;

    @Positive
    private Integer minimumAgeClassificationId;

    @Positive
    private Integer maximumAgeClassificationId;

    public String getPreferredTitleType()
    {
        return this.preferredTitleType;
    }

    public void setPreferredTitleType(String preferredTitleType)
    {
        this.preferredTitleType = preferredTitleType;
    }

    public Integer getMinimumAgeClassificationId()
    {
        return this.minimumAgeClassificationId;
    }

    public void setMinimumAgeClassificationId(Integer minimumAgeClassificationId)
    {
        this.minimumAgeClassificationId = minimumAgeClassificationId;
    }

    public Integer getMaximumAgeClassificationId()
    {
        return this.maximumAgeClassificationId;
    }

    public void setMaximumAgeClassificationId(Integer maximumAgeClassificationId)
    {
        this.maximumAgeClassificationId = maximumAgeClassificationId;
    }
}
