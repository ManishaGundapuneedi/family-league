package com.divami.familyleague.service.interfaces;

import com.divami.familyleague.dto.request.BulkEmailRequest;

public interface EmailService {
    void send(Long toUserId, String toEmail, String subject, String body, String eventType);
    void sendToAdmins(String subject, String body, String eventType);

    /**
     * Sends a bulk email to selected users (or all active users if userIds is empty).
     * Returns the number of recipients.
     */
    int sendBulk(BulkEmailRequest request);
}
