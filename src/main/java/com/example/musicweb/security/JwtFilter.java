package com.example.musicweb.security;

import com.example.musicweb.exception.AppException;
import com.example.musicweb.exception.ErrorCode;
import com.example.musicweb.repository.UserRepository;
import com.example.musicweb.service.BlacklistService;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@Component
@RequiredArgsConstructor
public class JwtFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;
    private final BlacklistService blacklistService;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        if (!"OPTIONS".equalsIgnoreCase(request.getMethod())) {
            String authHeader = request.getHeader("Authorization");
            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                String token = authHeader.substring(7);
                try {
                    if (jwtUtil.validateToken(token)) {
                        var userEntity = userRepository.findByUsername(jwtUtil.extractUsername(token))
                                .orElseThrow(() -> new AppException(ErrorCode.AUTH_USER_NOT_FOUND));

                        String jti = jwtUtil.extractJti(token);
                        if (blacklistService.isRefreshBlacklisted(userEntity.getId(), jti)) {
                            throw new AppException(ErrorCode.REFRESH_TOKEN_INVALID);
                        }

                        UserDetails userDetails = org.springframework.security.core.userdetails.User
                                .withUsername(userEntity.getUsername())
                                .password(userEntity.getPassword())
                                .authorities(userEntity.getRole().name())
                                .build();

                        UsernamePasswordAuthenticationToken authToken =
                                new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                        authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                        SecurityContextHolder.getContext().setAuthentication(authToken);
                    }
                } catch (ExpiredJwtException e) {
                    throw new AppException(ErrorCode.TOKEN_EXPIRED);
                } catch (JwtException e) {
                    throw new AppException(ErrorCode.TOKEN_INVALID);
                }
            }
        }

        filterChain.doFilter(request, response);
    }
}
