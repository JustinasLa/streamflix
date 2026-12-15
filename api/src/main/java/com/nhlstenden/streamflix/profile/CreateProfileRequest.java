
package com.nhlstenden.streamflix.profile;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public class CreateProfileRequest
{
    @NotBlank
    @Size(max = 100)
    private String displayName;

    @NotNull
    @Positive
    private Integer ageClassificationId;

    @Size(max = 500)
    private String imageUrl;

    public String getDisplayName()
    {
        return this.displayName;
    }

    public Integer getAgeClassificationId()
    {
        return this.ageClassificationId;
    }

    public String getImageUrl()
    {
        return this.imageUrl;
    }

    public void setDisplayName(String displayName)
    {
        this.displayName = displayName;
    }

    public void setAgeClassificationId(Integer ageClassificationId)
    {
        this.ageClassificationId = ageClassificationId;
    }

    public void setImageUrl(String imageUrl)
    {
        this.imageUrl = imageUrl;
    }
}
