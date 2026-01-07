package com.gorasr6.recruiter_mailer.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "app")
@Data
public class AppProperties {

    private Resume resume = new Resume();
    private Tracking tracking = new Tracking();
    private Followup followup = new Followup();
    private Ignore ignore = new Ignore();
    private Email email = new Email();

    @Data
    public static class Resume {
        private String path = "resume/resume.pdf";
    }

    @Data
    public static class Tracking {
        private String baseUrl = "http://localhost:8080";
    }

    @Data
    public static class Followup {
        private int afterHours = 48; // Send follow-up after 48 hours
    }

    @Data
    public static class Ignore {
        private int afterDays = 7; // Mark as ignored after 7 days
    }

    @Data
    public static class Email {
        private String fromAddress = "your-email@example.com";
        private String fromName = "Your Name";
        private String subject = "Regarding Full-Stack Software Engineering Opportunities";
        private String followupSubject = "Following up: Software Engineering Opportunities";
        private int throttleMinMs = 300;
        private int throttleMaxMs = 800;
    }
}

