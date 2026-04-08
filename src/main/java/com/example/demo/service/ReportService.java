        package com.example.demo.service;

        import com.example.demo.dto.EmployeeMonthReportDTO;
        import com.example.demo.exception.ServiceException;
        import com.example.demo.model.Account;
        import com.example.demo.model.Attendance;
        import com.example.demo.model.Employee;
        import com.example.demo.repo.AccountRepository;
        import com.example.demo.repo.AttendanceRepository;
        import com.example.demo.repo.EmployeeRepository;
        import org.springframework.beans.factory.annotation.Autowired;
        import org.springframework.stereotype.Service;

        import java.time.LocalDateTime;
        import java.time.YearMonth;
        import java.time.temporal.ChronoUnit;
        import java.util.*;
        import java.util.stream.Collectors;

        @Service
        public class ReportService {

            @Autowired
            private AttendanceRepository attendanceRepository;

            @Autowired
            private EmployeeRepository employeeRepository;

            @Autowired
            private AccountRepository accountRepository;

            public List<EmployeeMonthReportDTO> getMonthWiseReport() {

                List<Employee> employees = employeeRepository.findAll();
                if (employees.isEmpty()) {
                    throw new ServiceException("EMP_NOT_FOUND", "No employees found in the system.");
                }

                List<EmployeeMonthReportDTO> result = new ArrayList<>();

                for (Employee emp : employees) {
                    if (emp.getId() == null) {
                        throw new ServiceException("EMP_ID_MISSING", "Employee ID is missing.");
                    }

                    List<Attendance> attendances = attendanceRepository.findAllByEmployee(emp);
                    if (attendances.isEmpty()) continue;

                    // Group attendances by YearMonth
                    Map<YearMonth, List<Attendance>> grouped =
                            attendances.stream()
                                    .filter(att -> att.getDate() != null)
                                    .collect(Collectors.groupingBy(att -> YearMonth.from(att.getDate())));

                    for (Map.Entry<YearMonth, List<Attendance>> entry : grouped.entrySet()) {

                        YearMonth monthYear = entry.getKey();
                        List<Attendance> monthAtt = entry.getValue();

                        double totalReceivable = 0.0;
                        double totalHours = 0.0;

                        // Sort attendances IN/OUT
                        monthAtt.sort(Comparator
                                .comparing(Attendance::getDate)
                                .thenComparing(Attendance::getTime));

                        Attendance lastIn = null;

                        for (Attendance att : monthAtt) {

                            if (att.getInOut() == null) {
                                throw new ServiceException("INVALID_ATTENDANCE", "Attendance IN/OUT missing.");
                            }

                            if ("IN".equalsIgnoreCase(att.getInOut())) {
                                lastIn = att;

                            } else if ("OUT".equalsIgnoreCase(att.getInOut()) && lastIn != null) {

                                LocalDateTime inTime  =  LocalDateTime.of(lastIn.getDate(), lastIn.getTime());
                                LocalDateTime outTime = LocalDateTime.of(att.getDate(), att.getTime());

                                long minutes = ChronoUnit.MINUTES.between(inTime, outTime);
                                if (minutes < 0) {
                                    throw new ServiceException("INVALID_ATTENDANCE_TIME",
                                            "OUT time is before IN time.");
                                }

                                double hours = minutes / 60.0;
                                totalHours += hours;

        //                      java code
        //                        accounts.stream()
        //                                .filter(a -> !a.getEffectiveDate().isAfter(att.getDate()))
        //                                .max(Comparator.comparing(Account::getEffectiveDate)
        //                                        .thenComparing(Account::getId));

                                // Use SQL-based repository method instead of Java stream
                                Optional<Account> accountOpt =
                                        accountRepository.findLatestAccountForAttendance(emp.getId(), att.getDate());

                                double price = accountOpt.map(Account::getPrice).orElse(0.0);
                                totalReceivable += hours * price;

                                lastIn = null;
                            }
                        }

                        double roundedReceivable = Math.round(totalReceivable * 100.0) / 100.0;
                        String formattedHours = formatHours(totalHours);

                        String departmentName = emp.getDepartment() != null
                                ? emp.getDepartment().getDeptName()
                                : "N/A";

                        result.add(new EmployeeMonthReportDTO(
                                emp.getId(),
                                emp.getName(),
                                departmentName,
                                monthYear.getMonth().name() + "-" + monthYear.getYear(),
                                formattedHours,
                                roundedReceivable
                        ));
                    }
                }

                if (result.isEmpty()) {
                    throw new ServiceException("NO_REPORT", "No report data available.");
                }

                return result;
            }

            private String formatHours(double totalHours) {
                int hours = (int) totalHours;
                int minutes = (int) Math.round((totalHours - hours) * 60);
                if (minutes == 60) {
                    hours += 1;
                    minutes = 0;
                }
                return hours + "h " + minutes + "m";
            }
        }