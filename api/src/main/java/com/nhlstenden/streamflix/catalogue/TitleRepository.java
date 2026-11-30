package com.nhlstenden.streamflix.catalogue;

import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class TitleRepository
{
    private final JdbcTemplate jdbcTemplate;

    public TitleRepository(JdbcTemplate jdbcTemplate)
    {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Title> findAll()
    {
        String sql = "SELECT title_id, name, title_type, minimum_age FROM catalogue_titles ORDER BY title_id";

        return this.jdbcTemplate.query(sql, (row, rowNumber) ->
        {
            long id = row.getLong("title_id");
            String name = row.getString("name");
            String type = row.getString("title_type");
            int minimumAge = row.getInt("minimum_age");

            return new Title(id, name, type, minimumAge);
        });
    }
}
