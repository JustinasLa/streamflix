package com.nhlstenden.streamflix.profile.preferences;

public class GuidelineFilter
{
    private final int viewingGuidelineId;
    private final String name;

    public GuidelineFilter(int viewingGuidelineId, String name)
    {
        this.viewingGuidelineId = viewingGuidelineId;
        this.name = name;
    }

    public int getViewingGuidelineId()
    {
        return this.viewingGuidelineId;
    }

    public String getName()
    {
        return this.name;
    }
}
