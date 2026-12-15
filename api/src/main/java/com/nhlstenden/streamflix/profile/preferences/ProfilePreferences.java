package com.nhlstenden.streamflix.profile.preferences;

public class ProfilePreferences
{
    private final String preferredTitleType;
    private final Integer minimumAgeClassificationId;
    private final Integer minimumAge;
    private final Integer maximumAgeClassificationId;
    private final Integer maximumAge;

    public ProfilePreferences(
        String preferredTitleType,
        Integer minimumAgeClassificationId,
        Integer minimumAge,
        Integer maximumAgeClassificationId,
        Integer maximumAge)
    {
        this.preferredTitleType = preferredTitleType;
        this.minimumAgeClassificationId = minimumAgeClassificationId;
        this.minimumAge = minimumAge;
        this.maximumAgeClassificationId = maximumAgeClassificationId;
        this.maximumAge = maximumAge;
    }

    public String getPreferredTitleType()
    {
        return this.preferredTitleType;
    }

    public Integer getMinimumAgeClassificationId()
    {
        return this.minimumAgeClassificationId;
    }

    public Integer getMinimumAge()
    {
        return this.minimumAge;
    }

    public Integer getMaximumAgeClassificationId()
    {
        return this.maximumAgeClassificationId;
    }

    public Integer getMaximumAge()
    {
        return this.maximumAge;
    }
}
