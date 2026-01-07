package com.gorasr6.recruiter_mailer.service;

import com.gorasr6.recruiter_mailer.domain.Recipient;
import com.gorasr6.recruiter_mailer.repository.RecipientRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ExcelImportService {

    private final RecipientRepository recipientRepository;

    @Transactional
    public List<Recipient> importFromExcel(MultipartFile file) throws IOException {
        List<Recipient> imported = new ArrayList<>();

        try (InputStream inputStream = file.getInputStream();
             Workbook workbook = new XSSFWorkbook(inputStream)) {

            Sheet sheet = workbook.getSheetAt(0);

            // Skip header row
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                String email = getCellValueAsString(row.getCell(0));
                String firstName = getCellValueAsString(row.getCell(1));
                String lastName = getCellValueAsString(row.getCell(2));

                if (email == null || email.trim().isEmpty()) {
                    log.warn("Skipping row {} - no email", i);
                    continue;
                }

                email = email.trim().toLowerCase();

                // Validate email format
                if (!isValidEmail(email)) {
                    log.warn("Skipping row {} - invalid email: {}", i, email);
                    continue;
                }

                // Upsert: update if exists, create if not
                Recipient recipient = recipientRepository.findByEmail(email)
                        .orElse(Recipient.builder()
                                .email(email)
                                .build());

                recipient.setFirstName(firstName);
                recipient.setLastName(lastName);

                recipient = recipientRepository.save(recipient);
                imported.add(recipient);

                log.info("Imported recipient: {} ({} {})", email, firstName, lastName);
            }
        }

        log.info("Successfully imported {} recipients", imported.size());
        return imported;
    }

    @Transactional
    public List<Recipient> importFromExcel(InputStream inputStream) throws IOException {
        List<Recipient> imported = new ArrayList<>();

        try (Workbook workbook = new XSSFWorkbook(inputStream)) {

            Sheet sheet = workbook.getSheetAt(0);

            // Skip header row
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                String email = getCellValueAsString(row.getCell(0));
                String firstName = getCellValueAsString(row.getCell(1));
                String lastName = getCellValueAsString(row.getCell(2));

                if (email == null || email.trim().isEmpty()) {
                    log.warn("Skipping row {} - no email", i);
                    continue;
                }

                email = email.trim().toLowerCase();

                // Validate email format
                if (!isValidEmail(email)) {
                    log.warn("Skipping row {} - invalid email: {}", i, email);
                    continue;
                }

                // Upsert: update if exists, create if not
                Recipient recipient = recipientRepository.findByEmail(email)
                        .orElse(Recipient.builder()
                                .email(email)
                                .build());

                recipient.setFirstName(firstName);
                recipient.setLastName(lastName);

                recipient = recipientRepository.save(recipient);
                imported.add(recipient);

                log.info("Imported recipient: {} ({} {})", email, firstName, lastName);
            }
        }

        log.info("Successfully imported {} recipients", imported.size());
        return imported;
    }

    private String getCellValueAsString(Cell cell) {
        if (cell == null) return null;

        return switch (cell.getCellType()) {
            case STRING -> cell.getStringCellValue();
            case NUMERIC -> String.valueOf((long) cell.getNumericCellValue());
            case BOOLEAN -> String.valueOf(cell.getBooleanCellValue());
            default -> null;
        };
    }

    private boolean isValidEmail(String email) {
        return email != null && email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    }
}

