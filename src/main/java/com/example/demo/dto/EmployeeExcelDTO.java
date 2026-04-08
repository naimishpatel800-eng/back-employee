package com.example.demo.dto;


import com.alibaba.excel.annotation.ExcelProperty;
import com.example.demo.model.Employee;
import com.example.demo.util.ExcelColumn;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EmployeeExcelDTO {

    @ExcelColumn("Employee")
    private String name;
    @ExcelColumn("Age")
    private int age;
    @ExcelColumn("Department")
    private String departmentName;


    public EmployeeExcelDTO(Employee e) {
        this.name = e.getName();
        this.age = e.getAge();
        this.departmentName = e.getDepartment() != null ? e.getDepartment().getDeptName() : "";
    }
}
