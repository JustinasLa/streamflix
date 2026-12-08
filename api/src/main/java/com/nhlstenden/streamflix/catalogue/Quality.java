package com.nhlstenden.streamflix.catalogue;

import com.fasterxml.jackson.annotation.JsonRootName;

@JsonRootName("quality")
public class Quality
{
    private final int id;
    private final String name;
    private final int rank;

    public Quality(int id, String name, int rank)
    {
        this.id = id;
        this.name = name;
        this.rank = rank;
    }

    public int getId()
    {
        return this.id;
    }

    public String getName()
    {
        return this.name;
    }

    public int getRank()
    {
        return this.rank;
    }
}
