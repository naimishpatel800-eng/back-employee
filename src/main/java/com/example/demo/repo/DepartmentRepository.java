package com.example.demo.repo;

import com.example.demo.model.Department;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DepartmentRepository  extends JpaRepository<Department, Long> {
    @Query("SELECT d FROM Department d")
    List<Department> getAllDepartment();




    List<Department> findAllByDeptName(String deptName);

    List<Department> findByActiveTrue();


    Optional<Department> findByDeptNameAndIdNot(String deptName, Long id);

    Optional<Department> findByDeptName(String deptName);

    @Query("SELECT DISTINCT d FROM Department d JOIN d.employees s WHERE d.active = true")
    List<Department> findActiveWithEmployee();
}
