package com.myanatomy.sandboxpro.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MentorLevelDto {
    private Integer currentLevel;
    private String currentLevelName;
    private Integer currentPoints;
    private Integer pointsToNextLevel;
    private Integer nextLevelMinPoints;
    private Double progressPercentage;
    private List<String> unlockedFeatures;
    private List<String> nextLevelFeatures;
    private String levelDescription;
    private Boolean isMaxLevel;
}
