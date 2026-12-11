package com.academic.erp.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.List;

public record PlacementRequest(
    @NotNull(message = "Organisation is required") Long organisationId,
    @NotBlank(message = "Profile is required") @Size(max = 160, message = "Profile must be at most 160 characters") String profile,
    @Size(max = 2000, message = "Description must be at most 2000 characters") String description,
    @NotNull(message = "Maximum intake is required") @Min(value = 1, message = "Maximum intake must be at least 1")
    @Max(value = 1000, message = "Maximum intake cannot exceed 1000") Integer intake,
    @DecimalMin(value = "0.0", message = "Minimum grade cannot be below 0")
    @DecimalMax(value = "10.0", message = "Minimum grade cannot exceed 10")
    @Digits(integer = 2, fraction = 2, message = "Minimum grade can have at most 2 decimal places") BigDecimal minimumGrade,
    List<Long> domainIds,
    List<Long> specialisationIds
) {}
