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
}