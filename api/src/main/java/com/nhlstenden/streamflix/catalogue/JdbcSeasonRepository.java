package com.nhlstenden.streamflix.catalogue;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcSeasonRepository implements SeasonRepository
{
    private final JdbcTemplate jdbcTemplate;

    public JdbcSeasonRepository(JdbcTemplate jdbcTemplate)
    {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<Season> findByTitleId(int titleId)
    {
        String sql = "SELECT season_id, title_id, season_number"
            + " FROM catalogue_seasons WHERE title_id = ? ORDER BY season_number";

        return this.jdbcTemplate.query(sql, (row, rowNumber) ->
        {
            return this.createSeason(row);
        }, titleId);
    }

    @Override
    public Season findById(int id)
    {
        String sql = "SELECT season_id, title_id, season_number FROM catalogue_seasons WHERE season_id = ?";

        List<Season> seasons = this.jdbcTemplate.query(sql, (row, rowNumber) ->
        {
            return this.createSeason(row);
        }, id);

        if (seasons.isEmpty())
        {
            return null;
        }

        return seasons.get(0);
    }

    @Override
    public ProcedureResult addSeason(int titleId, int seasonNumber)
    {
        String sql = "CALL add_season(?, ?)";

        List<ProcedureResult> results = this.jdbcTemplate.query(sql, (row, rowNumber) ->
        {
            String result = row.getString("result");
            int seasonId = row.getInt("season_id");
            Integer createdId = row.wasNull() ? null : seasonId;

            return new ProcedureResult(result, createdId);
        }, titleId, seasonNumber);

        return this.extractSingleResult(results);
    }

    @Override
    public ProcedureResult updateSeason(int id, int seasonNumber)
    {
        String sql = "CALL update_season(?, ?)";

        return this.callProcedureForResult(sql, id, seasonNumber);
    }

    @Override
    public ProcedureResult deleteSeason(int id)
    {
        String sql = "CALL delete_season(?)";

        return this.callProcedureForResult(sql, id);
    }

    private ProcedureResult callProcedureForResult(String sql, Object... arguments)
    {
        List<ProcedureResult> results = this.jdbcTemplate.query(sql, (row, rowNumber) ->
        {
            return new ProcedureResult(row.getString("result"), null);
        }, arguments);

        return this.extractSingleResult(results);
    }

    private ProcedureResult extractSingleResult(List<ProcedureResult> results)
    {
        if (results.isEmpty())
        {
            throw new IllegalStateException("Stored procedure returned no result.");
        }

        return results.get(0);
    }

    private Season createSeason(ResultSet row) throws SQLException
    {
        int id = row.getInt("season_id");
        int titleId = row.getInt("title_id");
        int seasonNumber = row.getInt("season_number");

        return new Season(id, titleId, seasonNumber);
    }
}
