package com.nhlstenden.streamflix.profile;

import java.util.List;

public interface ProfileRepository
{
    List<Profile> findAllByAccountId(int accountId);
}