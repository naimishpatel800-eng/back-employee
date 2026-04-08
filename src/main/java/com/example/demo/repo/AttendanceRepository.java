package com.example.demo.repo;

import com.example.demo.model.Attendance;
import com.example.demo.model.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface AttendanceRepository extends JpaRepository<Attendance, Long> {



    List<Attendance> findByEmployeeAndDateOrderByTimeAsc(Employee employee, LocalDate date);


    List<Attendance> findAllByEmployee(Employee emp);
}