package com.academic.erp.entity;

import jakarta.persistence.*;

@Entity @Table(name = "departments")
public class Department {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) @Column(name = "department_id")
    private Long id;
    @Column(nullable = false, unique = true, length = 100) private String name;
    @Column(nullable = false) private Integer capacity;
    protected Department() {}
    public Long getId() { return id; }
    public String getName() { return name; }
    public Integer getCapacity() { return capacity; }
}
