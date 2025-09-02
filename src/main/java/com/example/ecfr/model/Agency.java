package com.example.ecfr.model;

import jakarta.persistence.*;
import java.util.*;

@Entity
public class Agency {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true)
    private String name;

    public Agency() {}
    public Agency(String name){this.name=name;}

    public Long getId(){return id;}
    public String getName(){return name;}
    public void setName(String name){this.name=name;}
}
