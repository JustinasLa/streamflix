package com.nhlstenden.streamflix.account;

import com.nhlstenden.streamflix.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.ErrorResponseException;

@Service
public class LoginService
{
    private static final String DUMMY_PASSWORD_HASH =
        "$2a$10$7EqJtq98hPqEX7fNZaFWoOhi5E2.q8bT8w5jG2xF4yK6mN8pQ0rS2";
    private static final String TOKEN_TYPE = "Bearer";
    private static final String LOCKED_RESULT = "LOCKED";
    private static final String INVALID_CREDENTIALS_DETAIL = "Email or password is incorrect.";
    private static final String ACCOUNT_LOCKED_DETAIL = "Too many wrong passwords. Try again later.";
    private static final String ACCOUNT_NOW_LOCKED_DETAIL =
        "Too many wrong passwords. The account is locked for 15 minutes.";
    private static final String ACCOUNT_DEACTIVATED_DETAIL = "This account has been deactivated.";
    private static final String EMAIL_NOT_VERIFIED_DETAIL = "Verify your email before logging in.";

    private final LoginRepository loginRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public LoginService(
        LoginRepository loginRepository,
        PasswordEncoder passwordEncoder,
        JwtService jwtService)
    {
        this.loginRepository = loginRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public LoginResponse login(String email, String password)
    {
        LoginAccount account = this.loginRepository.findLoginAccount(email);

        if (account == null)
        {
            this.passwordEncoder.matches(password, DUMMY_PASSWORD_HASH);

            throw this.createError(HttpStatus.UNAUTHORIZED, INVALID_CREDENTIALS_DETAIL);
        }

        if (account.isLocked())
        {
            throw this.createError(HttpStatus.LOCKED, ACCOUNT_LOCKED_DETAIL);
        }

        if (!this.passwordEncoder.matches(password, account.getPasswordHash()))
        {
            String result = this.loginRepository.recordFailedLogin(account.getAccountId());

            if (LOCKED_RESULT.equals(result))
            {
                throw this.createError(HttpStatus.LOCKED, ACCOUNT_NOW_LOCKED_DETAIL);
            }

            throw this.createError(HttpStatus.UNAUTHORIZED, INVALID_CREDENTIALS_DETAIL);
        }

        if (!account.isActive())
        {
            throw this.createError(HttpStatus.FORBIDDEN, ACCOUNT_DEACTIVATED_DETAIL);
        }

        if (!account.isVerified())
        {
            throw this.createError(HttpStatus.FORBIDDEN, EMAIL_NOT_VERIFIED_DETAIL);
        }

        this.loginRepository.recordSuccessfulLogin(account.getAccountId());
        String token = this.jwtService.createToken(account.getAccountId(), account.getRole());

        return new LoginResponse(token, TOKEN_TYPE, JwtService.TOKEN_LIFETIME_SECONDS);
    }

    private ErrorResponseException createError(HttpStatus status, String detail)
    {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(status, detail);

        return new ErrorResponseException(status, problemDetail, null);
    }
}
