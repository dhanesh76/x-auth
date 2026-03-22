package dev.d76.authx.security.filter;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.d76.authx.common.security.AuthClaims;
import dev.d76.authx.common.security.UserPrincipal;
import dev.d76.authx.security.token.InvalidTokenException;
import dev.d76.authx.security.token.JwtVerifier;
import dev.d76.spring.exception.CommonErrorCode;
import dev.d76.spring.exception.autoconfigure.web.ApiErrorResponse;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Slf4j
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtVerifier jwtVerifier;
    private final ObjectMapper objectMapper;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain chain) throws ServletException, IOException {

        String header = request.getHeader(HttpHeaders.AUTHORIZATION);

        if (header == null
                || !header.startsWith("Bearer ")
                || SecurityContextHolder.getContext().getAuthentication() != null) {
            chain.doFilter(request, response);
            return;
        }

        String token = header.substring("Bearer ".length()).trim();

        try {
            AuthClaims claims = jwtVerifier.verify(token);
            UserPrincipal principal = UserPrincipal.fromClaims(claims);

            var authToken = UsernamePasswordAuthenticationToken.authenticated(
                    principal, null, principal.getAuthorities());
            authToken.setDetails(
                    new WebAuthenticationDetailsSource().buildDetails(request));
            SecurityContextHolder.getContext().setAuthentication(authToken);

        } catch (InvalidTokenException e) {
            log.debug("Invalid token on {} — {}",
                    request.getRequestURI(), e.getMessage());
            writeUnauthorized(response, request, e.getMessage());
            return;
        }

        chain.doFilter(request, response);
    }

    private void writeUnauthorized(
            HttpServletResponse response,
            HttpServletRequest request,
            String message) throws IOException {
        var errorResponse = ApiErrorResponse
                .builderFrom(CommonErrorCode.UNAUTHORIZED, request)
                .message(message)
                .build();
        response.setStatus(errorResponse.httpStatusCode());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.getWriter().write(objectMapper.writeValueAsString(errorResponse));
    }
}