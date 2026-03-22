package dev.d76.authx.common.security;

import lombok.Builder;
import lombok.Getter;
import lombok.NonNull;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;

@Getter
@Builder
public class UserPrincipal implements UserDetails {

    private final Long userId;
    private final String email;
    private final IdentityProvider identityProvider;
    private final Collection<? extends GrantedAuthority> authorities;

    public static UserPrincipal fromClaims(AuthClaims claims) {
        return UserPrincipal.builder()
                .userId(claims.userId())
                .email(claims.email())
                .identityProvider(claims.identityProvider())
                .authorities(claims.authorities())
                .build();
    }

    @Override
    public String getPassword() { return null; }

    @Override
    public @NonNull String getUsername() { return email; }

    @Override
    public @NonNull Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }
}
