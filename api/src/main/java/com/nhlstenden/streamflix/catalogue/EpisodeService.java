package com.nhlstenden.streamflix.catalogue;

import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class EpisodeService
{
    private final EpisodeRepository episodeRepository;

    public EpisodeService(EpisodeRepository episodeRepository)
    {
        this.episodeRepository = episodeRepository;
    }

    public List<Episode> getEpisodesBySeason(int seasonId)
    {
        return this.episodeRepository.findBySeasonId(seasonId);
    }

    public Episode getEpisode(int id)
    {
        Episode episode = this.episodeRepository.findById(id);

        if (episode == null)
        {
            throw new CatalogueChangeException("EPISODE_NOT_FOUND");
        }

        return episode;
    }

    public Episode addEpisode(int seasonId, int episodeNumber, String name, int durationMinutes)
    {
        ProcedureResult result = this.episodeRepository.addEpisode(
            seasonId,
            episodeNumber,
            name,
            durationMinutes);

        if (!result.isOk())
        {
            throw new CatalogueChangeException(result.getResult());
        }

        return new Episode(result.getCreatedId(), seasonId, episodeNumber, name, durationMinutes);
    }

    public void updateEpisode(int id, int episodeNumber, String name, int durationMinutes)
    {
        ProcedureResult result = this.episodeRepository.updateEpisode(
            id,
            episodeNumber,
            name,
            durationMinutes);

        if (!result.isOk())
        {
            throw new CatalogueChangeException(result.getResult());
        }
    }

    public void deleteEpisode(int id)
    {
        ProcedureResult result = this.episodeRepository.deleteEpisode(id);

        if (!result.isOk())
        {
            throw new CatalogueChangeException(result.getResult());
        }
    }
}
