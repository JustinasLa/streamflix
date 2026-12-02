package com.nhlstenden.streamflix.account;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class EmailOutbox
{
    private static final Logger LOGGER = LoggerFactory.getLogger(EmailOutbox.class);
    private static final String APPLICATION_BASE_URL = "http://localhost:4100";

    public void sendVerificationLink(String email, String token)
    {
        String link = APPLICATION_BASE_URL + "/verify-email?token=" + token;
        LOGGER.info("Verification email for {}: {}", email, link);
    }

    public void sendPasswordResetLink(String email, String token)
    {
        String link = APPLICATION_BASE_URL + "/reset-password?token=" + token;
        LOGGER.info("Password reset email for {}: {}", email, link);
    }
}
