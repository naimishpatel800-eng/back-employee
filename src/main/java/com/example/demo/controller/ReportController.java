package com.example.demo.controller;

import com.example.demo.dto.EmployeeMonthReportDTO;
import com.example.demo.dto.EmployeeMonthReportExcelDTO;
import com.example.demo.service.ReportService;
import com.example.demo.util.ExcelGenerator;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@CrossOrigin(origins = "http://localhost:5173")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/api/accounts/month-report")
    public List<EmployeeMonthReportDTO> getMonthReport() {
        return reportService.getMonthWiseReport();
    }


    @GetMapping("/downloadMonthReport")
    public ResponseEntity<byte[]> downloadMonthReport() {

        // Call your service
        List<EmployeeMonthReportDTO> report = reportService.getMonthWiseReport();

        // Map to Excel DTO
        List<EmployeeMonthReportExcelDTO> excelData = report.stream()
                .map(r -> new EmployeeMonthReportExcelDTO(
                        r.getEmployeeName(),
                        r.getDepartment(),
                        r.getMonthYear(),
                        r.getTotalWorkingHours(),
                        r.getReceivable()
                ))
                .toList();

        // Generate Excel
        byte[] data = ExcelGenerator.generateExcel(
                excelData,
                EmployeeMonthReportExcelDTO.class,
                "Monthly Report"
        );

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=month_report.xlsx")
                .header(HttpHeaders.CONTENT_TYPE,
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
                .body(data);
    }


}
