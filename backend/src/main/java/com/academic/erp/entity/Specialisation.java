package com.academic.erp.entity;

import jakarta.persistence.*;

@Entity @Table(name = "specialisation")
public class Specialisation {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) @Column(name = "specialisation_id") private Long id;
    @Column(nullable = false, unique = true, length = 30) private String code;
    @Column(nullable = false, length = 120) private String name;
    @Column(length = 500) private String description;
    private Integer year;
    @Column(name = "credits_required") private Integer creditsRequired;
    protected Specialisation() {}
    public Long getId() { return id; }
    public String getCode() { return code; }
    public String getName() { return name; }
}
