package com.nhlstenden.streamflix.catalogue;

import java.util.List;

public interface EpisodeRepository
{
    List<Episode> findBySeasonId(int seasonId);

    Episode findById(int id);

    ProcedureResult addEpisode(int seasonId, int episodeNumber, String name, int durationMinutes);

    ProcedureResult updateEpisode(int id, int episodeNumber, String name, int durationMinutes);

    ProcedureResult deleteEpisode(int id);
}
