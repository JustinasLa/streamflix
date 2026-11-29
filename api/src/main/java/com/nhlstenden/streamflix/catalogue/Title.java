package com.nhlstenden.streamflix.catalogue;

public class Title
{
    private final long id;
    private final String name;
    private final String type;
    private final int minimumAge;

    public Title(long id, String name, String type, int minimumAge)
    {
        this.id = id;
        this.name = name;
        this.type = type;
        this.minimumAge = minimumAge;
    }

    public long getId()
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
