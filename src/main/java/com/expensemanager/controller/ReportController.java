package com.expensemanager.controller;

import com.expensemanager.service.ReportService;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.time.LocalDate;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(
            ReportService reportService) {

        this.reportService = reportService;
    }

    // Download Excel Report
    @GetMapping("/excel")
    public ResponseEntity<byte[]> downloadExcel()
            throws IOException {

        byte[] file = reportService.exportExcel();

        String filename =
                "Transaction_Report_"
                        + LocalDate.now()
                        + ".xlsx";

        return ResponseEntity.ok()

                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" +
                                filename + "\"")

                .contentType(MediaType.parseMediaType(
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))

                .body(file);
    }

    // Download CSV Report
    @GetMapping("/csv")
    public ResponseEntity<byte[]> downloadCsv() {

        byte[] file = reportService.exportCsv();

        String filename =
                "Transaction_Report_"
                        + LocalDate.now()
                        + ".csv";

        return ResponseEntity.ok()

                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" +
                                filename + "\"")

                .contentType(MediaType.parseMediaType(
                        "text/csv; charset=UTF-8"))

                .body(file);
    }
}