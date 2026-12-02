package com.nhlstenden.streamflix.account;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class VerificationLinkRequest
{
    @NotBlank
    @Email
    @Size(max = 254)
    private String email;

    public VerificationLinkRequest()
    {
    }

    public String getEmail()
    {
        return this.email;
    }

    public void setEmail(String email)
    {
        this.email = email;
    }
}
