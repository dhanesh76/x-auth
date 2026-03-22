package dev.d76.notification.contract.dto.request;

import dev.d76.notification.contract.model.MailContentType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record SendEmailRequest(
        @Email @NotBlank String to,
        @NotBlank String subject,
        @NotBlank String body,
        @NotNull MailContentType contentType
) {}