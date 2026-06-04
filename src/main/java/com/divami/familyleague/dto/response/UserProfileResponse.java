package com.divami.familyleague.dto.response;

import lombok.Builder;
import lombok.Getter;
import java.util.List;

@Getter
@Builder
public class UserProfileResponse {
    private Long id;
    private String username;
    private String email;
    private String avatarName;
    private String profilePicUrl;
    private List<String> roles;
}
