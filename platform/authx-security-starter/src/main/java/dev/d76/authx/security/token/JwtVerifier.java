package dev.d76.authx.security.token;

import dev.d76.authx.common.security.AuthAttributes;
import dev.d76.authx.common.security.AuthClaims;
import dev.d76.authx.common.security.IdentityProvider;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import java.util.List;

@Slf4j
public class JwtVerifier {

    private final PublicKey publicKey;
    private final String issuer;
    private final long clockSkewSeconds;

    public JwtVerifier(String publicKeyPath, String issuer, long clockSkewSeconds) {
        this.publicKey = loadPublicKey(publicKeyPath);
        this.issuer = issuer;
        this.clockSkewSeconds = clockSkewSeconds;
    }

    public AuthClaims verify(String token) {
        return parseClaims(extractClaims(token));
    }

    private Claims extractClaims(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(publicKey)
                    .requireIssuer(issuer)
                    .clockSkewSeconds(clockSkewSeconds)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (JwtException ex) {
            log.debug("JWT verification failed: {}", ex.getMessage());
            throw new InvalidTokenException("Invalid or expired token", ex);
        }
    }

    private AuthClaims parseClaims(Claims claims) {

        String subject = claims.getSubject();
        if (subject == null) {
            throw new InvalidTokenException("Token subject missing");
        }

        long userId;
        try {
            userId = Long.parseLong(subject);
        } catch (NumberFormatException e) {
            throw new InvalidTokenException(
                    "Token subject malformed — expected numeric userId, got: " + subject);
        }

        String email = claims.get(AuthAttributes.EMAIL, String.class);
        if (email == null) {
            throw new InvalidTokenException("Token email claim missing");
        }

        String providerValue = claims.get(AuthAttributes.IDENTITY_PROVIDER, String.class);
        if (providerValue == null) {
            throw new InvalidTokenException("Token identityProvider claim missing");
        }

        IdentityProvider provider;
        try {
            provider = IdentityProvider.fromValue(providerValue);
        } catch (IllegalArgumentException e) {
            throw new InvalidTokenException(
                    "Unrecognised identityProvider: " + providerValue);
        }

        Object rolesClaim = claims.get(AuthAttributes.ROLES);
        List<String> roles = rolesClaim instanceof List<?> raw
                ? raw.stream()
                .filter(String.class::isInstance)
                .map(String.class::cast)
                .toList()
                : List.of();

        return new AuthClaims(userId, email, provider, roles);
    }

    private PublicKey loadPublicKey(String path) {
        try {
            String pem = readPem(path);
            byte[] decoded = Base64.getDecoder().decode(pem);
            return KeyFactory.getInstance("RSA")
                    .generatePublic(new X509EncodedKeySpec(decoded));
        } catch (Exception e) {
            throw new IllegalStateException(
                    "Failed to load RSA public key from: " + path +
                            ". Ensure the file is X509 PEM format.", e);
        }
    }

    private String readPem(String path) throws IOException {
        String content;
        if (path.startsWith("classpath:")) {
            String resource = path.substring("classpath:".length());
            try (InputStream is = getClass()
                    .getClassLoader()
                    .getResourceAsStream(resource)) {
                if (is == null) {
                    throw new IOException("Classpath resource not found: " + resource);
                }
                content = new String(is.readAllBytes(), StandardCharsets.UTF_8);
            }
        } else {
            content = Files.readString(Path.of(path));
        }
        return content
                .replace("-----BEGIN PUBLIC KEY-----", "")
                .replace("-----END PUBLIC KEY-----", "")
                .replaceAll("\\s", "");
    }
}
