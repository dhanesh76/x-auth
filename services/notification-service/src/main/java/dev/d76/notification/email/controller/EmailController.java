package dev.d76.notification.email.controller;

import dev.d76.notification.contract.client.EmailClient;
import dev.d76.notification.contract.dto.request.SendEmailRequest;
import dev.d76.notification.email.service.EmailService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class EmailController implements EmailClient {

    private final EmailService emailService;

    @Override
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void sendEmail(@RequestBody @Valid SendEmailRequest request) {
        emailService.send(request);
    }
}