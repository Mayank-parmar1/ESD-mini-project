package com.academic.erp.dto;

import java.math.BigDecimal;
import java.util.List;

public record PlacementResponse(Long id, Long organisationId, String organisation, String profile,
                                String description, Integer intake, BigDecimal minimumGrade,
                                List<LookupItem> domains, List<LookupItem> specialisations) {}
