
package com.nhlstenden.streamflix.profile;

import com.nhlstenden.streamflix.openapi.OpenApiConfiguration;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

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
}
