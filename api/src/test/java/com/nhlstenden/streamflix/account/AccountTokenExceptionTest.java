package com.nhlstenden.streamflix.account;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AccountTokenExceptionTest
{
    @Test
    void constructor_withInvalidToken_returnsBadRequestWithExpectedDetail()
    {
        AccountTokenException exception = new AccountTokenException("INVALID_TOKEN");

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        assertEquals("This link is not valid.", exception.getBody().getDetail());
    }

    @Test
    void constructor_withTokenUsed_returnsBadRequestWithExpectedDetail()
    {
        AccountTokenException exception = new AccountTokenException("TOKEN_USED");

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        assertEquals("This link has already been used.", exception.getBody().getDetail());
    }

    @Test
    void constructor_withTokenExpired_returnsBadRequestWithExpectedDetail()
    {
        AccountTokenException exception = new AccountTokenException("TOKEN_EXPIRED");

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        assertEquals("This link has expired.", exception.getBody().getDetail());
    }

    @Test
    void constructor_withUnexpectedResult_throwsIllegalArgumentException()
    {
        assertThrows(IllegalArgumentException.class, () -> new AccountTokenException("SOMETHING_ELSE"));
    }
}
