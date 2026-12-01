package com.nhlstenden.streamflix.catalogue;

import com.fasterxml.jackson.annotation.JsonRootName;

@JsonRootName("title")
public class Title
{
    private final int id;
    private final String name;
    private final String type;
    private final int minimumAge;

    public Title(int id, String name, String type, int minimumAge)
    {
        this.id = id;
        this.name = name;
        this.type = type;
        this.minimumAge = minimumAge;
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
}
