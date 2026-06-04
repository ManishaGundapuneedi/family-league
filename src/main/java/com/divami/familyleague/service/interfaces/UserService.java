package com.divami.familyleague.service.interfaces;

import com.divami.familyleague.dto.request.ProfileUpdateRequest;
import com.divami.familyleague.dto.response.UserProfileResponse;

public interface UserService {
    UserProfileResponse getMyProfile();
    UserProfileResponse updateMyProfile(ProfileUpdateRequest request);
}
