package com.nhlstenden.streamflix.account;

import java.util.Base64;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AccountTokenGeneratorTest
{
    private static final int EXPECTED_TOKEN_LENGTH = 43;
    private static final int EXPECTED_RAW_BYTE_LENGTH = 32;
    private static final Pattern URL_SAFE_BASE64_PATTERN = Pattern.compile("^[A-Za-z0-9_-]{43}$");

    private final AccountTokenGenerator accountTokenGenerator = new AccountTokenGenerator();

    @Test
    void generateToken_whenCalled_returns43CharacterUrlSafeToken()
    {
        String token = this.accountTokenGenerator.generateToken();

        assertEquals(EXPECTED_TOKEN_LENGTH, token.length());
        assertTrue(URL_SAFE_BASE64_PATTERN.matcher(token).matches());
        assertEquals(EXPECTED_RAW_BYTE_LENGTH, Base64.getUrlDecoder().decode(token).length);
    }

    @Test
    void generateToken_whenCalledTwice_returnsDistinctTokens()
    {
        String firstToken = this.accountTokenGenerator.generateToken();
        String secondToken = this.accountTokenGenerator.generateToken();

        assertNotEquals(firstToken, secondToken);
    }
}
