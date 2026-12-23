package com.example.carly.model;

import jakarta.persistence.*;
import lombok.Data;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Entity
@Data
public class Instructor {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;
    @Embedded
    private HumanName name;
    private Date birthDate;
    private String placeOfBirth;
    private String address;
    private String phoneNumber;
    private String licenseNumber;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "instructor_categories", joinColumns = @JoinColumn(name = "instructor_id"))
    @Column(name = "category")
    private List<String> categories = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    private InstructorStatus status = InstructorStatus.ACTIVE;
}
