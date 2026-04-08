package com.example.demo.dto;

import com.example.demo.util.ExcelColumn;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EmployeeMonthReportExcelDTO {


    @ExcelColumn("Employee Name")
    private String name;

    @ExcelColumn("Department")
    private String department;

    @ExcelColumn("Month-Year")
    private String monthYear;

    @ExcelColumn("Worked Hours")
    private String workedHours;

    @ExcelColumn("Total Receivable")
    private Double totalReceivable;

    public EmployeeMonthReportExcelDTO(String name, String department,
                                       String monthYear, String workedHours, Double totalReceivable) {

        this.name = name;
        this.department = department;
        this.monthYear = monthYear;
        this.workedHours = workedHours;
        this.totalReceivable = totalReceivable;
    }
}