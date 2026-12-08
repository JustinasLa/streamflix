package com.nhlstenden.streamflix.account;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Authentication", description = "Log in and get a token")
@RestController
public class LoginController
{
    private final LoginService loginService;

    public LoginController(LoginService loginService)
    {
        this.loginService = loginService;
    }

    @Operation(summary = "Log in and get a JWT token")
    @ApiResponse(responseCode = "200", description = "Logged in, the response holds the token")
    @ApiResponse(responseCode = "400", description = "Email or password is missing or invalid")
    @ApiResponse(responseCode = "401", description = "Wrong email or password")
    @ApiResponse(responseCode = "403", description = "Account is deactivated or the email is not verified")
    @ApiResponse(responseCode = "423", description = "Account is locked after too many failed logins")
    @PostMapping(
        value = "/v1/auth/login",
        consumes = {
            MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE
        },
        produces = {
            MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE
        }
    )
    public LoginResponse login(@Valid @RequestBody LoginRequest request)
    {
        return this.loginService.login(request.getEmail(), request.getPassword());
    }
}
