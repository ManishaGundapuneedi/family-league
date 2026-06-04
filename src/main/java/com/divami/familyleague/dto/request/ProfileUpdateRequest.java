package com.divami.familyleague.dto.request;

import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProfileUpdateRequest {

    @Size(max = 100, message = "Avatar name must not exceed 100 characters")
    private String avatarName;

    @Size(max = 500, message = "Profile pic URL must not exceed 500 characters")
    private String profilePicUrl;
}
