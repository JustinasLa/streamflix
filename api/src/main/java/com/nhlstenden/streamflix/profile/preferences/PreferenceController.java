
package com.nhlstenden.streamflix.profile.preferences;

import com.nhlstenden.streamflix.openapi.OpenApiConfiguration;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Profile Preferences", description = "Profile content preferences")
@RestController
public class PreferenceController
{
    private final PreferenceService preferenceService;

    public PreferenceController(PreferenceService preferenceService)
    {
        this.preferenceService = preferenceService;
    }

    @Operation(summary = "Get preferences for a profile")
    @ApiResponse(responseCode = "200", description = "Profile preferences")
    @ApiResponse(responseCode = "404", description = "Profile not found")
    @SecurityRequirement(name = OpenApiConfiguration.BEARER_SCHEME_NAME)
    @GetMapping("/v1/profiles/{profileId}/preferences")
    public PreferencesResponse getPreferences(
        @AuthenticationPrincipal Jwt jwt,
        @PathVariable int profileId)
    {
        int accountId = Integer.parseInt(jwt.getSubject());

        return this.preferenceService.getPreferences(accountId, profileId);
    }

    @Operation(summary = "Create or update profile preferences")
    @ApiResponse(responseCode = "200", description = "Preferences updated")
    @SecurityRequirement(name = OpenApiConfiguration.BEARER_SCHEME_NAME)
    @PutMapping("/v1/profiles/{profileId}/preferences")
    public PreferencesResponse setPreferences(
        @AuthenticationPrincipal Jwt jwt,
        @PathVariable int profileId,
        @Valid @RequestBody UpdatePreferencesRequest request)
    {
        int accountId = Integer.parseInt(jwt.getSubject());

        this.preferenceService.setPreferences(accountId, profileId, request);

        return this.preferenceService.getPreferences(accountId, profileId);
    }

    @Operation(summary = "Delete profile preferences")
    @ApiResponse(responseCode = "204", description = "Preferences deleted")
    @SecurityRequirement(name = OpenApiConfiguration.BEARER_SCHEME_NAME)
    @DeleteMapping("/v1/profiles/{profileId}/preferences")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletePreferences(
        @AuthenticationPrincipal Jwt jwt,
        @PathVariable int profileId)
    {
        int accountId = Integer.parseInt(jwt.getSubject());

        this.preferenceService.deletePreferences(accountId, profileId);
    }

    @Operation(summary = "Add a preferred genre")
    @ApiResponse(responseCode = "204", description = "Genre added")
    @SecurityRequirement(name = OpenApiConfiguration.BEARER_SCHEME_NAME)
    @PostMapping("/v1/profiles/{profileId}/preferences/genres/{genreId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void addGenre(
        @AuthenticationPrincipal Jwt jwt,
        @PathVariable int profileId,
        @PathVariable int genreId)
    {
        int accountId = Integer.parseInt(jwt.getSubject());

        this.preferenceService.addGenre(accountId, profileId, genreId);
    }

    @Operation(summary = "Remove a preferred genre")
    @ApiResponse(responseCode = "204", description = "Genre removed")
    @SecurityRequirement(name = OpenApiConfiguration.BEARER_SCHEME_NAME)
    @DeleteMapping("/v1/profiles/{profileId}/preferences/genres/{genreId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeGenre(
        @AuthenticationPrincipal Jwt jwt,
        @PathVariable int profileId,
        @PathVariable int genreId)
    {
        int accountId = Integer.parseInt(jwt.getSubject());

        this.preferenceService.removeGenre(accountId, profileId, genreId);
    }

    @Operation(summary = "Add a viewing-guideline filter")
    @ApiResponse(responseCode = "204", description = "Guideline filter added")
    @SecurityRequirement(name = OpenApiConfiguration.BEARER_SCHEME_NAME)
    @PostMapping("/v1/profiles/{profileId}/preferences/guidelines/{guidelineId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void addGuidelineFilter(
        @AuthenticationPrincipal Jwt jwt,
        @PathVariable int profileId,
        @PathVariable int guidelineId)
    {
        int accountId = Integer.parseInt(jwt.getSubject());

        this.preferenceService.addGuidelineFilter(
            accountId, profileId, guidelineId);
    }

    @Operation(summary = "Remove a viewing-guideline filter")
    @ApiResponse(responseCode = "204", description = "Guideline filter removed")
    @SecurityRequirement(name = OpenApiConfiguration.BEARER_SCHEME_NAME)
    @DeleteMapping("/v1/profiles/{profileId}/preferences/guidelines/{guidelineId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeGuidelineFilter(
        @AuthenticationPrincipal Jwt jwt,
        @PathVariable int profileId,
        @PathVariable int guidelineId)
    {
        int accountId = Integer.parseInt(jwt.getSubject());

        this.preferenceService.removeGuidelineFilter(
            accountId, profileId, guidelineId);
    }
}
