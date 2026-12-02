package com.nhlstenden.streamflix.account;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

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
