package com.nhlstenden.streamflix.account;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Authentication")
@RestController
public class RegistrationController
{
    private static final String ACCOUNT_CREATED_MESSAGE =
        "Account created. Check your email to verify your account.";
    private static final String EMAIL_VERIFIED_MESSAGE =
        "Email verified. You can now log in.";
    private static final String VERIFICATION_LINK_SENT_MESSAGE =
        "If this email has an unverified account, a new link has been sent.";

    private final RegistrationService registrationService;

    public RegistrationController(RegistrationService registrationService)
    {
        this.registrationService = registrationService;
    }

    @Operation(summary = "Create an account and send a verification email")
    @ApiResponse(responseCode = "201", description = "Account created")
    @ApiResponse(responseCode = "400", description = "Email or password is missing or invalid")
    @ApiResponse(responseCode = "409", description = "This email is already registered")
    @PostMapping(
        value = "/v1/auth/register",
        consumes = {
            MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE
        },
        produces = {
            MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE
        })
    @ResponseStatus(HttpStatus.CREATED)
    public MessageResponse register(@Valid @RequestBody RegisterRequest request)
    {
        this.registrationService.register(request.getEmail(), request.getPassword());

        return new MessageResponse(ACCOUNT_CREATED_MESSAGE);
    }

    @Operation(summary = "Verify an email address with the token from the email")
    @ApiResponse(responseCode = "200", description = "Email verified")
    @ApiResponse(responseCode = "400", description = "Token is missing, invalid, used or expired")
    @PostMapping(
        value = "/v1/auth/verify-email",
        consumes = {
            MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE
        },
        produces = {
            MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE
        })
    public MessageResponse verifyEmail(@Valid @RequestBody VerifyEmailRequest request)
    {
        this.registrationService.verifyEmail(request.getToken());

        return new MessageResponse(EMAIL_VERIFIED_MESSAGE);
    }

    @Operation(summary = "Send a new verification email")
    @ApiResponse(responseCode = "202", description = "Sent if the account exists and is not verified yet")
    @ApiResponse(responseCode = "400", description = "Email is missing or invalid")
    @PostMapping(
        value = "/v1/auth/verification-link",
        consumes = {
            MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE
        },
        produces = {
            MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE
        })
    @ResponseStatus(HttpStatus.ACCEPTED)
    public MessageResponse sendVerificationLink(@Valid @RequestBody VerificationLinkRequest request)
    {
        this.registrationService.sendNewVerificationLink(request.getEmail());

        return new MessageResponse(VERIFICATION_LINK_SENT_MESSAGE);
    }
}
