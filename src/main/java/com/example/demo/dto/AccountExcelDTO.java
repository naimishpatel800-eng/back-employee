package com.example.demo.dto;

import com.example.demo.util.ExcelColumn;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class AccountExcelDTO {

    @ExcelColumn("ID")
    private Long id;  // You can change type if needed

    @ExcelColumn("Employee")
    private String employee;

    @ExcelColumn("Department")
    private String department;

    @ExcelColumn("Price")
    private Double price;

    @ExcelColumn("Effective Date")
    private LocalDate effectiveDate;

    // Constructor
    public AccountExcelDTO(Long id, String employee, String department,
                           Double price, LocalDate effectiveDate) {
        this.id = id;
        this.employee = employee;
        this.department = department;
        this.price = price;
        this.effectiveDate = effectiveDate;
    }
}