
package com.nhlstenden.streamflix.profile;

import com.fasterxml.jackson.annotation.JsonRootName;
import java.util.List;
import tools.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import tools.jackson.dataformat.xml.annotation.JacksonXmlProperty;

@JsonRootName("profiles")
public class ProfileList
{
    private final List<Profile> profiles;

    public ProfileList(List<Profile> profiles)
    {
        this.profiles = profiles;
    }

    @JacksonXmlElementWrapper(useWrapping = false)
    @JacksonXmlProperty(localName = "profile")
    public List<Profile> getProfiles()
    {
        return this.profiles;
    }
}
