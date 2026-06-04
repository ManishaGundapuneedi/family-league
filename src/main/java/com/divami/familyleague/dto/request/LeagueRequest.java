package com.divami.familyleague.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LeagueRequest {

    @NotBlank(message = "League name is required")
    @Size(max = 100, message = "Name must not exceed 100 characters")
    private String name;

    @NotNull(message = "Sport ID is required")
    private Long sportId;

    @Size(max = 500, message = "Description must not exceed 500 characters")
    private String description;
}
