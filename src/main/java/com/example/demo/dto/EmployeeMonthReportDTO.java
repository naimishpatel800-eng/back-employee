package com.example.demo.dto;

import com.example.demo.model.Department;
import com.example.demo.model.Employee;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class EmployeeMonthReportDTO {
    private Long employeeId;
    private String employeeName;
    private String department;
    private String monthYear;
    private String totalWorkingHours;
    private double receivable;

    public EmployeeMonthReportDTO(Long id, String name, Department department, String monthYear, String formattedHours, double roundedReceivable) {
    }


}