
package com.nhlstenden.streamflix.profile.preferences;

import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

@Service
public class PreferenceService
{
    private final PreferenceRepository preferenceRepository;

    public PreferenceService(PreferenceRepository preferenceRepository)
    {
        this.preferenceRepository = preferenceRepository;
    }

    public PreferencesResponse getPreferences(int accountId, int profileId)
    {
        this.checkProfileExists(accountId, profileId);

        return this.preferenceRepository.findByProfileId(accountId, profileId);
    }

    public void setPreferences(
        int accountId,
        int profileId,
        UpdatePreferencesRequest request)
    {
        this.checkProfileExists(accountId, profileId);

        this.preferenceRepository.setPreferences(accountId, profileId, request);
    }

    public void deletePreferences(int accountId, int profileId)
    {
        this.checkProfileExists(accountId, profileId);

        this.preferenceRepository.deletePreferences(accountId, profileId);
    }

    public void addGenre(int accountId, int profileId, int genreId)
    {
        this.checkProfileExists(accountId, profileId);

        this.preferenceRepository.addGenre(accountId, profileId, genreId);
    }

    public void removeGenre(int accountId, int profileId, int genreId)
    {
        this.checkProfileExists(accountId, profileId);

        this.preferenceRepository.removeGenre(accountId, profileId, genreId);
    }

    public void addGuidelineFilter(
        int accountId,
        int profileId,
        int viewingGuidelineId)
    {
        this.checkProfileExists(accountId, profileId);

        this.preferenceRepository.addGuidelineFilter(
            accountId, profileId, viewingGuidelineId);
    }

    public void removeGuidelineFilter(
        int accountId,
        int profileId,
        int viewingGuidelineId)
    {
        this.checkProfileExists(accountId, profileId);

        this.preferenceRepository.removeGuidelineFilter(
            accountId, profileId, viewingGuidelineId);
    }

    private void checkProfileExists(int accountId, int profileId)
    {
        if (!this.preferenceRepository.profileExists(accountId, profileId))
        {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Profile not found.");
        }
    }
}
