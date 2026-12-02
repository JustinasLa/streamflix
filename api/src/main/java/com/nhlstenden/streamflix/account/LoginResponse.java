package com.nhlstenden.streamflix.account;

import com.fasterxml.jackson.annotation.JsonRootName;

@JsonRootName("login")
public class LoginResponse
{
    private final String token;
    private final String tokenType;
    private final long expiresIn;

    public LoginResponse(String token, String tokenType, long expiresIn)
    {
        this.token = token;
        this.tokenType = tokenType;
        this.expiresIn = expiresIn;
    }

    public String getToken()
    {
        return this.token;
    }

    public String getTokenType()
    {
        return this.tokenType;
    }

    public long getExpiresIn()
    {
        return this.expiresIn;
    }
}
