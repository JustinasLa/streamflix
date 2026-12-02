package com.nhlstenden.streamflix.account;

import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class PasswordResetRepository
{
    private final JdbcTemplate jdbcTemplate;

    public PasswordResetRepository(JdbcTemplate jdbcTemplate)
    {
        this.jdbcTemplate = jdbcTemplate;
    }

    public String requestPasswordReset(String email, String token)
    {
        String sql = "CALL request_password_reset(?, ?)";

        List<String> results = this.jdbcTemplate.query(sql, (row, rowNumber) ->
        {
            return row.getString("result");
        }, email, token);

        return this.extractResult(results, "request_password_reset");
    }

    public String resetPassword(String token, String newPasswordHash)
    {
        String sql = "CALL reset_password(?, ?)";

        List<String> results = this.jdbcTemplate.query(sql, (row, rowNumber) ->
        {
            return row.getString("result");
        }, token, newPasswordHash);

        return this.extractResult(results, "reset_password");
    }

    private String extractResult(List<String> results, String procedureName)
    {
        if (results.isEmpty())
        {
            throw new IllegalStateException(procedureName + " returned no result.");
        }

        return results.get(0);
    }
}
