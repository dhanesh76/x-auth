
package dev.d76.authx.common.security;

public enum IdentityProvider {

    EMAIL,
    GOOGLE,
    GITHUB;

    public static IdentityProvider fromValue(String value) {
        if (value == null) {
            throw new IllegalArgumentException("Identity provider value is null");
        }
        try {
            return IdentityProvider.valueOf(value.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                    "Unrecognised identity provider: " + value);
        }
    }
}