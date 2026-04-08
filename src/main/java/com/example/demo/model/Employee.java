    package com.example.demo.model;

    import jakarta.persistence.*;
    import lombok.Getter;
    import lombok.Setter;


    @Entity
    @Getter
    @Setter
    public class Employee {


        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;

        private String name;
        private int age;



        @Column(name = "is_active", nullable = false)
        private boolean active = true;




        @ManyToOne(cascade = CascadeType.MERGE)
        @JoinColumn(name = "department_id")
        private Department department;


    }
