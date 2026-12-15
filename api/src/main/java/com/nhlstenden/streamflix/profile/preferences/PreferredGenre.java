package com.nhlstenden.streamflix.profile.preferences;

public class PreferredGenre
{
    private final int genreId;
    private final String name;

    public PreferredGenre(int genreId, String name)
    {
        this.genreId = genreId;
        this.name = name;
    }

    public int getGenreId()
    {
        return this.genreId;
    }

    public String getName()
    {
        return this.name;
    }
}
