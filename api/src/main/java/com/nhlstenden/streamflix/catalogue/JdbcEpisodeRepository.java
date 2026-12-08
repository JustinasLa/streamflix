package com.nhlstenden.streamflix.catalogue;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcEpisodeRepository implements EpisodeRepository
{
    private final JdbcTemplate jdbcTemplate;

    public JdbcEpisodeRepository(JdbcTemplate jdbcTemplate)
    {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<Episode> findBySeasonId(int seasonId)
    {
        String sql = "SELECT episode_id, season_id, episode_number, name, duration_minutes"
            + " FROM catalogue_episodes WHERE season_id = ? ORDER BY episode_number";

        return this.jdbcTemplate.query(sql, (row, rowNumber) ->
        {
            return this.createEpisode(row);
        }, seasonId);
    }

    @Override
    public Episode findById(int id)
    {
        String sql = "SELECT episode_id, season_id, episode_number, name, duration_minutes"
            + " FROM catalogue_episodes WHERE episode_id = ?";

        List<Episode> episodes = this.jdbcTemplate.query(sql, (row, rowNumber) ->
        {
            return this.createEpisode(row);
        }, id);

        if (episodes.isEmpty())
        {
            return null;
        }

        return episodes.get(0);
    }

    @Override
    public ProcedureResult addEpisode(int seasonId, int episodeNumber, String name, int durationMinutes)
    {
        String sql = "CALL add_episode(?, ?, ?, ?)";

        List<ProcedureResult> results = this.jdbcTemplate.query(sql, (row, rowNumber) ->
        {
            String result = row.getString("result");
            int episodeId = row.getInt("episode_id");
            Integer createdId = row.wasNull() ? null : episodeId;

            return new ProcedureResult(result, createdId);
        }, seasonId, episodeNumber, name, durationMinutes);

        return this.extractSingleResult(results);
    }

    @Override
    public ProcedureResult updateEpisode(int id, int episodeNumber, String name, int durationMinutes)
    {
        String sql = "CALL update_episode(?, ?, ?, ?)";

        return this.callProcedureForResult(sql, id, episodeNumber, name, durationMinutes);
    }

    @Override
    public ProcedureResult deleteEpisode(int id)
    {
        String sql = "CALL delete_episode(?)";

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

    private Episode createEpisode(ResultSet row) throws SQLException
    {
        int id = row.getInt("episode_id");
        int seasonId = row.getInt("season_id");
        int episodeNumber = row.getInt("episode_number");
        String name = row.getString("name");
        int durationMinutes = row.getInt("duration_minutes");

        return new Episode(id, seasonId, episodeNumber, name, durationMinutes);
    }
}
