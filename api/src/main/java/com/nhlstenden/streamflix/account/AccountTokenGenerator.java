package com.nhlstenden.streamflix.account;

import java.security.SecureRandom;
import java.util.Base64;
import org.springframework.stereotype.Component;

@Component
public class AccountTokenGenerator
{
    private static final int TOKEN_BYTE_LENGTH = 32;
    private static final Base64.Encoder BASE64_ENCODER = Base64.getUrlEncoder().withoutPadding();

    private final SecureRandom secureRandom;

    public AccountTokenGenerator()
    {
        this.secureRandom = new SecureRandom();
    }

    public String generateToken()
    {
        byte[] randomBytes = new byte[TOKEN_BYTE_LENGTH];
        this.secureRandom.nextBytes(randomBytes);

        return BASE64_ENCODER.encodeToString(randomBytes);
    }
}
