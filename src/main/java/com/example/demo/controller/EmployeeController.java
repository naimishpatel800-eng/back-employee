package com.example.demo.controller;

import com.example.demo.dto.DepartmentExcelDTO;
import com.example.demo.dto.EmployeeExcelDTO;
import com.example.demo.dto.EmployeeMonthReportDTO;
import com.example.demo.model.Department;
import com.example.demo.model.Employee;
import com.example.demo.service.EmployeeService;
import com.example.demo.util.ExcelGenerator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin(origins = "http://localhost:5173")
@RequestMapping("/students")
public class EmployeeController {

    @Autowired
    private EmployeeService service;

    @GetMapping()
    public Page<Employee> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return service.getEmployee(page, size);
    }
    @GetMapping("/department")
    public List<Department> getAllDepartment() {
        return service.getDepartment();
    }


    @GetMapping("/department/{id}")
    public Department getDepartmentById(@PathVariable Long id) {
        return service.getDepartmentById(id);
    }

    @GetMapping("/student/{id}")
    public Employee getEmployeeById(@PathVariable Long id) {
        return service.getEmployeeById(id);
    }

    @DeleteMapping("/delete/{id}")
    public String deleteEmployee(@PathVariable Long id) {
        service.deleteEmployee(id);
        return "Student with ID " + id + " has been deleted";
    }


    @DeleteMapping("/deleteDepartment/{id}")
    public String deleteDepartment(@PathVariable Long id) {
        service.deleteDepartment(id);
        return "Department with ID " + id + " has been deleted";
    }


    @PutMapping("/updateStudent/{id}")
    public Employee updateStudent(@PathVariable Long id, @RequestBody Employee employee) {
        return service.updateEmployee(id, employee);
    }

    @PutMapping("/updateDepartment/{id}")
    public Department updatedepartment(@PathVariable Long id, @RequestBody Department department) {
        return service.updateDepartment(id, department);
    }


    @PostMapping("/studentDept")
    public Department saveStudent(@RequestBody Department department) {
        return service.saveDepartment(department);
    }

    @PostMapping("/studentsaveByDeptName")
    public Employee saveStudentByDeptName(@RequestBody Employee employee) {
        return service.saveEmployeeByDeptName(employee);
    }

    @GetMapping("/department/name/{deptName}")
    public List<Employee> getStudentsByDepartmentName(@PathVariable String deptName) {
        return service.getEmployeeByDepartmentName(deptName);
    }

//    @GetMapping("/downloadEmployee")
//    public ResponseEntity<byte[]> downloadEmployees() {
//         List<Employee> employees =service.getEmployee();
//         List<EmployeeExcelDTO> excelDataList=employees.stream()
//        .map(EmployeeExcelDTO::new)
//        .toList();
//            byte[] excelData = ExcelGenerator.generateExcel(excelDataList, EmployeeExcelDTO.class,"Employee");
//
//            return ResponseEntity.ok()
//                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=employees.xlsx")
//                    .header(HttpHeaders.CONTENT_TYPE, "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
//                    .body(excelData);
//        }


    @GetMapping("/downloadDepartment")
public  ResponseEntity<byte[]> downloadDepartment(){
List<Department> departments=service.getDepartment();
        List<DepartmentExcelDTO> DeptExcelDataList=departments.stream()
                .map(DepartmentExcelDTO::new)
                .toList();
byte[]  data=ExcelGenerator.generateExcel(DeptExcelDataList,DepartmentExcelDTO.class,"Department");
return  ResponseEntity.ok()
     .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=department.xlsx")
     .header(HttpHeaders.CONTENT_TYPE, "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
     .body(data);
    }
}
