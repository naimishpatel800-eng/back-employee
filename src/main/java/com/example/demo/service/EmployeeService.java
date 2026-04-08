package com.example.demo.service;

import com.example.demo.exception.ServiceException;
import com.example.demo.model.Department;
import com.example.demo.model.Employee;
import com.example.demo.repo.DepartmentRepository;
import com.example.demo.repo.EmployeeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class EmployeeService {

    @Autowired
    private EmployeeRepository repository;

    @Autowired
    private DepartmentRepository departmentRepository;


    @Transactional
    public Page<Employee> getEmployee(int page, int size) {
        return repository.findByActiveTrue(PageRequest.of(page, size));
    }


    public List<Department> getDepartment() {
        return departmentRepository.findByActiveTrue();
    }


    public Department saveDepartment(Department department) {

        Optional<Department> existingDeptOpt =
                departmentRepository.findByDeptName(department.getDeptName());

        if (existingDeptOpt.isPresent()) {
            Department existingDept = existingDeptOpt.get();

            if (existingDept.isActive()) {
                throw new ServiceException(
                        "DUPLICATE_DEPT",
                        "Department name already exists!"
                );
            }

            existingDept.setActive(true);
            existingDept.setDeptName(department.getDeptName());

            if (existingDept.getEmployees() != null) {
                existingDept.getEmployees().forEach(s -> s.setActive(true));
            }

            return departmentRepository.save(existingDept);
        }

        department.setActive(true);
        return departmentRepository.save(department);
    }


    public Employee saveEmployeeByDeptName(Employee employee) {
        Department dept = employee.getDepartment();

        if (dept == null || dept.getDeptName() == null || dept.getDeptName().isEmpty()) {
            throw new RuntimeException("Department name is required");
        }

        List<Department> departments = departmentRepository.findAllByDeptName(dept.getDeptName());

        Department department;
        if (departments.isEmpty()) {
            department = new Department();
            department.setDeptName(dept.getDeptName());
            department.setActive(true);
            department = departmentRepository.save(department);
        } else {
            department = departments.get(0);

            if (!department.isActive()) {
                department.setActive(true);
                departmentRepository.save(department);
            }
        }

        employee.setDepartment(department);
        employee.setActive(true);
        return repository.save(employee);
    }


    public Department getDepartmentById(Long id) {
        return departmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Department not found with ID: " + id));
    }

    public Employee getEmployeeById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("student not found with ID: " + id));
    }


    public void deleteEmployee(Long id) {
        Employee employee = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Student not found with ID: " + id));
        employee.setActive(false);
        repository.save(employee);
    }


    public void deleteDepartment(Long id) {
        Department department = departmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Department not found with ID: " + id));

        department.setActive(false);

        if (department.getEmployees() != null) {
            department.getEmployees()
                    .forEach(student -> student.setActive(false));
        }
        departmentRepository.save(department);
    }


    public Employee updateEmployee(Long id, Employee employee) {
        Employee existing = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Student not found"));
        existing.setName(employee.getName());
        existing.setAge(employee.getAge());
        existing.setDepartment(employee.getDepartment());
        existing.setActive(true);
        return repository.save(existing);
    }


    public Department updateDepartment(Long id, Department department) {
        Department existing = departmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Department not found"));

        Optional<Department> duplicate = departmentRepository
                .findByDeptNameAndIdNot(department.getDeptName(), id);

        if (duplicate.isPresent() && duplicate.get().isActive()) {
            throw new ServiceException("DUPLICATE_DEPT", "Department name already exists!");
        }

        existing.setDeptName(department.getDeptName());
        existing.setActive(true);

        if (existing.getEmployees() != null) {
            existing.getEmployees().forEach(s -> s.setActive(true));
        }

        return departmentRepository.save(existing);
    }

    public List<Employee> getEmployeeByDepartmentName(String deptName) {
        return repository.findByDepartment_DeptName(deptName);
    }

}
