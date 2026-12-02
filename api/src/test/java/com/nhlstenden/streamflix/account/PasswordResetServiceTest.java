package com.nhlstenden.streamflix.account;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PasswordResetServiceTest
{
    @Mock
    private PasswordResetRepository passwordResetRepository;

    @Mock
    private AccountTokenGenerator accountTokenGenerator;

    @Mock
    private EmailOutbox emailOutbox;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private PasswordResetService passwordResetService;

    @Test
    void requestReset_whenRepositoryReturnsOk_sendsPasswordResetLink()
    {
        when(this.accountTokenGenerator.generateToken()).thenReturn("reset-token-123");
        when(this.passwordResetRepository.requestPasswordReset("user@example.com", "reset-token-123"))
            .thenReturn("OK");

        this.passwordResetService.requestReset("user@example.com");

        verify(this.emailOutbox).sendPasswordResetLink("user@example.com", "reset-token-123");
    }

    @Test
    void requestReset_whenRepositoryReturnsUnknownEmail_doesNotSendLink()
    {
        when(this.accountTokenGenerator.generateToken()).thenReturn("reset-token-123");
        when(this.passwordResetRepository.requestPasswordReset("missing@example.com", "reset-token-123"))
            .thenReturn("UNKNOWN_EMAIL");

        this.passwordResetService.requestReset("missing@example.com");

        verifyNoInteractions(this.emailOutbox);
    }

    @Test
    void requestReset_whenRepositoryReturnsUnexpectedResult_throwsIllegalStateException()
    {
        when(this.accountTokenGenerator.generateToken()).thenReturn("reset-token-123");
        when(this.passwordResetRepository.requestPasswordReset("user@example.com", "reset-token-123"))
            .thenReturn("UNEXPECTED_RESULT");

        assertThrows(IllegalStateException.class, () ->
        {
            this.passwordResetService.requestReset("user@example.com");
        });

        verifyNoInteractions(this.emailOutbox);
    }

    @Test
    void resetPassword_whenRepositoryReturnsOk_storesEncodedPasswordHash()
    {
        String plainPassword = "correct-horse-battery";
        String encodedHash = "$2a$10$encodedPasswordHashValue";

        when(this.passwordEncoder.encode(plainPassword)).thenReturn(encodedHash);
        when(this.passwordResetRepository.resetPassword("valid-token", encodedHash)).thenReturn("OK");

        this.passwordResetService.resetPassword("valid-token", plainPassword);

        ArgumentCaptor<String> hashCaptor = ArgumentCaptor.forClass(String.class);
        verify(this.passwordResetRepository).resetPassword(eq("valid-token"), hashCaptor.capture());

        assertEquals(encodedHash, hashCaptor.getValue());
        assertNotEquals(plainPassword, hashCaptor.getValue());
    }

    @Test
    void resetPassword_whenTokenIsInvalid_throwsAccountTokenException()
    {
        when(this.passwordEncoder.encode("new-password")).thenReturn("$2a$10$hash");
        when(this.passwordResetRepository.resetPassword("bad-token", "$2a$10$hash"))
            .thenReturn("INVALID_TOKEN");

        AccountTokenException exception = assertThrows(AccountTokenException.class, () ->
        {
            this.passwordResetService.resetPassword("bad-token", "new-password");
        });

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        assertEquals("This link is not valid.", exception.getBody().getDetail());
    }

    @Test
    void resetPassword_whenTokenIsUsed_throwsAccountTokenException()
    {
        when(this.passwordEncoder.encode("new-password")).thenReturn("$2a$10$hash");
        when(this.passwordResetRepository.resetPassword("used-token", "$2a$10$hash"))
            .thenReturn("TOKEN_USED");

        AccountTokenException exception = assertThrows(AccountTokenException.class, () ->
        {
            this.passwordResetService.resetPassword("used-token", "new-password");
        });

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        assertEquals("This link has already been used.", exception.getBody().getDetail());
    }

    @Test
    void resetPassword_whenTokenIsExpired_throwsAccountTokenException()
    {
        when(this.passwordEncoder.encode("new-password")).thenReturn("$2a$10$hash");
        when(this.passwordResetRepository.resetPassword("expired-token", "$2a$10$hash"))
            .thenReturn("TOKEN_EXPIRED");

        AccountTokenException exception = assertThrows(AccountTokenException.class, () ->
        {
            this.passwordResetService.resetPassword("expired-token", "new-password");
        });

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        assertEquals("This link has expired.", exception.getBody().getDetail());
    }
}
