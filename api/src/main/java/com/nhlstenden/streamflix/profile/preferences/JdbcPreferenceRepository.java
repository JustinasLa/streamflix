
package com.nhlstenden.streamflix.profile.preferences;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.web.server.ResponseStatusException;

@Repository
public class JdbcPreferenceRepository implements PreferenceRepository
{
    private final JdbcTemplate jdbcTemplate;

    public JdbcPreferenceRepository(JdbcTemplate jdbcTemplate)
    {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public boolean profileExists(int accountId, int profileId)
    {
        Integer count = this.jdbcTemplate.queryForObject(
            """
            SELECT COUNT(*)
            FROM account_profiles
            WHERE account_id = ? AND profile_id = ?
            """,
            Integer.class,
            accountId,
            profileId);

        return count != null && count > 0;
    }

    @Override
    public PreferencesResponse findByProfileId(int accountId, int profileId)
    {
        String preferenceSql = """
            SELECT preferred_title_type,
                   minimum_age_classification_id,
                   minimum_age,
                   maximum_age_classification_id,
                   maximum_age
            FROM profile_preference_overview
            WHERE account_id = ? AND profile_id = ?
            """;

        List<ProfilePreferences> preferences = this.jdbcTemplate.query(
            preferenceSql,
            (row, rowNumber) -> new ProfilePreferences(
                row.getString("preferred_title_type"),
                (Integer) row.getObject("minimum_age_classification_id"),
                (Integer) row.getObject("minimum_age"),
                (Integer) row.getObject("maximum_age_classification_id"),
                (Integer) row.getObject("maximum_age")),
            accountId,
            profileId);

        String genreSql = """
            SELECT genre_id, name
            FROM profile_preferred_genres
            WHERE account_id = ? AND profile_id = ?
            ORDER BY genre_id
            """;

        List<PreferredGenre> genres = this.jdbcTemplate.query(
            genreSql,
            (row, rowNumber) -> new PreferredGenre(
                row.getInt("genre_id"),
                row.getString("name")),
            accountId,
            profileId);

        String guidelineSql = """
            SELECT viewing_guideline_id, name
            FROM profile_guideline_filters
            WHERE account_id = ? AND profile_id = ?
            ORDER BY viewing_guideline_id
            """;

        List<GuidelineFilter> guidelines = this.jdbcTemplate.query(
            guidelineSql,
            (row, rowNumber) -> new GuidelineFilter(
                row.getInt("viewing_guideline_id"),
                row.getString("name")),
            accountId,
            profileId);

        ProfilePreferences preference = preferences.isEmpty()
            ? null
            : preferences.get(0);

        return new PreferencesResponse(preference, genres, guidelines);
    }

    @Override
    public void setPreferences(
        int accountId,
        int profileId,
        UpdatePreferencesRequest request)
    {
        String result = this.jdbcTemplate.queryForObject(
            "CALL set_profile_preferences(?, ?, ?, ?, ?)",
            (row, rowNumber) -> row.getString("result"),
            accountId,
            profileId,
            request.getPreferredTitleType(),
            request.getMinimumAgeClassificationId(),
            request.getMaximumAgeClassificationId());

        this.checkResult(result);
    }

    @Override
    public void deletePreferences(int accountId, int profileId)
    {
        String result = this.jdbcTemplate.queryForObject(
            "CALL delete_profile_preferences(?, ?)",
            (row, rowNumber) -> row.getString("result"),
            accountId,
            profileId);

        this.checkResult(result);
    }

    @Override
    public void addGenre(int accountId, int profileId, int genreId)
    {
        String result = this.jdbcTemplate.queryForObject(
            "CALL add_preference_genre(?, ?, ?)",
            (row, rowNumber) -> row.getString("result"),
            accountId,
            profileId,
            genreId);

        this.checkResult(result);
    }

    @Override
    public void removeGenre(int accountId, int profileId, int genreId)
    {
        String result = this.jdbcTemplate.queryForObject(
            "CALL remove_preference_genre(?, ?, ?)",
            (row, rowNumber) -> row.getString("result"),
            accountId,
            profileId,
            genreId);

        this.checkResult(result);
    }

    @Override
    public void addGuidelineFilter(
        int accountId,
        int profileId,
        int viewingGuidelineId)
    {
        String result = this.jdbcTemplate.queryForObject(
            "CALL add_preference_guideline_filter(?, ?, ?)",
            (row, rowNumber) -> row.getString("result"),
            accountId,
            profileId,
            viewingGuidelineId);

        this.checkResult(result);
    }

    @Override
    public void removeGuidelineFilter(
        int accountId,
        int profileId,
        int viewingGuidelineId)
    {
        String result = this.jdbcTemplate.queryForObject(
            "CALL remove_preference_guideline_filter(?, ?, ?)",
            (row, rowNumber) -> row.getString("result"),
            accountId,
            profileId,
            viewingGuidelineId);

        this.checkResult(result);
    }

    private void checkResult(String result)
    {
        if ("OK".equals(result))
        {
            return;
        }

        if ("ALREADY_LINKED".equals(result)
            || "NOT_LINKED".equals(result)
            || "NO_PREFERENCES".equals(result))
        {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                result);
        }

        throw new ResponseStatusException(
            HttpStatus.BAD_REQUEST,
            result);
    }
}
