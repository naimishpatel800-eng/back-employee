package com.example.demo.repo;

import com.example.demo.model.Account;
import com.example.demo.model.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Repository
public interface AccountRepository extends JpaRepository<Account,Long> {

    List<Account> findByEmployeeId(Long employeeId);

    @Query(value = """
        SELECT *
        FROM account a
        WHERE a.employee_id = :employeeId
        AND a.effective_date <= :attendanceDate 
        ORDER BY a.effective_date DESC, a.id DESC
        LIMIT 1
        """, nativeQuery = true)
    Optional<Account> findLatestAccountForAttendance(
            @Param("employeeId") Long employeeId,
            @Param("attendanceDate") LocalDate attendanceDate
    );

}
