package com.nhlstenden.streamflix.account;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PasswordResetController
{
    private static final String RESET_REQUESTED_MESSAGE =
        "If this email has an account, a reset link has been sent.";
    private static final String PASSWORD_CHANGED_MESSAGE =
        "Password changed. You can now log in.";

    private final PasswordResetService passwordResetService;

    public PasswordResetController(PasswordResetService passwordResetService)
    {
        this.passwordResetService = passwordResetService;
    }

    @PostMapping(
        value = "/v1/auth/password-reset-request",
        consumes = {
            MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE
        },
        produces = {
            MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE
        }
    )
    @ResponseStatus(HttpStatus.ACCEPTED)
    public MessageResponse requestPasswordReset(@Valid @RequestBody PasswordResetRequest request)
    {
        this.passwordResetService.requestReset(request.getEmail());

        return new MessageResponse(RESET_REQUESTED_MESSAGE);
    }

    @PostMapping(
        value = "/v1/auth/password-reset",
        consumes = {
            MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE
        },
        produces = {
            MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE
        }
    )
    public MessageResponse resetPassword(@Valid @RequestBody NewPasswordRequest request)
    {
        this.passwordResetService.resetPassword(request.getToken(), request.getNewPassword());

        return new MessageResponse(PASSWORD_CHANGED_MESSAGE);
    }
}
