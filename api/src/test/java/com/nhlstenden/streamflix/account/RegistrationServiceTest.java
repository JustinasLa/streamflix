package com.nhlstenden.streamflix.account;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.ErrorResponseException;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RegistrationServiceTest
{
    @Mock
    private RegistrationRepository registrationRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AccountTokenGenerator accountTokenGenerator;

    @Mock
    private EmailOutbox emailOutbox;

    private RegistrationService registrationService;

    @BeforeEach
    void setUp()
    {
        this.registrationService = new RegistrationService(
            this.registrationRepository,
            this.passwordEncoder,
            this.accountTokenGenerator,
            this.emailOutbox);
    }

    @Test
    void register_withValidDetails_hashesPasswordAndSendsVerificationLink()
    {
        String email = "alice@example.com";
        String plainPassword = "PlainPassword123!";
        String hashedPassword = "$2a$10$hashedPasswordValueForTesting1234567890123456789012";
        String token = "generated-verification-token";

        when(this.passwordEncoder.encode(plainPassword)).thenReturn(hashedPassword);
        when(this.accountTokenGenerator.generateToken()).thenReturn(token);
        when(this.registrationRepository.registerAccount(email, hashedPassword, token)).thenReturn("OK");

        this.registrationService.register(email, plainPassword);

        ArgumentCaptor<String> emailCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> passwordHashCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> tokenCaptor = ArgumentCaptor.forClass(String.class);

        verify(this.passwordEncoder).encode(plainPassword);
        verify(this.registrationRepository).registerAccount(
            emailCaptor.capture(),
            passwordHashCaptor.capture(),
            tokenCaptor.capture());

        assertEquals(email, emailCaptor.getValue());
        assertEquals(hashedPassword, passwordHashCaptor.getValue());
        assertNotEquals(plainPassword, passwordHashCaptor.getValue());
        assertEquals(token, tokenCaptor.getValue());

        verify(this.emailOutbox).sendVerificationLink(email, token);
    }

    @Test
    void register_whenEmailTaken_throwsConflictAndDoesNotSendEmail()
    {
        String email = "alice@example.com";
        String plainPassword = "PlainPassword123!";
        String hashedPassword = "$2a$10$hashedPasswordValueForTesting1234567890123456789012";
        String token = "generated-verification-token";

        when(this.passwordEncoder.encode(plainPassword)).thenReturn(hashedPassword);
        when(this.accountTokenGenerator.generateToken()).thenReturn(token);
        when(this.registrationRepository.registerAccount(email, hashedPassword, token)).thenReturn("EMAIL_TAKEN");

        ErrorResponseException exception = assertThrows(
            ErrorResponseException.class,
            () -> this.registrationService.register(email, plainPassword));

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        assertEquals("An account with this email already exists.", exception.getBody().getDetail());
        verifyNoInteractions(this.emailOutbox);
    }

    @Test
    void register_whenUnexpectedResult_throwsIllegalStateAndDoesNotSendEmail()
    {
        String email = "alice@example.com";
        String plainPassword = "PlainPassword123!";
        String hashedPassword = "$2a$10$hashedPasswordValueForTesting1234567890123456789012";
        String token = "generated-verification-token";

        when(this.passwordEncoder.encode(plainPassword)).thenReturn(hashedPassword);
        when(this.accountTokenGenerator.generateToken()).thenReturn(token);
        when(this.registrationRepository.registerAccount(email, hashedPassword, token)).thenReturn("UNEXPECTED");

        assertThrows(
            IllegalStateException.class,
            () -> this.registrationService.register(email, plainPassword));

        verifyNoInteractions(this.emailOutbox);
    }

    @Test
    void verifyEmail_whenResultIsOk_completesWithoutError()
    {
        when(this.registrationRepository.verifyEmail("valid-token")).thenReturn("OK");

        assertDoesNotThrow(() -> this.registrationService.verifyEmail("valid-token"));

        verify(this.registrationRepository).verifyEmail("valid-token");
        verifyNoInteractions(this.emailOutbox);
    }

    @Test
    void verifyEmail_whenInvalidToken_throwsAccountTokenException()
    {
        when(this.registrationRepository.verifyEmail("invalid-token")).thenReturn("INVALID_TOKEN");

        AccountTokenException exception = assertThrows(
            AccountTokenException.class,
            () -> this.registrationService.verifyEmail("invalid-token"));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        assertEquals("This link is not valid.", exception.getBody().getDetail());
    }

    @Test
    void verifyEmail_whenTokenUsed_throwsAccountTokenException()
    {
        when(this.registrationRepository.verifyEmail("used-token")).thenReturn("TOKEN_USED");

        AccountTokenException exception = assertThrows(
            AccountTokenException.class,
            () -> this.registrationService.verifyEmail("used-token"));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        assertEquals("This link has already been used.", exception.getBody().getDetail());
    }

    @Test
    void verifyEmail_whenTokenExpired_throwsAccountTokenException()
    {
        when(this.registrationRepository.verifyEmail("expired-token")).thenReturn("TOKEN_EXPIRED");

        AccountTokenException exception = assertThrows(
            AccountTokenException.class,
            () -> this.registrationService.verifyEmail("expired-token"));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        assertEquals("This link has expired.", exception.getBody().getDetail());
    }

    @Test
    void sendNewVerificationLink_whenResultIsOk_sendsVerificationLink()
    {
        String email = "alice@example.com";
        String token = "new-verification-token";

        when(this.accountTokenGenerator.generateToken()).thenReturn(token);
        when(this.registrationRepository.createVerificationToken(email, token)).thenReturn("OK");

        this.registrationService.sendNewVerificationLink(email);

        verify(this.registrationRepository).createVerificationToken(email, token);
        verify(this.emailOutbox).sendVerificationLink(email, token);
    }

    @Test
    void sendNewVerificationLink_whenUnknownEmail_doesNotSendEmail()
    {
        String email = "unknown@example.com";
        String token = "new-verification-token";

        when(this.accountTokenGenerator.generateToken()).thenReturn(token);
        when(this.registrationRepository.createVerificationToken(email, token)).thenReturn("UNKNOWN_EMAIL");

        assertDoesNotThrow(() -> this.registrationService.sendNewVerificationLink(email));

        verify(this.registrationRepository).createVerificationToken(email, token);
        verifyNoInteractions(this.emailOutbox);
    }

    @Test
    void sendNewVerificationLink_whenAlreadyVerified_doesNotSendEmail()
    {
        String email = "verified@example.com";
        String token = "new-verification-token";

        when(this.accountTokenGenerator.generateToken()).thenReturn(token);
        when(this.registrationRepository.createVerificationToken(email, token)).thenReturn("ALREADY_VERIFIED");

        assertDoesNotThrow(() -> this.registrationService.sendNewVerificationLink(email));

        verify(this.registrationRepository).createVerificationToken(email, token);
        verifyNoInteractions(this.emailOutbox);
    }

    @Test
    void sendNewVerificationLink_whenUnexpectedResult_throwsIllegalStateException()
    {
        String email = "alice@example.com";
        String token = "new-verification-token";

        when(this.accountTokenGenerator.generateToken()).thenReturn(token);
        when(this.registrationRepository.createVerificationToken(email, token)).thenReturn("UNKNOWN_STATUS");

        assertThrows(
            IllegalStateException.class,
            () -> this.registrationService.sendNewVerificationLink(email));

        verifyNoInteractions(this.emailOutbox);
    }
}
