package com.gorasr6.recruiter_mailer.service;

import com.gorasr6.recruiter_mailer.config.AppProperties;
import com.gorasr6.recruiter_mailer.domain.Recipient;
import com.gorasr6.recruiter_mailer.domain.RecipientStatus;
import com.gorasr6.recruiter_mailer.repository.RecipientRepository;
import jakarta.mail.MessagingException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class FollowupSchedulerService {

    private final RecipientRepository recipientRepository;
    private final EmailSenderService emailSenderService;
    private final AppProperties appProperties;

    /**
     * Runs every hour to send follow-ups to recipients who opened but didn't reply
     */
    @Scheduled(cron = "0 0 * * * *") // Every hour at minute 0
    @Transactional
    public void sendFollowups() {
        log.info("Running follow-up job...");

        LocalDateTime openedBefore = LocalDateTime.now()
                .minusHours(appProperties.getFollowup().getAfterHours());

        List<Recipient> recipients = recipientRepository
                .findByStatusInAndOpenedAtIsNotNullAndFollowupSentAtIsNullAndRepliedAtIsNullAndOpenedAtBefore(
                        List.of(RecipientStatus.OPENED, RecipientStatus.SENT),
                        openedBefore
                );

        log.info("Found {} recipients ready for follow-up", recipients.size());

        for (Recipient recipient : recipients) {
            try {
                emailSenderService.sendFollowupEmail(recipient);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                log.error("Interrupted while sending follow-up to {}: {}", recipient.getEmail(), e.getMessage());
                break; // Stop processing if interrupted
            } catch (MessagingException | java.io.UnsupportedEncodingException e) {
                log.error("Failed to send follow-up to {}: {}", recipient.getEmail(), e.getMessage());
            }
        }

        log.info("Follow-up job completed");
    }

    /**
     * Runs daily to mark recipients as ignored if no reply after follow-up
     */
    @Scheduled(cron = "0 0 2 * * *") // Every day at 2 AM
    @Transactional
    public void markAsIgnored() {
        log.info("Running ignore job...");

        LocalDateTime followupSentBefore = LocalDateTime.now()
                .minusDays(appProperties.getIgnore().getAfterDays());

        List<Recipient> recipients = recipientRepository
                .findByStatusAndRepliedAtIsNullAndFollowupSentAtBefore(
                        RecipientStatus.FOLLOWUP_SENT,
                        followupSentBefore
                );

        log.info("Found {} recipients to mark as ignored", recipients.size());

        for (Recipient recipient : recipients) {
            recipient.setStatus(RecipientStatus.IGNORED);
            recipient.setIgnoredAt(LocalDateTime.now());
            recipientRepository.save(recipient);
            log.info("Marked as ignored: {}", recipient.getEmail());
        }

        log.info("Ignore job completed");
    }
}

