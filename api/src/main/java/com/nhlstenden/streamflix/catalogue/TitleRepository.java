package com.nhlstenden.streamflix.catalogue;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class TitleRepository
{
    private static final String SELECT_COLUMNS =
        "SELECT title_id, name, title_type, minimum_age FROM catalogue_titles";

    private final JdbcTemplate jdbcTemplate;

    public TitleRepository(JdbcTemplate jdbcTemplate)
    {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Title> findAll()
    {
        String query = SELECT_COLUMNS + " ORDER BY title_id";

<<<<<<< Updated upstream
        return this.jdbcTemplate.query(sql, (row, rowNumber) ->
        {
            return this.createTitle(row);
        });
=======
        return this.jdbcTemplate.query(query, this::mapTitle);
    }

    public Optional<Title> findById(int id)
    {
        String query = SELECT_COLUMNS + " WHERE title_id = ?";
        List<Title> matchingTitles = this.jdbcTemplate.query(query, this::mapTitle, id);

        return matchingTitles.stream().findFirst();
    }

    private Title mapTitle(ResultSet row, int rowNumber) throws SQLException
    {
        int id = row.getInt("title_id");
        String name = row.getString("name");
        String type = row.getString("title_type");
        int minimumAge = row.getInt("minimum_age");

        return new Title(id, name, type, minimumAge);
>>>>>>> Stashed changes
    }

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
