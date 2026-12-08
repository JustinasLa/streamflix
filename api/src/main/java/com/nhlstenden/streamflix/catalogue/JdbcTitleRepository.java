package com.nhlstenden.streamflix.catalogue;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcTitleRepository implements TitleRepository
{
    private static final String SELECT_COLUMNS =
        "title_id, name, title_type, minimum_age, age_classification_id, duration_minutes, tvmaze_id";

    private final JdbcTemplate jdbcTemplate;

    public JdbcTitleRepository(JdbcTemplate jdbcTemplate)
    {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<Title> findAll()
    {
        String sql = "SELECT " + SELECT_COLUMNS + " FROM catalogue_titles ORDER BY title_id";

        return this.jdbcTemplate.query(sql, (row, rowNumber) ->
        {
            return this.createTitle(row);
        });
    }

    @Override
    public Title findById(int id)
    {
        String sql = "SELECT " + SELECT_COLUMNS + " FROM catalogue_titles WHERE title_id = ?";

        List<Title> titles = this.jdbcTemplate.query(sql, (row, rowNumber) ->
        {
            return this.createTitle(row);
        }, id);

        if (titles.isEmpty())
        {
            return null;
        }

        return titles.get(0);
    }

    @Override
    public ProcedureResult addTitle(
        String name,
        String type,
        int ageClassificationId,
        Integer durationMinutes,
        Integer tvmazeId)
    {
        String sql = "CALL add_title(?, ?, ?, ?, ?)";

        List<ProcedureResult> results = this.jdbcTemplate.query(sql, (row, rowNumber) ->
        {
            String result = row.getString("result");
            Integer titleId = row.getObject("title_id", Integer.class);

            return new ProcedureResult(result, titleId);
        }, name, type, ageClassificationId, durationMinutes, tvmazeId);

        if (results.isEmpty())
        {
            throw new IllegalStateException("Stored procedure returned no result.");
        }

        return results.get(0);
    }

    @Override
    public ProcedureResult updateTitle(
        int id,
        String name,
        int ageClassificationId,
        Integer durationMinutes,
        Integer tvmazeId)
    {
        String sql = "CALL update_title(?, ?, ?, ?, ?)";

        return this.callProcedureForResult(sql, id, name, ageClassificationId, durationMinutes, tvmazeId);
    }

    @Override
    public ProcedureResult deleteTitle(int id)
    {
        String sql = "CALL delete_title(?)";

        return this.callProcedureForResult(sql, id);
    }

    private ProcedureResult callProcedureForResult(String sql, Object... arguments)
    {
        List<ProcedureResult> results = this.jdbcTemplate.query(sql, (row, rowNumber) ->
        {
            return new ProcedureResult(row.getString("result"), null);
        }, arguments);

        if (results.isEmpty())
        {
            throw new IllegalStateException("Stored procedure returned no result.");
        }

        return results.get(0);
    }

    private Title createTitle(ResultSet row) throws SQLException
    {
        int id = row.getInt("title_id");
        String name = row.getString("name");
        String type = row.getString("title_type");
        int minimumAge = row.getInt("minimum_age");
        int ageClassificationId = row.getInt("age_classification_id");
        Integer durationMinutes = row.getObject("duration_minutes", Integer.class);
        Integer tvmazeId = row.getObject("tvmaze_id", Integer.class);

        return new Title(id, name, type, minimumAge, ageClassificationId, durationMinutes, tvmazeId);
    }
}
