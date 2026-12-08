package com.nhlstenden.streamflix.catalogue;

import com.fasterxml.jackson.annotation.JsonRootName;
import java.util.List;
import tools.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import tools.jackson.dataformat.xml.annotation.JacksonXmlProperty;

@JsonRootName("viewingGuidelines")
public class ViewingGuidelineList
{
    private final List<ViewingGuideline> viewingGuidelines;

    public ViewingGuidelineList(List<ViewingGuideline> viewingGuidelines)
    {
        this.viewingGuidelines = viewingGuidelines;
    }

    @JacksonXmlElementWrapper(useWrapping = false)
    @JacksonXmlProperty(localName = "viewingGuideline")
    public List<ViewingGuideline> getViewingGuidelines()
    {
        return this.viewingGuidelines;
    }
}
