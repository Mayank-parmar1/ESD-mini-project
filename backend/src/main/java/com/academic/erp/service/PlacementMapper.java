package com.academic.erp.service;

import com.academic.erp.dto.LookupItem;
import com.academic.erp.dto.PlacementResponse;
import com.academic.erp.entity.Placement;
import com.academic.erp.entity.PlacementFilter;
import java.util.List;

public final class PlacementMapper {
    private PlacementMapper() {}
    public static PlacementResponse toResponse(Placement placement) {
        List<LookupItem> domains = placement.getFilters().stream()
            .filter(f -> f.getDomain() != null)
            .map(PlacementFilter::getDomain)
            .map(d -> new LookupItem(d.getId(), d.getLabel())).distinct().toList();
        List<LookupItem> specialisations = placement.getFilters().stream()
            .filter(f -> f.getSpecialisation() != null)
            .map(PlacementFilter::getSpecialisation)
            .map(s -> new LookupItem(s.getId(), s.getName())).distinct().toList();
        return new PlacementResponse(placement.getId(), placement.getOrganisation().getId(),
            placement.getOrganisation().getName(), placement.getProfile(), placement.getDescription(),
            placement.getIntake(), placement.getMinimumGrade(), domains, specialisations);
    }
}
