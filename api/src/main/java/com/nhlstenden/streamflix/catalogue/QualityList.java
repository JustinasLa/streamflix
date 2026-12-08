package com.nhlstenden.streamflix.catalogue;

import com.fasterxml.jackson.annotation.JsonRootName;
import java.util.List;
import tools.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import tools.jackson.dataformat.xml.annotation.JacksonXmlProperty;

@JsonRootName("qualities")
public class QualityList
{
    private final List<Quality> qualities;

    public QualityList(List<Quality> qualities)
    {
        this.qualities = qualities;
    }

    @JacksonXmlElementWrapper(useWrapping = false)
    @JacksonXmlProperty(localName = "quality")
    public List<Quality> getQualities()
    {
        return this.qualities;
    }
}
