package com.nhlstenden.streamflix.account;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class PasswordResetService
{
    private static final String RESULT_OK = "OK";
    private static final String RESULT_UNKNOWN_EMAIL = "UNKNOWN_EMAIL";

    private final PasswordResetRepository passwordResetRepository;
    private final AccountTokenGenerator accountTokenGenerator;
    private final EmailOutbox emailOutbox;
    private final PasswordEncoder passwordEncoder;

    public PasswordResetService(
        PasswordResetRepository passwordResetRepository,
        AccountTokenGenerator accountTokenGenerator,
        EmailOutbox emailOutbox,
        PasswordEncoder passwordEncoder)
    {
        this.passwordResetRepository = passwordResetRepository;
        this.accountTokenGenerator = accountTokenGenerator;
        this.emailOutbox = emailOutbox;
        this.passwordEncoder = passwordEncoder;
    }

    public void requestReset(String email)
    {
        String token = this.accountTokenGenerator.generateToken();
        String result = this.passwordResetRepository.requestPasswordReset(email, token);

        if (RESULT_OK.equals(result))
        {
            this.emailOutbox.sendPasswordResetLink(email, token);
        }
        else if (!RESULT_UNKNOWN_EMAIL.equals(result))
        {
            throw new IllegalStateException("Unexpected password reset request result: " + result);
        }
    }

    public void resetPassword(String token, String newPassword)
    {
        String newPasswordHash = this.passwordEncoder.encode(newPassword);
        String result = this.passwordResetRepository.resetPassword(token, newPasswordHash);

        if (!RESULT_OK.equals(result))
        {
            throw new AccountTokenException(result);
        }
    }
}
