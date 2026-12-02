package com.nhlstenden.streamflix.account;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class NewPasswordRequest
{
    @NotBlank
    @Size(max = 100)
    private String token;

    @NotBlank
    @Size(min = 8, max = 72)
    private String newPassword;

    public NewPasswordRequest()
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

    public String getNewPassword()
    {
        return this.newPassword;
    }

    public void setNewPassword(String newPassword)
    {
        this.newPassword = newPassword;
    }
}
