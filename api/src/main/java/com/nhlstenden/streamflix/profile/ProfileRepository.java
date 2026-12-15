
package com.nhlstenden.streamflix.profile;

import java.util.List;

public interface ProfileRepository
{
    List<Profile> findAllByAccountId(int accountId);

    int addProfile(
        int accountId,
        String displayName,
        int ageClassificationId,
        String imageUrl);

    boolean updateProfile(
        int accountId,
        int profileId,
        String displayName,
        int ageClassificationId,
        String imageUrl);

    boolean deleteProfile(int accountId, int profileId);
}
