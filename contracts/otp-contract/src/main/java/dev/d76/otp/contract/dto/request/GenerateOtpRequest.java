package dev.d76.otp.contract.dto.request;

import dev.d76.otp.contract.model.OtpPurpose;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record GenerateOtpRequest(
        @Email @NotBlank String email,
        @NotNull OtpPurpose purpose
) {
}
