package com.nhlstenden.streamflix.account;

import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcRegistrationRepository implements RegistrationRepository
{
    private final JdbcTemplate jdbcTemplate;

    public JdbcRegistrationRepository(JdbcTemplate jdbcTemplate)
    {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public String registerAccount(String email, String passwordHash, String token)
    {
        String sql = "CALL register_account(?, ?, ?)";

        return this.callProcedureForResult(sql, email, passwordHash, token);
    }

    @Override
    public String verifyEmail(String token)
    {
        String sql = "CALL verify_email(?)";

        return this.callProcedureForResult(sql, token);
    }

    @Override
    public String createVerificationToken(String email, String token)
    {
        String sql = "CALL create_verification_token(?, ?)";

        return this.callProcedureForResult(sql, email, token);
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
