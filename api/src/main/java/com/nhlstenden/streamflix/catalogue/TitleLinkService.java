package com.nhlstenden.streamflix.catalogue;

import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class TitleLinkService
{
    private static final String OK_RESULT = "OK";
    private static final String ALREADY_LINKED_RESULT = "ALREADY_LINKED";

    private final TitleLinkRepository titleLinkRepository;

    public TitleLinkService(TitleLinkRepository titleLinkRepository)
    {
        this.titleLinkRepository = titleLinkRepository;
    }

    public List<Genre> getGenres(int titleId)
    {
        return this.titleLinkRepository.findGenresByTitleId(titleId);
    }

    public void addGenre(int titleId, int genreId)
    {
        String result = this.titleLinkRepository.addGenre(titleId, genreId);
        this.checkAddResult(result);
    }

    public void removeGenre(int titleId, int genreId)
    {
        String result = this.titleLinkRepository.removeGenre(titleId, genreId);
        this.checkRemoveResult(result);
    }

    public List<ViewingGuideline> getViewingGuidelines(int titleId)
    {
        return this.titleLinkRepository.findViewingGuidelinesByTitleId(titleId);
    }

    public void addViewingGuideline(int titleId, int viewingGuidelineId)
    {
        String result = this.titleLinkRepository.addViewingGuideline(titleId, viewingGuidelineId);
        this.checkAddResult(result);
    }

    public void removeViewingGuideline(int titleId, int viewingGuidelineId)
    {
        String result = this.titleLinkRepository.removeViewingGuideline(titleId, viewingGuidelineId);
        this.checkRemoveResult(result);
    }

    public List<Quality> getQualities(int titleId)
    {
        return this.titleLinkRepository.findQualitiesByTitleId(titleId);
    }

    public void addQuality(int titleId, int qualityId)
    {
        String result = this.titleLinkRepository.addQuality(titleId, qualityId);
        this.checkAddResult(result);
    }

    public void removeQuality(int titleId, int qualityId)
    {
        String result = this.titleLinkRepository.removeQuality(titleId, qualityId);
        this.checkRemoveResult(result);
    }

    private void checkAddResult(String result)
    {
        if (OK_RESULT.equals(result) || ALREADY_LINKED_RESULT.equals(result))
        {
            return;
        }

        throw new CatalogueChangeException(result);
    }

    private void checkRemoveResult(String result)
    {
        if (OK_RESULT.equals(result))
        {
            return;
        }

        throw new CatalogueChangeException(result);
    }
}
