    package com.example.demo.controller;


    import com.example.demo.dto.AttendanceExcelDTO;
    import com.example.demo.dto.DepartmentExcelDTO;
    import com.example.demo.model.Attendance;
    import com.example.demo.model.Department;
    import com.example.demo.service.AttendanceService;
    import com.example.demo.util.ExcelGenerator;
    import org.springframework.beans.factory.annotation.Autowired;
    import org.springframework.http.HttpHeaders;
    import org.springframework.http.ResponseEntity;
    import org.springframework.web.bind.annotation.*;

    import java.time.LocalDate;
    import java.time.LocalTime;
    import java.util.ArrayList;
    import java.util.List;
    import java.util.Map;
    import java.util.stream.Collectors;

    @RestController
    @RequestMapping("/attendance")
    @CrossOrigin(origins = "http://localhost:5173")
    public class AttendanceController {

        @Autowired
        private AttendanceService attendanceService;




        @PostMapping("/mark/{employeeId}")
        public Attendance markAttendance(
                @PathVariable Long employeeId,
                @RequestBody Map<String, String> payload) {

            LocalDate date = LocalDate.parse(payload.get("date"));
            LocalTime time = LocalTime.parse(payload.get("time"));

            return attendanceService.markAttendance(employeeId, date, time);
        }
        @GetMapping("/all")
        public List<Attendance> getAllAttendance() {
            return attendanceService.getAllAttendance();
        }


        @GetMapping("/departmentwithEmployee")
        public List<Department> getAllDepartment() {
            return attendanceService.getDepartment();
        }

        @DeleteMapping("/delete/{attendanceId}")
        public String deleteAttendance(@PathVariable Long attendanceId) {
            attendanceService.deleteAttendance(attendanceId);
            return "Attendance deleted successfully";
        }
        @GetMapping("/downloadAttendance")
        public ResponseEntity<byte[]> downloadDepartment() {

            List<Attendance> allRecords = attendanceService.getAllAttendance();

            List<AttendanceExcelDTO> excelData = new ArrayList<>();

            // Group by employee + date
            Map<String, Map<LocalDate, List<Attendance>>> grouped = allRecords.stream()
                    .collect(Collectors.groupingBy(
                            att -> att.getEmployee().getName(),
                            Collectors.groupingBy(Attendance::getDate)
                    ));

            grouped.forEach((name, dateMap) -> {
                dateMap.forEach((date, records) -> {

                    String department = records.get(0).getEmployee().getDepartment().getDeptName();

                    // Separate IN and OUT records for the day
                    List<LocalTime> inTimes = records.stream()
                            .filter(r -> r.getInOut().equalsIgnoreCase("IN"))
                            .map(Attendance::getTime)
                            .sorted()
                            .toList();

                    List<LocalTime> outTimes = records.stream()
                            .filter(r -> r.getInOut().equalsIgnoreCase("OUT"))
                            .map(Attendance::getTime)
                            .sorted()
                            .toList();

                    // Pair IN and OUT one by one
                    int pairs = Math.min(inTimes.size(), outTimes.size());

                    for (int i = 0; i < pairs; i++) {
                        LocalTime inTime = inTimes.get(i);
                        LocalTime outTime = outTimes.get(i);

                        long minutes = java.time.Duration.between(inTime, outTime).toMinutes();
                        long hoursPart = minutes / 60;
                        long minutesPart = minutes % 60;
                        String workingHours = String.format("%dh %dm", hoursPart, minutesPart);

                        excelData.add(new AttendanceExcelDTO(
                                name, department, date, inTime, outTime, workingHours
                        ));
                    }
                });
            });

            byte[] data = ExcelGenerator.generateExcel(
                    excelData,
                    AttendanceExcelDTO.class,
                    "Attendance"
            );

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            "attachment; filename=attendance.xlsx")
                    .header(HttpHeaders.CONTENT_TYPE,
                            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
                    .body(data);
        }}