package com.academic.erp.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity @Table(name = "placement")
public class Placement {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "organisation_id", nullable = false)
    private Organisation organisation;
    @Column(nullable = false, length = 160) private String profile;
    @Column(length = 2000) private String description;
    @Column(nullable = false) private Integer intake;
    @Column(name = "minimum_grade", precision = 4, scale = 2) private BigDecimal minimumGrade;
    @OneToMany(mappedBy = "placement", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PlacementFilter> filters = new ArrayList<>();
    protected Placement() {}
    public Placement(Organisation organisation, String profile, String description, Integer intake, BigDecimal minimumGrade) {
        this.organisation = organisation; this.profile = profile; this.description = description;
        this.intake = intake; this.minimumGrade = minimumGrade;
    }
    public void clearFilters() { filters.clear(); }
    public void addFilter(PlacementFilter filter) { filters.add(filter); filter.setPlacement(this); }
    public Long getId() { return id; }
    public Organisation getOrganisation() { return organisation; }
    public String getProfile() { return profile; }
    public String getDescription() { return description; }
    public Integer getIntake() { return intake; }
    public BigDecimal getMinimumGrade() { return minimumGrade; }
    public List<PlacementFilter> getFilters() { return filters; }
    public void update(Organisation organisation, String profile, String description, Integer intake, BigDecimal grade) {
        this.organisation = organisation; this.profile = profile; this.description = description;
        this.intake = intake; this.minimumGrade = grade;
    }
}
