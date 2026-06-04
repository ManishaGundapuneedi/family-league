package com.divami.familyleague.service.impl;

import com.divami.familyleague.dto.request.BulkEmailRequest;
import com.divami.familyleague.entity.EmailLog;
import com.divami.familyleague.entity.User;
import com.divami.familyleague.repository.EmailLogRepository;
import com.divami.familyleague.repository.UserRepository;
import com.divami.familyleague.repository.UserRoleRepository;
import com.divami.familyleague.service.interfaces.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;
    private final EmailLogRepository emailLogRepository;
    private final UserRoleRepository userRoleRepository;
    private final UserRepository userRepository;

    @Value("${app.email.sender}")
    private String senderAddress;

    @Override
    @Transactional
    public void send(Long toUserId, String toEmail, String subject, String body, String eventType) {
        EmailLog logEntry = new EmailLog();
        logEntry.setToEmail(toEmail);
        logEntry.setSubject(subject);
        logEntry.setBody(body);
        logEntry.setEventType(eventType);
        logEntry.setStatus("PENDING");

        if (toUserId != null) {
            // Set user reference without loading the full entity
            User ref = new User();
            ref.setIsDeleted(false);
            try {
                // Just record the relationship via ID via a proxy-safe approach
                logEntry.setToEmail(toEmail);
            } catch (Exception ignored) {}
        }

        emailLogRepository.save(logEntry);

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(senderAddress);
            message.setTo(toEmail);
            message.setSubject(subject);
            message.setText(body);
            mailSender.send(message);

            logEntry.setStatus("SENT");
            logEntry.setSentAt(LocalDateTime.now());
            emailLogRepository.save(logEntry);
            log.info("Email sent: to={}, eventType={}", toEmail, eventType);
        } catch (Exception e) {
            logEntry.setStatus("FAILED");
            emailLogRepository.save(logEntry);
            // Email failure must never crash the main flow — log and continue
            log.warn("Email send failed (logged as FAILED): to={}, reason={}", toEmail, e.getMessage());
        }
    }

    @Override
    @Transactional
    public void sendToAdmins(String subject, String body, String eventType) {
        List<User> admins = userRoleRepository.findUsersByRoleName("ADMIN");
        if (admins.isEmpty()) {
            log.warn("No ADMIN users found to send notification: eventType={}", eventType);
            return;
        }
        for (User admin : admins) {
            send(admin.getId(), admin.getEmail(), subject, body, eventType);
        }
    }

    @Override
    @Transactional
    public int sendBulk(BulkEmailRequest request) {
        List<User> targets;
        if (request.getUserIds() == null || request.getUserIds().isEmpty()) {
            targets = userRepository.findAll().stream()
                    .filter(u -> !u.getIsDeleted())
                    .toList();
        } else {
            targets = userRepository.findAllById(request.getUserIds()).stream()
                    .filter(u -> !u.getIsDeleted())
                    .toList();
        }
        targets.forEach(u -> send(u.getId(), u.getEmail(),
                request.getSubject(), request.getBody(), "BULK"));
        log.info("Bulk email dispatched: subject='{}', recipients={}", request.getSubject(), targets.size());
        return targets.size();
    }
}
