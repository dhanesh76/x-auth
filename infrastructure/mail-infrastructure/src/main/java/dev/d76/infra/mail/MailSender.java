package dev.d76.infra.mail;

import dev.d76.notification.contract.dto.request.SendEmailRequest;
import dev.d76.notification.contract.model.MailContentType;

public interface MailSender {
    void send(SendEmailRequest request);
    MailContentType supportedType();
}