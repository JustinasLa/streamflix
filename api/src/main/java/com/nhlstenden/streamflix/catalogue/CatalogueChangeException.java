package com.nhlstenden.streamflix.catalogue;

import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.ErrorResponseException;

public class CatalogueChangeException extends ErrorResponseException
{
    private static final Map<String, HttpStatus> STATUSES = Map.ofEntries(
        Map.entry("TITLE_NOT_FOUND", HttpStatus.NOT_FOUND),
        Map.entry("SEASON_NOT_FOUND", HttpStatus.NOT_FOUND),
        Map.entry("EPISODE_NOT_FOUND", HttpStatus.NOT_FOUND),
        Map.entry("NOT_LINKED", HttpStatus.NOT_FOUND),
        Map.entry("TVMAZE_ID_TAKEN", HttpStatus.CONFLICT),
        Map.entry("SEASON_NUMBER_TAKEN", HttpStatus.CONFLICT),
        Map.entry("EPISODE_NUMBER_TAKEN", HttpStatus.CONFLICT),
        Map.entry("ALREADY_LINKED", HttpStatus.CONFLICT),
        Map.entry("HAS_VIEWING_HISTORY", HttpStatus.CONFLICT),
        Map.entry("INVALID_TITLE_TYPE", HttpStatus.BAD_REQUEST),
        Map.entry("INVALID_DURATION", HttpStatus.BAD_REQUEST),
        Map.entry("UNKNOWN_AGE_CLASSIFICATION", HttpStatus.BAD_REQUEST),
        Map.entry("NOT_A_SERIES", HttpStatus.BAD_REQUEST),
        Map.entry("UNKNOWN_GENRE", HttpStatus.BAD_REQUEST),
        Map.entry("UNKNOWN_VIEWING_GUIDELINE", HttpStatus.BAD_REQUEST),
        Map.entry("UNKNOWN_QUALITY", HttpStatus.BAD_REQUEST));

    private static final Map<String, String> DETAILS = Map.ofEntries(
        Map.entry("TITLE_NOT_FOUND", "This title was not found."),
        Map.entry("SEASON_NOT_FOUND", "This season was not found."),
        Map.entry("EPISODE_NOT_FOUND", "This episode was not found."),
        Map.entry("NOT_LINKED", "This item is not linked to the title."),
        Map.entry("TVMAZE_ID_TAKEN", "Another title already uses this TVmaze id."),
        Map.entry("SEASON_NUMBER_TAKEN", "This title already has a season with this number."),
        Map.entry("EPISODE_NUMBER_TAKEN", "This season already has an episode with this number."),
        Map.entry("ALREADY_LINKED", "This item is already linked to the title."),
        Map.entry("HAS_VIEWING_HISTORY", "This can't be deleted because it has been watched."),
        Map.entry("INVALID_TITLE_TYPE", "The type must be FILM or SERIES."),
        Map.entry("INVALID_DURATION", "A film needs a duration above 0 and a series has no duration."),
        Map.entry("UNKNOWN_AGE_CLASSIFICATION", "This age classification does not exist."),
        Map.entry("NOT_A_SERIES", "Only a series can have seasons."),
        Map.entry("UNKNOWN_GENRE", "This genre does not exist."),
        Map.entry("UNKNOWN_VIEWING_GUIDELINE", "This viewing guideline does not exist."),
        Map.entry("UNKNOWN_QUALITY", "This quality does not exist."));

    public CatalogueChangeException(String procedureResult)
    {
        super(
            resolveStatus(procedureResult),
            ProblemDetail.forStatusAndDetail(resolveStatus(procedureResult), DETAILS.get(procedureResult)),
            null);
    }

    private static HttpStatus resolveStatus(String procedureResult)
    {
        HttpStatus status = STATUSES.get(procedureResult);

        if (status == null)
        {
            throw new IllegalArgumentException("Unexpected catalogue result: " + procedureResult);
        }

        return status;
    }
}
