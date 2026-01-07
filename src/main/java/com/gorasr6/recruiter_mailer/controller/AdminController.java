package com.gorasr6.recruiter_mailer.controller;

import com.gorasr6.recruiter_mailer.domain.Recipient;
import com.gorasr6.recruiter_mailer.domain.RecipientStatus;
import com.gorasr6.recruiter_mailer.repository.RecipientRepository;
import com.gorasr6.recruiter_mailer.service.EmailSenderService;
import com.gorasr6.recruiter_mailer.service.ExcelImportService;
import jakarta.mail.MessagingException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
@Slf4j
public class AdminController {

    private final ExcelImportService excelImportService;
    private final EmailSenderService emailSenderService;
    private final RecipientRepository recipientRepository;

    /**
     * Upload Excel file with recruiters
     */
    @PostMapping("/import")
    public ResponseEntity<Map<String, Object>> importRecruiters(@RequestParam("file") MultipartFile file) {
        try {
            List<Recipient> imported = excelImportService.importFromExcel(file);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("count", imported.size());
            response.put("message", "Successfully imported " + imported.size() + " recipients");
            return ResponseEntity.ok(response);
        } catch (IOException e) {
            log.error("Error importing Excel: {}", e.getMessage());
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Get all recipients
     */
    @GetMapping("/recipients")
    public ResponseEntity<List<Recipient>> getAllRecipients() {
        return ResponseEntity.ok(recipientRepository.findAll());
    }

    /**
     * Get recipients by status
     */
    @GetMapping("/recipients/status/{status}")
    public ResponseEntity<List<Recipient>> getRecipientsByStatus(@PathVariable RecipientStatus status) {
        return ResponseEntity.ok(recipientRepository.findByStatus(status));
    }

    /**
     * Send initial emails to all NEW recipients
     */
    @PostMapping("/send-initial")
    public ResponseEntity<Map<String, Object>> sendInitialEmails() {
        List<Recipient> recipients = recipientRepository.findByStatus(RecipientStatus.NEW);

        int sent = 0;
        int failed = 0;

        for (Recipient recipient : recipients) {
            try {
                emailSenderService.sendInitialEmail(recipient);
                sent++;
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                log.error("Interrupted while sending email to {}: {}", recipient.getEmail(), e.getMessage());
                failed++;
            } catch (MessagingException | java.io.UnsupportedEncodingException e) {
                log.error("Failed to send email to {}: {}", recipient.getEmail(), e.getMessage());
                failed++;
            }
        }

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("sent", sent);
        response.put("failed", failed);
        response.put("total", recipients.size());
        return ResponseEntity.ok(response);
    }

    /**
     * Send initial email to specific recipient
     */
    @PostMapping("/recipients/{id}/send")
    public ResponseEntity<Map<String, Object>> sendEmailToRecipient(@PathVariable Long id) {
        Recipient recipient = recipientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Recipient not found"));

        try {
            emailSenderService.sendInitialEmail(recipient);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Email sent to " + recipient.getEmail());
            return ResponseEntity.ok(response);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("Interrupted while sending email: {}", e.getMessage());
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        } catch (MessagingException | java.io.UnsupportedEncodingException e) {
            log.error("Failed to send email: {}", e.getMessage());
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Mark a recipient as replied (manual action)
     */
    @PostMapping("/recipients/{id}/replied")
    public ResponseEntity<Map<String, Object>> markAsReplied(@PathVariable Long id) {
        Recipient recipient = recipientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Recipient not found"));

        recipient.setStatus(RecipientStatus.REPLIED);
        recipient.setRepliedAt(LocalDateTime.now());
        recipientRepository.save(recipient);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", recipient.getEmail() + " marked as replied");
        return ResponseEntity.ok(response);
    }

    /**
     * Get dashboard statistics
     */
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("total", recipientRepository.count());
        stats.put("new", recipientRepository.findByStatus(RecipientStatus.NEW).size());
        stats.put("sent", recipientRepository.findByStatus(RecipientStatus.SENT).size());
        stats.put("opened", recipientRepository.findByStatus(RecipientStatus.OPENED).size());
        stats.put("followupSent", recipientRepository.findByStatus(RecipientStatus.FOLLOWUP_SENT).size());
        stats.put("replied", recipientRepository.findByStatus(RecipientStatus.REPLIED).size());
        stats.put("ignored", recipientRepository.findByStatus(RecipientStatus.IGNORED).size());
        return ResponseEntity.ok(stats);
    }
}

