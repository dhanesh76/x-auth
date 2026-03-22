package dev.d76.notification.email.service;

import dev.d76.infra.mail.MailSenderRegistry;
import dev.d76.notification.contract.dto.request.SendEmailRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final MailSenderRegistry mailSenderRegistry;

    public void send(SendEmailRequest request) {
        mailSenderRegistry.resolve(request.contentType()).send(request);
    }
}