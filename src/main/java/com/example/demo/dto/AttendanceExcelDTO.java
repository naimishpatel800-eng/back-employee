package com.example.demo.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalTime;

@Getter
@Setter
public class AttendanceExcelDTO {

    private String name;
    private String department;
    private LocalDate date;
    private LocalTime inTime;
    private LocalTime outTime;
    private String workingHours; // format hh:mm

    public AttendanceExcelDTO(String name, String department,
                              LocalDate date, LocalTime inTime,
                              LocalTime outTime, String workingHours) {
        this.name = name;
        this.department = department;
        this.date = date;
        this.inTime = inTime;
        this.outTime = outTime;
        this.workingHours = workingHours;
    }
}