package com.academic.erp.entity;

import jakarta.persistence.*;

@Entity @Table(name = "domains", uniqueConstraints = @UniqueConstraint(columnNames = {"program", "batch"}))
public class Domain {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) @Column(name = "domain_id") private Long id;
    @Column(nullable = false, length = 100) private String program;
    @Column(nullable = false) private Integer batch;
    @Column(nullable = false) private Integer capacity;
    @Column(length = 120) private String qualification;
    protected Domain() {}
    public Long getId() { return id; }
    public String getProgram() { return program; }
    public Integer getBatch() { return batch; }
    public String getLabel() { return program; }
}
