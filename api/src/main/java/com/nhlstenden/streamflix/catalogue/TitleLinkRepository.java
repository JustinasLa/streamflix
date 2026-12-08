package com.nhlstenden.streamflix.catalogue;

import java.util.List;

public interface TitleLinkRepository
{
    List<Genre> findGenresByTitleId(int titleId);

    String addGenre(int titleId, int genreId);

    String removeGenre(int titleId, int genreId);

    List<ViewingGuideline> findViewingGuidelinesByTitleId(int titleId);

    String addViewingGuideline(int titleId, int viewingGuidelineId);

    String removeViewingGuideline(int titleId, int viewingGuidelineId);

    List<Quality> findQualitiesByTitleId(int titleId);

    String addQuality(int titleId, int qualityId);

    String removeQuality(int titleId, int qualityId);
}
