//package com.example.musicweb.security;
//
//import io.jsonwebtoken.*;
//import io.jsonwebtoken.security.Keys;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.stereotype.Component;
//
//import javax.crypto.SecretKey;
//import java.nio.charset.StandardCharsets;
//import java.util.Date;
//
//@Component
//public class JwtUtil {
//
//    @Value("${jwt.secret}")
//    private String secretKeyString;
//
//    private SecretKey getSecretKey() {
//        return Keys.hmacShaKeyFor(secretKeyString.getBytes(StandardCharsets.UTF_8));
//    }
//
//    // Generate token với thời gian sống (minutes)
//    public String generateToken(String username, int minutes) {
//        Date now = new Date();
//        Date expiry = new Date(now.getTime() + minutes * 60 * 1000);
//
//        return Jwts.builder()
//                .setSubject(username)
//                .setIssuedAt(now)
//                .setExpiration(expiry)
//                .signWith(getSecretKey(), SignatureAlgorithm.HS256)
//                .compact();
//    }
//
//    public String extractUsername(String token) {
//        return Jwts.parserBuilder()
//                .setSigningKey(getSecretKey())
//                .build()
//                .parseClaimsJws(token)
//                .getBody()
//                .getSubject();
//    }
//
//    public boolean validateToken(String token) {
//        try {
//            Jwts.parserBuilder()
//                    .setSigningKey(getSecretKey())
//                    .build()
//                    .parseClaimsJws(token);
//            return true;
//        } catch (JwtException | IllegalArgumentException e) {
//            return false;
//        }
//    }
//}

package com.example.musicweb.security;

import com.example.musicweb.entity.User;
import com.example.musicweb.exception.AppException;
import com.example.musicweb.exception.ErrorCode;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.UUID;
import org.springframework.security.core.Authentication;

import static com.example.musicweb.common.utils.HashUtils.resolveToken;

@Component
public class JwtUtil {

    @Value("${jwt.secret}")
    private String secretKeyString;

    @Value("${jwt.access-token-expiration-minutes}")
    private int accessTokenExpiration;

    @Value("${jwt.refresh-token-expiration-minutes}")
    private int refreshTokenExpiration;
    private SecretKey getSecretKey() {
        return Keys.hmacShaKeyFor(secretKeyString.getBytes(StandardCharsets.UTF_8));
    }

    // Generate token với thời gian sống (minutes)

    /** Với function generateToken này phải truyền vào Object User và thêm vao payload(claim)
     * các thông tin của User như fullName, email, role hoặc bất cứ field gì mà em cần
     * để khi cần những thông tin đó thay v phải xuống database lấy thì em có thể verify token và lấy nó ra thôi đỡ 1 query nha
     *
     * Thời gian sống của token em phải đưa ra config nha
     *
     * Tham số jti em nên tạo trong function generateToken luôn nha tránh tạo lung tung khó quản lý
     *
     * AccessToken và RefreshToken nó làm 2 việc khác nhau nên nó cần phải có type để mình check
     * ở mỗi request chứ hk thể cầm RefreshToken đi xác thực cũng được là sai logic nha
     *
     */
    public String generateToken(User user, boolean isRefreshToken) {
        Date now = new Date();
        int ttl = isRefreshToken ? refreshTokenExpiration : accessTokenExpiration;
        Date expiry = new Date(now.getTime() + ttl * 60 * 1000);

        return Jwts.builder()
                .setSubject(user.getUsername())
                .setId(UUID.randomUUID().toString()) // jti random
                .claim("type", isRefreshToken ? "refresh" : "access")
                .claim("username" , user.getUsername())
                .claim("email" , user.getEmail())
                .claim("userId" , user.getId())
                .claim("role", user.getRole().toString())
                .claim("fullname",user.getFullName())
                .claim("provider",user.getProvider())
                .claim("userTopicTypes",user.getUserTopicTypes())
                .setIssuedAt(now)
                .setExpiration(expiry)
                .signWith(getSecretKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    public String generateTokenForRefresh(Claims claims, boolean isRefreshToken) {
        Date now = new Date();
        int ttl = isRefreshToken ? refreshTokenExpiration : accessTokenExpiration;
        Date expiry = new Date(now.getTime() + ttl * 60 * 1000);

        return Jwts.builder()
                .setSubject(claims.getSubject())
                .setId(UUID.randomUUID().toString()) // jti mới
                .claim("type", isRefreshToken ? "refresh" : "access")
                .claim("username", claims.get("username"))
                .claim("email", claims.get("email"))
                .claim("userId", claims.get("userId"))
                .claim("role", claims.get("role"))
                .claim("fullname", claims.get("fullname"))
                .claim("provider", claims.get("provider"))
                .claim("userTopicTypes", claims.get("userTopicTypes"))
                .setIssuedAt(now)
                .setExpiration(expiry)
                .signWith(getSecretKey(), SignatureAlgorithm.HS256)
                .compact();
    }
    public Claims extractAllClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSecretKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    public String extractUsername(String token) {
        return extractAllClaims(token).getSubject();
    }

    public String extractJti(String token) {
        return extractAllClaims(token).getId();
    }

    public String extractType(String token) {
        return extractAllClaims(token).get("type", String.class);
    }

    public boolean validateToken(String token) {
        try {
            extractAllClaims(token); // chỉ cần parse, nếu sai sẽ ném exception
            return true;
        } catch (ExpiredJwtException e) {
            throw new AppException(ErrorCode.TOKEN_EXPIRED);
        } catch (JwtException | IllegalArgumentException e) {
            throw new AppException(ErrorCode.TOKEN_INVALID);
        }
    }

    public String getCurrentUsername(HttpServletRequest request, boolean isRequire) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated()) {
            Object principal = authentication.getPrincipal();

            if (principal instanceof UserDetails userDetails) {
                return userDetails.getUsername();
            }

            if (principal instanceof String s && !"anonymousUser".equals(s)) {
                return s;
            }
        }
        String token = resolveToken(request);
        if (token != null && !token.isBlank()) {
            try {
                Claims claims = extractAllClaims(token);
                if (claims != null) {
                    // Ưu tiên username trước
                    String username = claims.get("username", String.class);
                    if (username != null) {
                        return username;
                    }

                    String email = claims.get("email", String.class);
                    if (email != null) {
                        return email;
                    }
                }

                if (!isRequire) {
                    return null;
                }
                throw new AppException(ErrorCode.TOKEN_INVALID);

            } catch (JwtException | IllegalArgumentException e) {
                if (!isRequire) {
                    return null;
                }
                throw new AppException(ErrorCode.TOKEN_INVALID);
            }
        }

        // 3. Không có context + không có token
        if (isRequire) {
            throw new AppException(ErrorCode.TOKEN_INVALID);
        }
        return null;
    }


    // Overload cho tiện: mặc định require = true
    public String getCurrentUsername(HttpServletRequest request) {
        return getCurrentUsername(request, true);
    }


}

