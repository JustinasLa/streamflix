package com.nhlstenden.streamflix.catalogue;

public class TitleNotFoundException extends RuntimeException
{
    public TitleNotFoundException(int id)
    {
        super("Title " + id + " was not found.");
    }
}
