package com.nhlstenden.streamflix.catalogue;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcTitleLinkRepository implements TitleLinkRepository
{
    private final JdbcTemplate jdbcTemplate;

    public JdbcTitleLinkRepository(JdbcTemplate jdbcTemplate)
    {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<Genre> findGenresByTitleId(int titleId)
    {
        String sql = "SELECT genre_id, name FROM catalogue_title_genres WHERE title_id = ? ORDER BY name";

        return this.jdbcTemplate.query(sql, (row, rowNumber) ->
        {
            return this.createGenre(row);
        }, titleId);
    }

    @Override
    public String addGenre(int titleId, int genreId)
    {
        String sql = "CALL add_title_genre(?, ?)";

        return this.callProcedureForResult(sql, titleId, genreId);
    }

    @Override
    public String removeGenre(int titleId, int genreId)
    {
        String sql = "CALL remove_title_genre(?, ?)";

        return this.callProcedureForResult(sql, titleId, genreId);
    }

    @Override
    public List<ViewingGuideline> findViewingGuidelinesByTitleId(int titleId)
    {
        String sql = "SELECT viewing_guideline_id, name FROM catalogue_title_viewing_guidelines"
            + " WHERE title_id = ? ORDER BY name";

        return this.jdbcTemplate.query(sql, (row, rowNumber) ->
        {
            return this.createViewingGuideline(row);
        }, titleId);
    }

    @Override
    public String addViewingGuideline(int titleId, int viewingGuidelineId)
    {
        String sql = "CALL add_title_viewing_guideline(?, ?)";

        return this.callProcedureForResult(sql, titleId, viewingGuidelineId);
    }

    @Override
    public String removeViewingGuideline(int titleId, int viewingGuidelineId)
    {
        String sql = "CALL remove_title_viewing_guideline(?, ?)";

        return this.callProcedureForResult(sql, titleId, viewingGuidelineId);
    }

    @Override
    public List<Quality> findQualitiesByTitleId(int titleId)
    {
        String sql = "SELECT quality_id, name, quality_rank FROM catalogue_title_qualities"
            + " WHERE title_id = ? ORDER BY quality_rank";

        return this.jdbcTemplate.query(sql, (row, rowNumber) ->
        {
            return this.createQuality(row);
        }, titleId);
    }

    @Override
    public String addQuality(int titleId, int qualityId)
    {
        String sql = "CALL add_title_quality(?, ?)";

        return this.callProcedureForResult(sql, titleId, qualityId);
    }

    @Override
    public String removeQuality(int titleId, int qualityId)
    {
        String sql = "CALL remove_title_quality(?, ?)";

        return this.callProcedureForResult(sql, titleId, qualityId);
    }

    private Genre createGenre(ResultSet row) throws SQLException
    {
        int id = row.getInt("genre_id");
        String name = row.getString("name");

        return new Genre(id, name);
    }

    private ViewingGuideline createViewingGuideline(ResultSet row) throws SQLException
    {
        int id = row.getInt("viewing_guideline_id");
        String name = row.getString("name");

        return new ViewingGuideline(id, name);
    }

    private Quality createQuality(ResultSet row) throws SQLException
    {
        int id = row.getInt("quality_id");
        String name = row.getString("name");
        int rank = row.getInt("quality_rank");

        return new Quality(id, name, rank);
    }

    private String callProcedureForResult(String sql, Object... arguments)
    {
        List<String> results = this.jdbcTemplate.query(sql, (row, rowNumber) ->
        {
            return row.getString("result");
        }, arguments);

        if (results.isEmpty())
        {
            throw new IllegalStateException("Stored procedure returned no result.");
        }

        return results.get(0);
    }
}
