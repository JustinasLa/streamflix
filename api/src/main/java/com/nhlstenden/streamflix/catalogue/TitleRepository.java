package com.nhlstenden.streamflix.catalogue;

import java.util.List;

public interface TitleRepository
{
    List<Title> findAll();

    Title findById(int id);

    ProcedureResult addTitle(
        String name,
        String type,
        int ageClassificationId,
        Integer durationMinutes,
        Integer tvmazeId);

    ProcedureResult updateTitle(
        int id,
        String name,
        int ageClassificationId,
        Integer durationMinutes,
        Integer tvmazeId);

    ProcedureResult deleteTitle(int id);
}
