package com.nhlstenden.streamflix.account;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.ErrorResponseException;

@Service
public class RegistrationService
{
    private static final String EMAIL_TAKEN_DETAIL = "An account with this email already exists.";

    private final RegistrationRepository registrationRepository;
    private final PasswordEncoder passwordEncoder;
    private final AccountTokenGenerator accountTokenGenerator;
    private final EmailOutbox emailOutbox;

    public RegistrationService(
        RegistrationRepository registrationRepository,
        PasswordEncoder passwordEncoder,
        AccountTokenGenerator accountTokenGenerator,
        EmailOutbox emailOutbox)
    {
        this.registrationRepository = registrationRepository;
        this.passwordEncoder = passwordEncoder;
        this.accountTokenGenerator = accountTokenGenerator;
        this.emailOutbox = emailOutbox;
    }

    public void register(String email, String password)
    {
        String passwordHash = this.passwordEncoder.encode(password);
        String token = this.accountTokenGenerator.generateToken();
        String result = this.registrationRepository.registerAccount(email, passwordHash, token);

        if ("OK".equals(result))
        {
            this.emailOutbox.sendVerificationLink(email, token);
        }
        else if ("EMAIL_TAKEN".equals(result))
        {
            throw new ErrorResponseException(
                HttpStatus.CONFLICT,
                ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, EMAIL_TAKEN_DETAIL),
                null);
        }
        else
        {
            throw new IllegalStateException("Unexpected register_account result: " + result);
        }
    }

    public void verifyEmail(String token)
    {
        String result = this.registrationRepository.verifyEmail(token);

        if ("OK".equals(result))
        {
            return;
        }

        if ("INVALID_TOKEN".equals(result)
            || "TOKEN_USED".equals(result)
            || "TOKEN_EXPIRED".equals(result))
        {
            throw new AccountTokenException(result);
        }

        throw new IllegalStateException("Unexpected verify_email result: " + result);
    }

    public void sendNewVerificationLink(String email)
    {
        String token = this.accountTokenGenerator.generateToken();
        String result = this.registrationRepository.createVerificationToken(email, token);

        if ("OK".equals(result))
        {
            this.emailOutbox.sendVerificationLink(email, token);
        }
        else if (!"UNKNOWN_EMAIL".equals(result) && !"ALREADY_VERIFIED".equals(result))
        {
            throw new IllegalStateException("Unexpected create_verification_token result: " + result);
        }
    }
}
