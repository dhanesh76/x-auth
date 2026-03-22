

package dev.d76.authx.common.security;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.Collection;
import java.util.List;

public record AuthClaims(
        long userId,
        String email,
        IdentityProvider identityProvider,
        List<String> roles
) {

    public Collection<? extends GrantedAuthority> authorities() {
        return roles.stream()
                .map(SimpleGrantedAuthority::new)
                .toList();
    }
}
