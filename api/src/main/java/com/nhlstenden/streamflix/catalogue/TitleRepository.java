package com.nhlstenden.streamflix.catalogue;

import java.util.List;

public interface TitleRepository
{
    List<Title> findAll();

    Title findById(int id);
}
