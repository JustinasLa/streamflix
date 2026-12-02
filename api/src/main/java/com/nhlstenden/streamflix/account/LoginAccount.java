package com.nhlstenden.streamflix.account;

import java.time.LocalDateTime;

public class LoginAccount
{
    private final int accountId;
    private final String passwordHash;
    private final String role;
    private final boolean active;
    private final boolean verified;
    private final boolean locked;
    private final LocalDateTime lockedUntil;

    public LoginAccount(
        int accountId,
        String passwordHash,
        String role,
        boolean active,
        boolean verified,
        boolean locked,
        LocalDateTime lockedUntil)
    {
        this.accountId = accountId;
        this.passwordHash = passwordHash;
        this.role = role;
        this.active = active;
        this.verified = verified;
        this.locked = locked;
        this.lockedUntil = lockedUntil;
    }

    public int getAccountId()
    {
        return this.accountId;
    }

    public String getPasswordHash()
    {
        return this.passwordHash;
    }

    public String getRole()
    {
        return this.role;
    }

    public boolean isActive()
    {
        return this.active;
    }

    public boolean isVerified()
    {
        return this.verified;
    }

    public boolean isLocked()
    {
        return this.locked;
    }

    public LocalDateTime getLockedUntil()
    {
        return this.lockedUntil;
    }
}
