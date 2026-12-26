package com.expensemanager.service;

import com.expensemanager.entity.Transaction;
import com.expensemanager.repository.TransactionRepository;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class ReportService {

    private final TransactionRepository transactionRepository;

    public ReportService(
            TransactionRepository transactionRepository) {

        this.transactionRepository = transactionRepository;
    }

    private static final String[] HEADERS = {
            "ID",
            "Date",
            "Type",
            "Category",
            "Branch",
            "Amount",
            "GST",
            "TDS",
            "Total Amount",
            "Paid Amount",
            "Pending Amount",
            "Status"
    };

    // Generate Excel Report
    public byte[] exportExcel() throws IOException {

        List<Transaction> transactions =
                transactionRepository.findAll();

        try (Workbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream output =
                     new ByteArrayOutputStream()) {

            Sheet sheet =
                    workbook.createSheet("Transactions");

            // Header Style
            CellStyle headerStyle =
                    workbook.createCellStyle();

            Font font = workbook.createFont();

            font.setBold(true);
            font.setColor(IndexedColors.WHITE.getIndex());

            headerStyle.setFont(font);

            headerStyle.setFillForegroundColor(
                    IndexedColors.DARK_BLUE.getIndex());

            headerStyle.setFillPattern(
                    FillPatternType.SOLID_FOREGROUND);

            // Create Header
            Row header = sheet.createRow(0);

            for (int i = 0; i < HEADERS.length; i++) {

                Cell cell = header.createCell(i);

                cell.setCellValue(HEADERS[i]);
                cell.setCellStyle(headerStyle);
            }

            int rowNumber = 1;

            // Insert Transaction Records
            for (Transaction transaction : transactions) {

                Row row = sheet.createRow(rowNumber++);

                row.createCell(0).setCellValue(
                        transaction.getId());

                row.createCell(1).setCellValue(
                        text(transaction.getTransactionDate()));

                row.createCell(2).setCellValue(
                        text(transaction.getType()));

                row.createCell(3).setCellValue(
                        transaction.getCategory() == null
                                ? ""
                                : text(transaction.getCategory().getName()));

                row.createCell(4).setCellValue(
                        transaction.getBranch() == null
                                ? ""
                                : text(transaction.getBranch().getBranchName()));

                row.createCell(5).setCellValue(
                        number(transaction.getAmount()));

                row.createCell(6).setCellValue(
                        number(transaction.getGstAmount()));

                row.createCell(7).setCellValue(
                        number(transaction.getTdsAmount()));

                row.createCell(8).setCellValue(
                        number(transaction.getTotalAmount()));

                row.createCell(9).setCellValue(
                        number(transaction.getPaidAmount()));

                row.createCell(10).setCellValue(
                        number(transaction.getPendingAmount()));

                row.createCell(11).setCellValue(
                        text(transaction.getStatus()));
            }

            // Automatically Adjust Column Width
            for (int i = 0; i < HEADERS.length; i++) {

                sheet.autoSizeColumn(i);
            }

            // Freeze Header
            sheet.createFreezePane(0, 1);

            workbook.write(output);

            return output.toByteArray();
        }
    }

    // Generate CSV Report
    public byte[] exportCsv() {

        List<Transaction> transactions =
                transactionRepository.findAll();

        StringBuilder csv = new StringBuilder();

        csv.append(String.join(",", HEADERS))
                .append("\r\n");

        for (Transaction transaction : transactions) {

            String[] values = {

                    text(transaction.getId()),

                    text(transaction.getTransactionDate()),

                    text(transaction.getType()),

                    transaction.getCategory() == null
                            ? ""
                            : transaction.getCategory().getName(),

                    transaction.getBranch() == null
                            ? ""
                            : transaction.getBranch().getBranchName(),

                    text(transaction.getAmount()),

                    text(transaction.getGstAmount()),

                    text(transaction.getTdsAmount()),

                    text(transaction.getTotalAmount()),

                    text(transaction.getPaidAmount()),

                    text(transaction.getPendingAmount()),

                    text(transaction.getStatus())
            };

            for (int i = 0; i < values.length; i++) {

                if (i > 0) {
                    csv.append(",");
                }

                csv.append(escapeCsv(values[i]));
            }

            csv.append("\r\n");
        }

        return ("\uFEFF" + csv)
                .getBytes(StandardCharsets.UTF_8);
    }

    private double number(BigDecimal value) {

        return value == null
                ? 0.0
                : value.doubleValue();
    }

    private String text(Object value) {

        return value == null
                ? ""
                : value.toString();
    }

    private String escapeCsv(String value) {

        if (value == null) {
            return "\"\"";
        }

        String trimmed = value.stripLeading();

        // Prevent CSV Formula Injection
        if (trimmed.startsWith("=")
                || trimmed.startsWith("+")
                || trimmed.startsWith("-")
                || trimmed.startsWith("@")
                || value.startsWith("\t")
                || value.startsWith("\r")
                || value.startsWith("\n")) {

            value = "'" + value;
        }

        return "\"" +
                value.replace("\"", "\"\"") +
                "\"";
    }
}