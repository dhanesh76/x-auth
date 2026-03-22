package dev.d76.otp.contract.client;

import dev.d76.otp.contract.dto.request.GenerateOtpRequest;
import dev.d76.otp.contract.dto.request.VerifyOtpRequest;
import dev.d76.otp.contract.dto.response.GenerateOtpResponse;
import jakarta.validation.Valid;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "otp-service")
public interface OtpClient {

    @PostMapping("/internal/otp/generate")
    GenerateOtpResponse generate(@RequestBody @Valid GenerateOtpRequest request);

    @PostMapping("/internal/otp/verify")
    void verify(@RequestBody @Valid VerifyOtpRequest request);
}