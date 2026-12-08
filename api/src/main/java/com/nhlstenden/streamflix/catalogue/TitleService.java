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

    public Title addTitle(
        String name,
        String type,
        int ageClassificationId,
        Integer durationMinutes,
        Integer tvmazeId)
    {
        ProcedureResult result = this.titleRepository.addTitle(
            name,
            type,
            ageClassificationId,
            durationMinutes,
            tvmazeId);

        if (!result.isOk())
        {
            throw new CatalogueChangeException(result.getResult());
        }

        if (result.getCreatedId() == null)
        {
            throw new IllegalStateException("Stored procedure returned no title id.");
        }

        Title createdTitle = this.titleRepository.findById(result.getCreatedId());

        if (createdTitle == null)
        {
            throw new IllegalStateException("Created title could not be found.");
        }

        return createdTitle;
    }

    public void updateTitle(
        int id,
        String name,
        int ageClassificationId,
        Integer durationMinutes,
        Integer tvmazeId)
    {
        ProcedureResult result = this.titleRepository.updateTitle(
            id,
            name,
            ageClassificationId,
            durationMinutes,
            tvmazeId);

        if (!result.isOk())
        {
            throw new CatalogueChangeException(result.getResult());
        }
    }

    public void deleteTitle(int id)
    {
        ProcedureResult result = this.titleRepository.deleteTitle(id);

        if (!result.isOk())
        {
            throw new CatalogueChangeException(result.getResult());
        }
    }
}
