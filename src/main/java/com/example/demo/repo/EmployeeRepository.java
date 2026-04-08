package com.example.demo.repo;

import com.example.demo.model.Employee;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.query.Procedure;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {


    @Query  ("SELECT k FROM Employee k")
    List<Employee> getAllStudents();


//
//        @Query("""
//            SELECT s
//            FROM Student s
//            JOIN s.department d
//            WHERE         d.deptName = :deptName
//        """)
       @Query("SELECT s   FROM Employee s JOIN s.department d WHERE d.deptName = :deptName")
    List<Employee> findStudentsByDepartment(@Param("deptName") String deptName);


    List<Employee> findByActiveTrue();

    List<Employee> findByDepartment_DeptName(String deptName);

//    @Procedure(procedureName = "test.listEmployeeAll")
//    Page<Employee> fetch(Pageable pageable);

    Page<Employee> findByActiveTrue(Pageable pageable);

//    @Procedure(procedureName = "test.listEmployeeAll")
//    List<Employee> naimish();

    @Procedure(procedureName = "test.listEmployeeAll")
    List<Employee> fetchemployee();

    @Procedure(procedureName = "tets.fetchListEmployeeAll()")
    List<Employee>  fetchListEmployeeAll();


}

