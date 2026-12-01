package com.nhlstenden.streamflix.catalogue;

import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class TitleService
{
    private final TitleRepository titleRepository;

    public TitleService(TitleRepository titleRepository)
    {
        this.titleRepository = titleRepository;
    }

    public List<Title> getAllTitles()
    {
        return this.titleRepository.findAll();
    }

    public Title getTitle(int id)
    {
        Title title = this.titleRepository.findById(id);

        if (title == null)
        {
            throw new TitleNotFoundException(id);
        }

        return title;
    }
}
