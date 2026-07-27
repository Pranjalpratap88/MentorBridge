package com.myanatomy.sandboxpro.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MentorActivityDto {
    private String id;
    private String activityType;
    private Integer pointsEarned;
    private LocalDate activityDate;
    private String description;
    private LocalDateTime createdAt;
}
