package com.nhlstenden.streamflix.account;

import com.nhlstenden.streamflix.security.JwtService;
import com.nhlstenden.streamflix.security.SecurityConfiguration;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.web.ErrorResponseException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LoginServiceTest
{
    private static final int ACCOUNT_ID = 42;
    private static final String EMAIL = "viewer@example.com";
    private static final String PASSWORD = "CorrectPassword123!";
    private static final String WRONG_PASSWORD = "WrongPassword123!";
    private static final String PASSWORD_HASH = "$2a$10$7EqJtq98hPqEX7fNZaFWoOHi6M1zT4Z7r5S9z4t2r1q3w5e7r9t1u";
    private static final String ROLE = "USER";
    private static final String TEST_JWT_SECRET = "test-jwt-secret-key-with-at-least-32-bytes";

    @Mock
    private LoginRepository loginRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    private LoginService loginService;

    @BeforeEach
    void setUp()
    {
        this.loginService = new LoginService(this.loginRepository, this.passwordEncoder, this.jwtService);
    }

    @Test
    void login_withUnknownEmail_checksDummyPasswordAndThrowsUnauthorized()
    {
        when(this.loginRepository.findLoginAccount(EMAIL)).thenReturn(null);
        when(this.passwordEncoder.matches(eq(PASSWORD), anyString())).thenReturn(false);

        ErrorResponseException exception = assertThrows(
            ErrorResponseException.class,
            () -> this.loginService.login(EMAIL, PASSWORD)
        );

        assertEquals(HttpStatus.UNAUTHORIZED, exception.getStatusCode());
        assertEquals("Email or password is incorrect.", exception.getBody().getDetail());

        ArgumentCaptor<String> hashCaptor = ArgumentCaptor.forClass(String.class);
        verify(this.passwordEncoder, times(1)).matches(eq(PASSWORD), hashCaptor.capture());
        assertNotNull(hashCaptor.getValue());
        assertFalse(hashCaptor.getValue().isBlank());
        assertFalse(new BCryptPasswordEncoder().matches(PASSWORD, hashCaptor.getValue()));

        verify(this.loginRepository, never()).recordFailedLogin(anyInt());
        verify(this.loginRepository, never()).recordSuccessfulLogin(anyInt());
        verifyNoInteractions(this.jwtService);
    }

    @Test
    void login_withLockedAccount_skipsPasswordCheckAndThrowsLocked()
    {
        LoginAccount lockedAccount = new LoginAccount(
            ACCOUNT_ID,
            PASSWORD_HASH,
            ROLE,
            true,
            true,
            true,
            LocalDateTime.now().plusMinutes(15)
        );
        when(this.loginRepository.findLoginAccount(EMAIL)).thenReturn(lockedAccount);

        ErrorResponseException exception = assertThrows(
            ErrorResponseException.class,
            () -> this.loginService.login(EMAIL, PASSWORD)
        );

        assertEquals(HttpStatus.LOCKED, exception.getStatusCode());
        assertEquals("Too many wrong passwords. Try again later.", exception.getBody().getDetail());

        verifyNoInteractions(this.passwordEncoder);
        verify(this.loginRepository, never()).recordFailedLogin(anyInt());
        verify(this.loginRepository, never()).recordSuccessfulLogin(anyInt());
        verifyNoInteractions(this.jwtService);
    }

    @Test
    void login_withWrongPasswordBeforeLockout_recordsFailureAndThrowsUnauthorized()
    {
        LoginAccount account = this.createActiveVerifiedAccount();
        when(this.loginRepository.findLoginAccount(EMAIL)).thenReturn(account);
        when(this.passwordEncoder.matches(WRONG_PASSWORD, PASSWORD_HASH)).thenReturn(false);
        when(this.loginRepository.recordFailedLogin(ACCOUNT_ID)).thenReturn("OK");

        ErrorResponseException exception = assertThrows(
            ErrorResponseException.class,
            () -> this.loginService.login(EMAIL, WRONG_PASSWORD)
        );

        assertEquals(HttpStatus.UNAUTHORIZED, exception.getStatusCode());
        assertEquals("Email or password is incorrect.", exception.getBody().getDetail());

        verify(this.passwordEncoder, times(1)).matches(WRONG_PASSWORD, PASSWORD_HASH);
        verify(this.loginRepository, times(1)).recordFailedLogin(ACCOUNT_ID);
        verify(this.loginRepository, never()).recordSuccessfulLogin(anyInt());
        verifyNoInteractions(this.jwtService);
    }

    @Test
    void login_withWrongPasswordTriggeringLockout_recordsFailureAndThrowsLocked()
    {
        LoginAccount account = this.createActiveVerifiedAccount();
        when(this.loginRepository.findLoginAccount(EMAIL)).thenReturn(account);
        when(this.passwordEncoder.matches(WRONG_PASSWORD, PASSWORD_HASH)).thenReturn(false);
        when(this.loginRepository.recordFailedLogin(ACCOUNT_ID)).thenReturn("LOCKED");

        ErrorResponseException exception = assertThrows(
            ErrorResponseException.class,
            () -> this.loginService.login(EMAIL, WRONG_PASSWORD)
        );

        assertEquals(HttpStatus.LOCKED, exception.getStatusCode());
        assertEquals(
            "Too many wrong passwords. The account is locked for 15 minutes.",
            exception.getBody().getDetail()
        );

        verify(this.passwordEncoder, times(1)).matches(WRONG_PASSWORD, PASSWORD_HASH);
        verify(this.loginRepository, times(1)).recordFailedLogin(ACCOUNT_ID);
        verify(this.loginRepository, never()).recordSuccessfulLogin(anyInt());
        verifyNoInteractions(this.jwtService);
    }

    @Test
    void login_withWrongPasswordOnInactiveUnverifiedAccount_recordsFailureAndThrowsUnauthorized()
    {
        LoginAccount inactiveUnverifiedAccount = new LoginAccount(
            ACCOUNT_ID,
            PASSWORD_HASH,
            ROLE,
            false,
            false,
            false,
            null
        );
        when(this.loginRepository.findLoginAccount(EMAIL)).thenReturn(inactiveUnverifiedAccount);
        when(this.passwordEncoder.matches(WRONG_PASSWORD, PASSWORD_HASH)).thenReturn(false);
        when(this.loginRepository.recordFailedLogin(ACCOUNT_ID)).thenReturn("OK");

        ErrorResponseException exception = assertThrows(
            ErrorResponseException.class,
            () -> this.loginService.login(EMAIL, WRONG_PASSWORD)
        );

        assertEquals(HttpStatus.UNAUTHORIZED, exception.getStatusCode());
        assertEquals("Email or password is incorrect.", exception.getBody().getDetail());

        verify(this.loginRepository, times(1)).recordFailedLogin(ACCOUNT_ID);
        verify(this.loginRepository, never()).recordSuccessfulLogin(anyInt());
        verifyNoInteractions(this.jwtService);
    }

    @Test
    void login_withRightPasswordAndInactiveAccount_throwsForbiddenWithoutRecordingSuccess()
    {
        LoginAccount inactiveAccount = new LoginAccount(
            ACCOUNT_ID,
            PASSWORD_HASH,
            ROLE,
            false,
            false,
            false,
            null
        );
        when(this.loginRepository.findLoginAccount(EMAIL)).thenReturn(inactiveAccount);
        when(this.passwordEncoder.matches(PASSWORD, PASSWORD_HASH)).thenReturn(true);

        ErrorResponseException exception = assertThrows(
            ErrorResponseException.class,
            () -> this.loginService.login(EMAIL, PASSWORD)
        );

        assertEquals(HttpStatus.FORBIDDEN, exception.getStatusCode());
        assertEquals("This account has been deactivated.", exception.getBody().getDetail());

        verify(this.passwordEncoder, times(1)).matches(PASSWORD, PASSWORD_HASH);
        verify(this.loginRepository, never()).recordFailedLogin(anyInt());
        verify(this.loginRepository, never()).recordSuccessfulLogin(anyInt());
        verifyNoInteractions(this.jwtService);
    }

    @Test
    void login_withRightPasswordAndUnverifiedAccount_throwsForbiddenWithoutRecordingSuccess()
    {
        LoginAccount unverifiedAccount = new LoginAccount(
            ACCOUNT_ID,
            PASSWORD_HASH,
            ROLE,
            true,
            false,
            false,
            null
        );
        when(this.loginRepository.findLoginAccount(EMAIL)).thenReturn(unverifiedAccount);
        when(this.passwordEncoder.matches(PASSWORD, PASSWORD_HASH)).thenReturn(true);

        ErrorResponseException exception = assertThrows(
            ErrorResponseException.class,
            () -> this.loginService.login(EMAIL, PASSWORD)
        );

        assertEquals(HttpStatus.FORBIDDEN, exception.getStatusCode());
        assertEquals("Verify your email before logging in.", exception.getBody().getDetail());

        verify(this.passwordEncoder, times(1)).matches(PASSWORD, PASSWORD_HASH);
        verify(this.loginRepository, never()).recordFailedLogin(anyInt());
        verify(this.loginRepository, never()).recordSuccessfulLogin(anyInt());
        verifyNoInteractions(this.jwtService);
    }

    @Test
    void login_withValidCredentials_recordsSuccessAndReturnsBearerToken()
    {
        LoginAccount account = this.createActiveVerifiedAccount();
        when(this.loginRepository.findLoginAccount(EMAIL)).thenReturn(account);
        when(this.passwordEncoder.matches(PASSWORD, PASSWORD_HASH)).thenReturn(true);
        when(this.jwtService.createToken(ACCOUNT_ID, ROLE)).thenReturn("signed.jwt.token");

        LoginResponse response = this.loginService.login(EMAIL, PASSWORD);

        assertEquals("signed.jwt.token", response.getToken());
        assertEquals("Bearer", response.getTokenType());
        assertEquals(3600, response.getExpiresIn());

        verify(this.passwordEncoder, times(1)).matches(PASSWORD, PASSWORD_HASH);
        verify(this.loginRepository, times(1)).recordSuccessfulLogin(ACCOUNT_ID);
        verify(this.loginRepository, never()).recordFailedLogin(anyInt());
        verify(this.jwtService, times(1)).createToken(ACCOUNT_ID, ROLE);
    }

    @Test
    void login_afterThreeWrongPasswords_returnsUnauthorizedTwiceThenLocked()
    {
        LoginAccount unlockedAccount = this.createActiveVerifiedAccount();
        LoginAccount lockedAccount = new LoginAccount(
            ACCOUNT_ID,
            PASSWORD_HASH,
            ROLE,
            true,
            true,
            true,
            LocalDateTime.now().plusMinutes(15)
        );
        when(this.loginRepository.findLoginAccount(EMAIL))
            .thenReturn(unlockedAccount, unlockedAccount, unlockedAccount, lockedAccount);
        when(this.passwordEncoder.matches(WRONG_PASSWORD, PASSWORD_HASH)).thenReturn(false);
        when(this.loginRepository.recordFailedLogin(ACCOUNT_ID))
            .thenReturn("OK", "OK", "LOCKED");

        ErrorResponseException firstAttempt = assertThrows(
            ErrorResponseException.class,
            () -> this.loginService.login(EMAIL, WRONG_PASSWORD)
        );
        ErrorResponseException secondAttempt = assertThrows(
            ErrorResponseException.class,
            () -> this.loginService.login(EMAIL, WRONG_PASSWORD)
        );
        ErrorResponseException thirdAttempt = assertThrows(
            ErrorResponseException.class,
            () -> this.loginService.login(EMAIL, WRONG_PASSWORD)
        );
        ErrorResponseException fourthAttempt = assertThrows(
            ErrorResponseException.class,
            () -> this.loginService.login(EMAIL, PASSWORD)
        );

        assertEquals(HttpStatus.UNAUTHORIZED, firstAttempt.getStatusCode());
        assertEquals("Email or password is incorrect.", firstAttempt.getBody().getDetail());
        assertEquals(HttpStatus.UNAUTHORIZED, secondAttempt.getStatusCode());
        assertEquals("Email or password is incorrect.", secondAttempt.getBody().getDetail());
        assertEquals(HttpStatus.LOCKED, thirdAttempt.getStatusCode());
        assertEquals(
            "Too many wrong passwords. The account is locked for 15 minutes.",
            thirdAttempt.getBody().getDetail()
        );
        assertEquals(HttpStatus.LOCKED, fourthAttempt.getStatusCode());
        assertEquals("Too many wrong passwords. Try again later.", fourthAttempt.getBody().getDetail());

        verify(this.passwordEncoder, times(3)).matches(WRONG_PASSWORD, PASSWORD_HASH);
        verify(this.loginRepository, times(3)).recordFailedLogin(ACCOUNT_ID);
        verify(this.loginRepository, never()).recordSuccessfulLogin(anyInt());
        verifyNoInteractions(this.jwtService);
    }

    @Test
    void login_withRealJwtService_returnsDecodableTokenWithAccountIdAndRole()
    {
        SecurityConfiguration securityConfiguration = new SecurityConfiguration(TEST_JWT_SECRET);
        JwtService realJwtService = new JwtService(securityConfiguration.jwtEncoder());
        JwtDecoder jwtDecoder = securityConfiguration.jwtDecoder();
        LoginService serviceWithRealJwt = new LoginService(
            this.loginRepository,
            this.passwordEncoder,
            realJwtService
        );
        LoginAccount account = this.createActiveVerifiedAccount();
        when(this.loginRepository.findLoginAccount(EMAIL)).thenReturn(account);
        when(this.passwordEncoder.matches(PASSWORD, PASSWORD_HASH)).thenReturn(true);

        LoginResponse response = serviceWithRealJwt.login(EMAIL, PASSWORD);
        Jwt decodedToken = jwtDecoder.decode(response.getToken());

        assertEquals(Integer.toString(ACCOUNT_ID), decodedToken.getSubject());
        assertEquals(ROLE, decodedToken.getClaimAsString("role"));
        assertEquals("Bearer", response.getTokenType());
        assertEquals(JwtService.TOKEN_LIFETIME_SECONDS, response.getExpiresIn());

        verify(this.loginRepository, times(1)).recordSuccessfulLogin(ACCOUNT_ID);
    }

    private LoginAccount createActiveVerifiedAccount()
    {
        return new LoginAccount(
            ACCOUNT_ID,
            PASSWORD_HASH,
            ROLE,
            true,
            true,
            false,
            null
        );
    }
}
