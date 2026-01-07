package com.gorasr6.recruiter_mailer.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "recipients")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Recipient {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(name = "first_name")
    private String firstName;

    @Column(name = "last_name")
    private String lastName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private RecipientStatus status = RecipientStatus.NEW;

    @Column(name = "tracking_token", unique = true, nullable = false)
    @Builder.Default
    private String trackingToken = UUID.randomUUID().toString();

    @Column(name = "sent_at")
    private LocalDateTime sentAt;

    @Column(name = "opened_at")
    private LocalDateTime openedAt;

    @Column(name = "followup_sent_at")
    private LocalDateTime followupSentAt;

    @Column(name = "ignored_at")
    private LocalDateTime ignoredAt;

    @Column(name = "replied_at")
    private LocalDateTime repliedAt;

    @Column(name = "message_id")
    private String messageId;

    @Column(name = "open_user_agent")
    private String openUserAgent;

    @Column(name = "open_ip")
    private String openIp;

    @PrePersist
    public void prePersist() {
        if (trackingToken == null) {
            trackingToken = UUID.randomUUID().toString();
        }
        if (status == null) {
            status = RecipientStatus.NEW;
        }
    }
}

