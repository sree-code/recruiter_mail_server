package com.gorasr6.recruiter_mailer.repository;

import com.gorasr6.recruiter_mailer.domain.Recipient;
import com.gorasr6.recruiter_mailer.domain.RecipientStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface RecipientRepository extends JpaRepository<Recipient, Long> {

    Optional<Recipient> findByEmail(String email);

    Optional<Recipient> findByTrackingToken(String trackingToken);

    Optional<Recipient> findByMessageId(String messageId);

    // Find recipients ready for follow-up
    List<Recipient> findByStatusInAndOpenedAtIsNotNullAndFollowupSentAtIsNullAndRepliedAtIsNullAndOpenedAtBefore(
            List<RecipientStatus> statuses, LocalDateTime openedBefore);

    // Find recipients to mark as ignored
    List<Recipient> findByStatusAndRepliedAtIsNullAndFollowupSentAtBefore(
            RecipientStatus status, LocalDateTime followupSentBefore);

    // Get all by status
    List<Recipient> findByStatus(RecipientStatus status);
}

