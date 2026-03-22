package dev.d76.infra.mail;

import dev.d76.notification.contract.dto.request.SendEmailRequest;
import dev.d76.notification.contract.model.MailContentType;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@RequiredArgsConstructor
public class HtmlMailSender implements MailSender {

    private final JavaMailSender javaMailSender;

    @Override
    public MailContentType supportedType() {
        return MailContentType.HTML;
    }

    @Async
    @Override
    public void send(SendEmailRequest request) {
        try{
            MimeMessage mime = javaMailSender.createMimeMessage();
            MimeMessageHelper mimeHelper = new MimeMessageHelper(mime, true);

            mimeHelper.setTo(request.to());
            mimeHelper.setSubject(request.subject());
            mimeHelper.setText(request.body(), true);

            javaMailSender.send(mime);
        } catch (MessagingException e) {
            throw new RuntimeException(
                    "Failed to send HTML email to: " + request.to(), e);
        }
    }
}