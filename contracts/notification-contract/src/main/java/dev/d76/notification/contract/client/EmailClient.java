package dev.d76.notification.contract.client;

import dev.d76.notification.contract.dto.request.SendEmailRequest;
import jakarta.validation.Valid;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "notification-service")
public interface EmailClient {

    @PostMapping("/internal/notifications/email")
    void sendEmail(@RequestBody @Valid SendEmailRequest request);
}