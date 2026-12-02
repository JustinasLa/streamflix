package com.nhlstenden.streamflix.account;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class VerifyEmailRequest
{
    @NotBlank
    @Size(max = 100)
    private String token;

    public VerifyEmailRequest()
    {
    }

    public String getToken()
    {
        return this.token;
    }

    public void setToken(String token)
    {
        this.token = token;
    }
}
