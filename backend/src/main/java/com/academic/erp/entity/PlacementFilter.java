package com.academic.erp.entity;

import jakarta.persistence.*;

@Entity @Table(name = "placement_filter")
public class PlacementFilter {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "placement_id", nullable = false)
    private Placement placement;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "domain_id") private Domain domain;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "specialisation_id") private Specialisation specialisation;
    protected PlacementFilter() {}
    public PlacementFilter(Domain domain, Specialisation specialisation) { this.domain = domain; this.specialisation = specialisation; }
    void setPlacement(Placement placement) { this.placement = placement; }
    public Long getId() { return id; }
    public Domain getDomain() { return domain; }
    public Specialisation getSpecialisation() { return specialisation; }
}
