package com.nhlstenden.streamflix.catalogue;

import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class SeasonService
{
    private final SeasonRepository seasonRepository;

    public SeasonService(SeasonRepository seasonRepository)
    {
        this.seasonRepository = seasonRepository;
    }

    public List<Season> getSeasonsByTitle(int titleId)
    {
        return this.seasonRepository.findByTitleId(titleId);
    }

    public Season getSeason(int id)
    {
        Season season = this.seasonRepository.findById(id);

        if (season == null)
        {
            throw new CatalogueChangeException("SEASON_NOT_FOUND");
        }

        return season;
    }

    public Season addSeason(int titleId, int seasonNumber)
    {
        ProcedureResult result = this.seasonRepository.addSeason(titleId, seasonNumber);

        if (!result.isOk())
        {
            throw new CatalogueChangeException(result.getResult());
        }

        return new Season(result.getCreatedId(), titleId, seasonNumber);
    }

    public void updateSeason(int id, int seasonNumber)
    {
        ProcedureResult result = this.seasonRepository.updateSeason(id, seasonNumber);

        if (!result.isOk())
        {
            throw new CatalogueChangeException(result.getResult());
        }
    }

    public void deleteSeason(int id)
    {
        ProcedureResult result = this.seasonRepository.deleteSeason(id);

        if (!result.isOk())
        {
            throw new CatalogueChangeException(result.getResult());
        }
    }
}
