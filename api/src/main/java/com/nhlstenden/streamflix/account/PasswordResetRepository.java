package com.nhlstenden.streamflix.account;

public interface PasswordResetRepository
{
    String requestPasswordReset(String email, String token);

    String resetPassword(String token, String newPasswordHash);
}
