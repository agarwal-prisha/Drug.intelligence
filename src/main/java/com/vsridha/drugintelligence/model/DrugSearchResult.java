package com.vsridha.drugintelligence.model;

import java.util.List;

import com.vsridha.drugintelligence.entity.DrugInfo;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DrugSearchResult {
    private List<DrugInfo> drugs;
    private String searchType;
}
