package com.divami.familyleague.controller;

import com.divami.familyleague.dto.request.BulkEmailRequest;
import com.divami.familyleague.service.interfaces.EmailService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin/communications")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
@Tag(name = "Bulk Communication", description = "Admin sends custom messages to selected or all users")
public class BulkCommunicationController {

    private final EmailService emailService;

    @PostMapping("/bulk")
    @Operation(summary = "Send bulk email to selected users (Admin only)",
               description = "Leave userIds empty to send to all active users.")
    public ResponseEntity<Map<String, Object>> sendBulk(@Valid @RequestBody BulkEmailRequest request) {
        int sent = emailService.sendBulk(request);
        return ResponseEntity.ok(Map.of("sent", sent, "subject", request.getSubject()));
    }
}
