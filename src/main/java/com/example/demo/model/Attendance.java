    package com.example.demo.model;

    import jakarta.persistence.*;
    import lombok.Getter;
    import lombok.Setter;

    import java.time.LocalDate;
    import java.time.LocalTime;

    @Entity
    @Getter
    @Setter
    public class Attendance {

        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;

        @ManyToOne
        @JoinColumn(name = "employee_id")
        private Employee employee;

        private LocalDate date;

        private LocalTime time;

        private String inOut;
    }
