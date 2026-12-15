
package com.nhlstenden.streamflix.profile.preferences;

public interface PreferenceRepository
{
    boolean profileExists(int accountId, int profileId);

    PreferencesResponse findByProfileId(int accountId, int profileId);

    void setPreferences(
        int accountId,
        int profileId,
        UpdatePreferencesRequest request);

    void deletePreferences(int accountId, int profileId);

    void addGenre(int accountId, int profileId, int genreId);

    void removeGenre(int accountId, int profileId, int genreId);

    void addGuidelineFilter(
        int accountId,
        int profileId,
        int viewingGuidelineId);

    void removeGuidelineFilter(
        int accountId,
        int profileId,
        int viewingGuidelineId);
}
