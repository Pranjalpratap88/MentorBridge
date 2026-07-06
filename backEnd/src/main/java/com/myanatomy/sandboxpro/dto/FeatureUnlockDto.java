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
public class FeatureUnlockDto {
    private String featureId;
    private String featureName;
    private String description;
    private Integer requiredLevel;
    private Boolean isUnlocked;
    private String icon;
    private String category;
}
