package com.gorasr6.recruiter_mailer.service;

import com.gorasr6.recruiter_mailer.domain.Recipient;
import com.gorasr6.recruiter_mailer.domain.RecipientStatus;
import com.gorasr6.recruiter_mailer.repository.RecipientRepository;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class TrackingService {

    private final RecipientRepository recipientRepository;

    @Transactional
    public void recordOpen(String token, HttpServletRequest request) {
        Optional<Recipient> recipientOpt = recipientRepository.findByTrackingToken(token);

        if (recipientOpt.isEmpty()) {
            log.warn("Tracking token not found: {}", token);
            return;
        }

        Recipient recipient = recipientOpt.get();

        // Only record first open
        if (recipient.getOpenedAt() == null) {
            recipient.setOpenedAt(LocalDateTime.now());
            recipient.setStatus(RecipientStatus.OPENED);

            // Optional: record user agent and IP
            recipient.setOpenUserAgent(request.getHeader("User-Agent"));
            recipient.setOpenIp(getClientIp(request));

            recipientRepository.save(recipient);

            log.info("Email opened by: {} at {}", recipient.getEmail(), recipient.getOpenedAt());
        }
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        // If multiple IPs, take the first one
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}

