package dev.d76.authx.security.autoconfigure;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "authx")
public class AuthxSecurityProperties {

    private final Jwt jwt = new Jwt();

    @Getter
    @Setter
    public static class Jwt {
        /** Path to RSA public key PEM. Example: classpath:keys/public.pem */
        private String publicKey;

        /** Expected issuer — must match auth-service TOKEN_ISSUER */
        private String issuer = "d76-auth-server";

        /** Clock skew tolerance in seconds */
        private long clockSkewSeconds = 30;
    }
}