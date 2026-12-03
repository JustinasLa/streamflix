package com.nhlstenden.streamflix.account;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcLoginRepository implements LoginRepository
{
    private final JdbcTemplate jdbcTemplate;

    public JdbcLoginRepository(JdbcTemplate jdbcTemplate)
    {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public LoginAccount findLoginAccount(String email)
    {
        String sql = "CALL get_login_account(?)";

        List<LoginAccount> accounts = this.jdbcTemplate.query(sql, (row, rowNumber) ->
        {
            return this.createLoginAccount(row);
        }, email);

        if (accounts.isEmpty())
        {
            return null;
        }

        return accounts.get(0);
    }

    @Override
    public void recordSuccessfulLogin(int accountId)
    {
        String sql = "CALL record_successful_login(?)";

        this.jdbcTemplate.query(sql, (row, rowNumber) ->
        {
            return row.getString("result");
        }, accountId);
    }

    @Override
    public String recordFailedLogin(int accountId)
    {
        String sql = "CALL record_failed_login(?)";

        List<String> results = this.jdbcTemplate.query(sql, (row, rowNumber) ->
        {
            return row.getString("result");
        }, accountId);

        if (results.isEmpty())
        {
            return null;
        }

        return results.get(0);
    }

    private LoginAccount createLoginAccount(ResultSet row) throws SQLException
    {
        int accountId = row.getInt("account_id");
        String passwordHash = row.getString("password_hash");
        String role = row.getString("api_role");
        boolean active = row.getBoolean("is_active");
        boolean verified = row.getBoolean("is_verified");
        boolean locked = row.getBoolean("is_locked");
        Timestamp lockedUntilTimestamp = row.getTimestamp("locked_until");
        LocalDateTime lockedUntil = null;

        if (lockedUntilTimestamp != null)
        {
            lockedUntil = lockedUntilTimestamp.toLocalDateTime();
        }

        return new LoginAccount(accountId, passwordHash, role, active, verified, locked, lockedUntil);
    }
}
