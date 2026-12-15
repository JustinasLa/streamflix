
package com.nhlstenden.streamflix.profile;

import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class ProfileService
{
    private final ProfileRepository profileRepository;

    public ProfileService(ProfileRepository profileRepository)
    {
        this.profileRepository = profileRepository;
    }

    public List<Profile> getProfiles(int accountId)
    {
        return this.profileRepository.findAllByAccountId(accountId);
    }

    public int createProfile(
        int accountId,
        CreateProfileRequest request)
    {
        return this.profileRepository.addProfile(
            accountId,
            request.getDisplayName(),
            request.getAgeClassificationId(),
            request.getImageUrl());
    }

    public boolean updateProfile(
        int accountId,
        int profileId,
        UpdateProfileRequest request)
    {
        return this.profileRepository.updateProfile(
            accountId,
            profileId,
            request.getDisplayName(),
            request.getAgeClassificationId(),
            request.getImageUrl());
    }

    public boolean deleteProfile(int accountId, int profileId)
    {
        return this.profileRepository.deleteProfile(accountId, profileId);
    }
}
