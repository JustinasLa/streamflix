
package com.nhlstenden.streamflix.profile;

import com.nhlstenden.streamflix.openapi.OpenApiConfiguration;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.bind.annotation.ResponseStatus;

@Tag(name = "Profiles", description = "Account profiles")
@RestController
public class ProfileController
{
    private final ProfileService profileService;

    public ProfileController(ProfileService profileService)
    {
        this.profileService = profileService;
    }

    @Operation(summary = "List profiles belonging to the authenticated account")
    @ApiResponse(responseCode = "200", description = "Account profiles")
    @ApiResponse(responseCode = "401", description = "No valid token")
    @SecurityRequirement(name = OpenApiConfiguration.BEARER_SCHEME_NAME)
    @GetMapping(value = "/v1/profiles", produces = {
        MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE
    })
    public ProfileList getProfiles(@AuthenticationPrincipal Jwt jwt)
    {
        int accountId = Integer.parseInt(jwt.getSubject());

        List<Profile> profiles = this.profileService.getProfiles(accountId);

        return new ProfileList(profiles);
    }

    @Operation(summary = "Create a profile")
    @ApiResponse(responseCode = "201", description = "Profile created")
    @SecurityRequirement(name = OpenApiConfiguration.BEARER_SCHEME_NAME)
    @PostMapping("/v1/profiles")
    @ResponseStatus(HttpStatus.CREATED)
    public ProfileList createProfile(
        @AuthenticationPrincipal Jwt jwt,
        @Valid @RequestBody CreateProfileRequest request)
    {
        int accountId = Integer.parseInt(jwt.getSubject());

        try
        {
            this.profileService.createProfile(accountId, request);

            return new ProfileList(this.profileService.getProfiles(accountId));
        }
        catch (IllegalArgumentException exception)
        {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, exception.getMessage());
        }
    }

    @Operation(summary = "Update a profile")
    @ApiResponse(responseCode = "200", description = "Profile updated")
    @SecurityRequirement(name = OpenApiConfiguration.BEARER_SCHEME_NAME)
    @PutMapping("/v1/profiles/{profileId}")
    public ProfileList updateProfile(
        @AuthenticationPrincipal Jwt jwt,
        @PathVariable int profileId,
        @Valid @RequestBody UpdateProfileRequest request)
    {
        int accountId = Integer.parseInt(jwt.getSubject());

        boolean updated = this.profileService.updateProfile(
            accountId, profileId, request);

        if (!updated)
        {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Profile not found.");
        }

        return new ProfileList(this.profileService.getProfiles(accountId));
    }

    @Operation(summary = "Delete a profile")
    @ApiResponse(responseCode = "204", description = "Profile deleted")
    @SecurityRequirement(name = OpenApiConfiguration.BEARER_SCHEME_NAME)
    @DeleteMapping("/v1/profiles/{profileId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteProfile(
        @AuthenticationPrincipal Jwt jwt,
        @PathVariable int profileId)
    {
        int accountId = Integer.parseInt(jwt.getSubject());

        boolean deleted = this.profileService.deleteProfile(
            accountId, profileId);

        if (!deleted)
        {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Profile not found.");
        }
    }
}
