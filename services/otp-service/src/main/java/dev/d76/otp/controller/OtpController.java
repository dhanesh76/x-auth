package dev.d76.otp.controller;

import dev.d76.otp.contract.client.OtpClient;
import dev.d76.otp.contract.dto.request.GenerateOtpRequest;
import dev.d76.otp.contract.dto.request.VerifyOtpRequest;
import dev.d76.otp.contract.dto.response.GenerateOtpResponse;
import dev.d76.otp.service.OtpService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class OtpController implements OtpClient {

    private final OtpService otpService;

    @Override
    public GenerateOtpResponse generate(@RequestBody @Valid GenerateOtpRequest request) {
        return otpService.generate(request);
    }

    @Override
    public void verify(@RequestBody @Valid VerifyOtpRequest request) {
        otpService.verify(request);
    }
}