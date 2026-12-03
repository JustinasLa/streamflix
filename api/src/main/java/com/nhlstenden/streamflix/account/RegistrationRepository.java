package com.nhlstenden.streamflix.account;

public interface RegistrationRepository
{
    String registerAccount(String email, String passwordHash, String token);

    String verifyEmail(String token);

    String createVerificationToken(String email, String token);
}
