package com.academic.erp.entity;

import jakarta.persistence.*;

@Entity @Table(name = "employees")
public class Employee {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) @Column(name = "employee_id")
    private Long id;
    @Column(nullable = false, unique = true, length = 190) private String email;
    @Column(name = "first_name", nullable = false, length = 80) private String firstName;
    @Column(name = "last_name", length = 80) private String lastName;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "department_id", nullable = false)
    private Department department;
    protected Employee() {}
    public Long getId() { return id; }
    public String getEmail() { return email; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public Department getDepartment() { return department; }
}
