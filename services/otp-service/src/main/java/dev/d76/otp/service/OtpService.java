package dev.d76.otp.service;

import dev.d76.authx.common.cache.CacheService;
import dev.d76.otp.contract.dto.request.GenerateOtpRequest;
import dev.d76.otp.contract.dto.request.VerifyOtpRequest;
import dev.d76.otp.contract.dto.response.GenerateOtpResponse;
import dev.d76.otp.contract.model.OtpPurpose;
import dev.d76.otp.exception.OtpErrorCode;
import dev.d76.spring.exception.BusinessException;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class OtpService {

    private final CacheService cacheService;
    private final SecureRandom secureRandom;
    private final int otpLength;

    @Getter
    private final long ttlSeconds;

    public OtpService(
            CacheService cacheService,
            @Value("${application.otp.length}") int otpLength,
            @Value("${application.otp.ttl.seconds}") long ttlSeconds) {
        this.cacheService = cacheService;
        this.otpLength = otpLength;
        this.ttlSeconds = ttlSeconds;
        this.secureRandom = new SecureRandom();
    }

    public GenerateOtpResponse generate(GenerateOtpRequest request) {
        String otp = generateOtp();
        cacheService.put(
                cacheKey(request.email(), request.purpose()),
                otp,
                ttlSeconds,
                TimeUnit.SECONDS);
        return new GenerateOtpResponse(otp);
    }

    public void verify(VerifyOtpRequest request) {
        String key = cacheKey(request.email(), request.purpose());

        String stored = cacheService.get(key, String.class)
                .orElseThrow(() -> new BusinessException(OtpErrorCode.OTP_EXPIRED));

        if (!stored.equals(request.otp())) {
            log.warn("OTP mismatch email={} purpose={}",
                    request.email(), request.purpose());
            throw new BusinessException(OtpErrorCode.INVALID_OTP);
        }

        cacheService.evict(key);
    }

    private String cacheKey(String email, OtpPurpose purpose) {
        return email + ":" + purpose.name();
    }

    private String generateOtp() {
        int range = (int) Math.pow(10, otpLength);
        return String.format("%0" + otpLength + "d", secureRandom.nextInt(range));
    }
}