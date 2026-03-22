package dev.d76.otp.contract.dto.request;

import dev.d76.otp.contract.model.OtpPurpose;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record VerifyOtpRequest(
        @Email @NotBlank String email,
        @NotBlank String otp,
        @NotNull OtpPurpose purpose
) {}