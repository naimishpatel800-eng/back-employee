package com.example.demo.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import com.example.demo.model.Department;
import com.example.demo.model.Employee;
import com.example.demo.util.ExcelColumn;

public class DepartmentExcelDTO {

    @ExcelColumn("ID")
    private Long id;

    @ExcelColumn("Department")
   private String deptName;

    public  DepartmentExcelDTO(Department d) {
        this.id = d.getId();
        this.deptName= d.getDeptName();
    }

}

