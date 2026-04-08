package com.example.demo.service;

import com.example.demo.exception.ServiceException;
import com.example.demo.model.Attendance;
import com.example.demo.model.Department;
import com.example.demo.model.Employee;
import com.example.demo.repo.AttendanceRepository;
import com.example.demo.repo.DepartmentRepository;
import com.example.demo.repo.EmployeeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class AttendanceService {

    @Autowired
    private AttendanceRepository attendanceRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private DepartmentRepository departmentRepository;


    public List<Attendance> getAllAttendance() {
        return attendanceRepository.findAll();
    }


    public Attendance markAttendance(Long employeeId, LocalDate date, LocalTime time) {

        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() ->
                        new ServiceException("STUDENT_NOT_FOUND", "Student not found"));

        List<Attendance> attendanceList =
                attendanceRepository.findByEmployeeAndDateOrderByTimeAsc(employee, date);

        boolean duplicateTime = attendanceList.stream()
                .anyMatch(a -> a.getTime().equals(time));

        if (duplicateTime) {
            throw new ServiceException(
                    "DUPLICATE_TIME",
                    "Attendance already marked at this time"
            );
        }

        Attendance lastRecord = attendanceList.isEmpty()
                ? null
                : attendanceList.get(attendanceList.size() - 1);

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("hh:mm a"); // 12-hour format

        // Overlap check
        for (int i = 0; i < attendanceList.size() - 1; i += 2) {
            Attendance inRecord = attendanceList.get(i);
            Attendance outRecord = attendanceList.get(i + 1);

            if ("IN".equals(inRecord.getInOut()) && "OUT".equals(outRecord.getInOut())) {
                if (!time.isBefore(inRecord.getTime()) && !time.isAfter(outRecord.getTime())) {
                    throw new ServiceException(
                            "TIME_OVERLAP",
                            "Time overlaps with "
                                    + inRecord.getTime().format(formatter)
                                    + " - "
                                    + outRecord.getTime().format(formatter)
                                    + " session"
                    );
                }
            }
        }

        // Determine IN/OUT
        String status;
        if (lastRecord == null) status = "IN";
        else if ("IN".equals(lastRecord.getInOut())) {
            if (!time.isAfter(lastRecord.getTime()))
                throw new ServiceException(
                        "INVALID_OUT_TIME",
                        "OUT time must be after last IN time " + lastRecord.getTime().format(formatter)
                );
            status = "OUT";
        } else {
            if (!time.isAfter(lastRecord.getTime()))
                throw new ServiceException(
                        "INVALID_IN_TIME",
                        "IN time must be after last OUT time " + lastRecord.getTime().format(formatter)
                );
            status = "IN";
        }

        Attendance attendance = new Attendance();
        attendance.setEmployee(employee);
        attendance.setDate(date);
        attendance.setTime(time);
        attendance.setInOut(status);

        return attendanceRepository.save(attendance);
    }
    public List<Department> getDepartment() {
            return departmentRepository.findActiveWithEmployee();
        }

    public void deleteAttendance(Long attendanceId) {

        Attendance attendance = attendanceRepository.findById(attendanceId)
                .orElseThrow(() ->
                        new ServiceException("ATTENDANCE_NOT_FOUND",
                                "Attendance record not found"));

        Employee employee = attendance.getEmployee();
        LocalDate date = attendance.getDate();

        List<Attendance> attendanceList =
                attendanceRepository.findByEmployeeAndDateOrderByTimeAsc(employee, date);

        for (int i = 0; i < attendanceList.size() - 1; i++) {

            Attendance first = attendanceList.get(i);
            Attendance second = attendanceList.get(i + 1);

            if ("IN".equals(first.getInOut()) &&
                    "OUT".equals(second.getInOut())) {

                if (first.getId().equals(attendanceId) ||
                        second.getId().equals(attendanceId)) {

                    attendanceRepository.delete(first);
                    attendanceRepository.delete(second);
                    return;
                }
            }
        }

        attendanceRepository.delete(attendance);
    }

}
