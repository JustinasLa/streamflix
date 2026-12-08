package com.nhlstenden.streamflix.catalogue;

import java.util.List;

public interface SeasonRepository
{
    List<Season> findByTitleId(int titleId);

    Season findById(int id);

    ProcedureResult addSeason(int titleId, int seasonNumber);

    ProcedureResult updateSeason(int id, int seasonNumber);

    ProcedureResult deleteSeason(int id);
}
