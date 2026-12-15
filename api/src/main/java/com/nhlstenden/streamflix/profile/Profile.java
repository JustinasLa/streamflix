package com.nhlstenden.streamflix.profile;

public class Profile
{
    private final int profileId;
    private final String displayName;
    private final int ageClassificationId;
    private final int minimumAge;
    private final String imageUrl;

    public Profile(
        int profileId,
        String displayName,
        int ageClassificationId,
        int minimumAge,
        String imageUrl)
    {
        this.profileId = profileId;
        this.displayName = displayName;
        this.ageClassificationId = ageClassificationId;
        this.minimumAge = minimumAge;
        this.imageUrl = imageUrl;
    }

    public int getProfileId()
    {
        return this.profileId;
    }

    public String getDisplayName()
    {
        return this.displayName;
    }

    public int getAgeClassificationId()
    {
        return this.ageClassificationId;
    }

    public int getMinimumAge()
    {
        return this.minimumAge;
    }

    public String getImageUrl()
    {
        return this.imageUrl;
    }
}