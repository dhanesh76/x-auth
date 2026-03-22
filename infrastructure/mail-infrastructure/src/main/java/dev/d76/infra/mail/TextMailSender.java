package dev.d76.infra.mail;

import dev.d76.notification.contract.dto.request.SendEmailRequest;
import dev.d76.notification.contract.model.MailContentType;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@RequiredArgsConstructor
public class TextMailSender implements MailSender {

    private final JavaMailSender javaMailSender;

    @Override
    public MailContentType supportedType() {
        return MailContentType.TEXT;
    }

    @Async
    @Override
    public void send(SendEmailRequest request) {
        var mail = new SimpleMailMessage();
        mail.setTo(request.to());
        mail.setSubject(request.subject());
        mail.setText(request.body());
        javaMailSender.send(mail);
    }
}