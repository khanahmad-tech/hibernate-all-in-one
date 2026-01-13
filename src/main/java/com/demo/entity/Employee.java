package com.demo.entity;

import javax.persistence.*;

@Entity
public class Employee {

    @Id
    @GeneratedValue
    private int id;

    private String name;

    // EAGER loading
    @ManyToOne(fetch = FetchType.EAGER)
    private Department department;

    public int getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Department getDepartment() { return department; }
    public void setDepartment(Department department) { this.department = department; }
}
