package com.academic.erp.entity;

import jakarta.persistence.*;

@Entity @Table(name = "organisations")
public class Organisation {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false, unique = true, length = 160) private String name;
    @Column(length = 500) private String address;
    protected Organisation() {}
    public Long getId() { return id; }
    public String getName() { return name; }
    public String getAddress() { return address; }
}
