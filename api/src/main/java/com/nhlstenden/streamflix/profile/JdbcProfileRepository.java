
package com.nhlstenden.streamflix.profile;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcProfileRepository implements ProfileRepository
{
    private final JdbcTemplate jdbcTemplate;

    public JdbcProfileRepository(JdbcTemplate jdbcTemplate)
    {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<Profile> findAllByAccountId(int accountId)
    {
        String sql = """
            SELECT profile_id, display_name, age_classification_id,
                   minimum_age, image_url
            FROM account_profiles
            WHERE account_id = ?
            ORDER BY profile_id
            """;

        return this.jdbcTemplate.query(sql, (row, rowNumber) ->
        {
            return this.createProfile(row);
        }, accountId);
    }

    @Override
    public int addProfile(
        int accountId,
        String displayName,
        int ageClassificationId,
        String imageUrl)
    {
        return this.jdbcTemplate.queryForObject(
            "CALL add_profile(?, ?, ?, ?)",
            (row, rowNumber) ->
            {
                String result = row.getString("result");

                if (!"OK".equals(result))
                {
                    throw new IllegalArgumentException(result);
                }

                return row.getInt("profile_id");
            },
            accountId,
            displayName,
            ageClassificationId,
            imageUrl);
    }

    @Override
    public boolean updateProfile(
        int accountId,
        int profileId,
        String displayName,
        int ageClassificationId,
        String imageUrl)
    {
        String result = this.jdbcTemplate.queryForObject(
            "CALL update_profile(?, ?, ?, ?, ?)",
            (row, rowNumber) -> row.getString("result"),
            accountId,
            profileId,
            displayName,
            ageClassificationId,
            imageUrl);

        return "OK".equals(result);
    }

    @Override
    public boolean deleteProfile(int accountId, int profileId)
    {
        String result = this.jdbcTemplate.queryForObject(
            "CALL delete_profile(?, ?)",
            (row, rowNumber) -> row.getString("result"),
            accountId,
            profileId);

        return "OK".equals(result);
    }

    private Profile createProfile(ResultSet row) throws SQLException
    {
        return new Profile(
            row.getInt("profile_id"),
            row.getString("display_name"),
            row.getInt("age_classification_id"),
            row.getInt("minimum_age"),
            row.getString("image_url"));
    }
}
