package com.nhlstenden.streamflix.catalogue;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcTitleRepository implements TitleRepository
{
    private final JdbcTemplate jdbcTemplate;

    public JdbcTitleRepository(JdbcTemplate jdbcTemplate)
    {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<Title> findAll()
    {
        String sql = "SELECT title_id, name, title_type, minimum_age FROM catalogue_titles ORDER BY title_id";

        return this.jdbcTemplate.query(sql, (row, rowNumber) ->
        {
            return this.createTitle(row);
        });
    }

    @Override
    public Title findById(int id)
    {
        String sql = "SELECT title_id, name, title_type, minimum_age FROM catalogue_titles WHERE title_id = ?";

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

    private Title createTitle(ResultSet row) throws SQLException
    {
        int id = row.getInt("title_id");
        String name = row.getString("name");
        String type = row.getString("title_type");
        int minimumAge = row.getInt("minimum_age");

        return new Title(id, name, type, minimumAge);
    }
}
