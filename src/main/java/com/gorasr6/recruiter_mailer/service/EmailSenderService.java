package com.gorasr6.recruiter_mailer.service;

import com.gorasr6.recruiter_mailer.config.AppProperties;
import com.gorasr6.recruiter_mailer.domain.Recipient;
import com.gorasr6.recruiter_mailer.domain.RecipientStatus;
import com.gorasr6.recruiter_mailer.repository.RecipientRepository;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.FileSystemResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

import java.io.File;
import java.time.LocalDateTime;
import java.util.Random;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailSenderService {

    private final JavaMailSender mailSender;
    private final SpringTemplateEngine templateEngine;
    private final RecipientRepository recipientRepository;
    private final AppProperties appProperties;
    private final Random random = new Random();

    @Transactional
    public void sendInitialEmail(Recipient recipient) throws MessagingException, InterruptedException, java.io.UnsupportedEncodingException {
        String trackingUrl = appProperties.getTracking().getBaseUrl() + "/t/" + recipient.getTrackingToken() + ".gif";

        Context context = new Context();
        context.setVariable("firstName", recipient.getFirstName());
        context.setVariable("lastName", recipient.getLastName());
        context.setVariable("trackingUrl", trackingUrl);

        String htmlContent = templateEngine.process("email/initial", context);

        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

        helper.setFrom(appProperties.getEmail().getFromAddress(), appProperties.getEmail().getFromName());
        helper.setTo(recipient.getEmail());
        helper.setSubject(appProperties.getEmail().getSubject());
        helper.setText(htmlContent, true);

        // Attach resume
        File resumeFile = new File(appProperties.getResume().getPath());
        if (resumeFile.exists()) {
            FileSystemResource resume = new FileSystemResource(resumeFile);
            helper.addAttachment(resumeFile.getName(), resume);
        } else {
            log.warn("Resume file not found at: {}", appProperties.getResume().getPath());
        }

        // Send email
        mailSender.send(message);

        // Update recipient
        recipient.setSentAt(LocalDateTime.now());
        recipient.setStatus(RecipientStatus.SENT);
        recipient.setMessageId(message.getMessageID());
        recipientRepository.save(recipient);

        log.info("Initial email sent to: {}", recipient.getEmail());

        // Throttle to avoid spam flags
        throttle();
    }

    @Transactional
    public void sendFollowupEmail(Recipient recipient) throws MessagingException, InterruptedException, java.io.UnsupportedEncodingException {
        String trackingUrl = appProperties.getTracking().getBaseUrl() + "/t/" + recipient.getTrackingToken() + ".gif";

        Context context = new Context();
        context.setVariable("firstName", recipient.getFirstName());
        context.setVariable("lastName", recipient.getLastName());
        context.setVariable("trackingUrl", trackingUrl);

        String htmlContent = templateEngine.process("email/followup", context);

        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

        helper.setFrom(appProperties.getEmail().getFromAddress(), appProperties.getEmail().getFromName());
        helper.setTo(recipient.getEmail());
        helper.setSubject(appProperties.getEmail().getFollowupSubject());
        helper.setText(htmlContent, true);

        // Optionally attach resume again
        File resumeFile = new File(appProperties.getResume().getPath());
        if (resumeFile.exists()) {
            FileSystemResource resume = new FileSystemResource(resumeFile);
            helper.addAttachment(resumeFile.getName(), resume);
        }

        // Send email
        mailSender.send(message);

        // Update recipient
        recipient.setFollowupSentAt(LocalDateTime.now());
        recipient.setStatus(RecipientStatus.FOLLOWUP_SENT);
        recipientRepository.save(recipient);

        log.info("Follow-up email sent to: {}", recipient.getEmail());

        // Throttle to avoid spam flags
        throttle();
    }

    private void throttle() throws InterruptedException {
        int minMs = appProperties.getEmail().getThrottleMinMs();
        int maxMs = appProperties.getEmail().getThrottleMaxMs();
        int sleepMs = minMs + random.nextInt(maxMs - minMs + 1);
        Thread.sleep(sleepMs);
    }
}

