package com.nhlstenden.streamflix.profile.preferences;

import java.util.List;

public class PreferencesResponse
{
    private final ProfilePreferences preferences;
    private final List<PreferredGenre> preferredGenres;
    private final List<GuidelineFilter> guidelineFilters;

    public PreferencesResponse(
        ProfilePreferences preferences,
        List<PreferredGenre> preferredGenres,
        List<GuidelineFilter> guidelineFilters)
    {
        this.preferences = preferences;
        this.preferredGenres = preferredGenres;
        this.guidelineFilters = guidelineFilters;
    }

    public ProfilePreferences getPreferences()
    {
        return this.preferences;
    }

    public List<PreferredGenre> getPreferredGenres()
    {
        return this.preferredGenres;
    }

    public List<GuidelineFilter> getGuidelineFilters()
    {
        return this.guidelineFilters;
    }
}
