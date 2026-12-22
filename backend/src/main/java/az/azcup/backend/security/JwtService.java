package az.azcup.backend.security;

import java.util.Base64;
import java.util.Arrays;
import java.security.SecureRandom;
import java.security.MessageDigest;
import java.security.GeneralSecurityException;
import javax.crypto.spec.SecretKeySpec;
import javax.crypto.Mac;
import org.slf4j.LoggerFactory;
import org.slf4j.Logger;
import az.azcup.backend.entity.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;

// JWT (JSON Web Token) yaratmaq və doğrulamaq üçün mərkəzi servis.
// Token, istifadəçinin server-də sessiya saxlamadan (stateless) autentifikasiya
// olunmasına imkan verir: server tokeni imzalayır, müştəri onu hər sorğuda
// göndərir, server isə yalnız imzanı yoxlayaraq etibarlılığını təsdiqləyir.
@Service
public class JwtService {

    private static final Logger log = LoggerFactory.getLogger(JwtService.class);
    private static final int MIN_SECRET_BYTES = 32;
    private static final String PASSWORD_CLAIM = "pwd";

    // HMAC-SHA açarı — secret mətnindən bir dəfə hesablanır və yaddaşda saxlanılır
    // (hər dəfə yenidən yaratmağa ehtiyac yoxdur).
    private final SecretKey key;
    // Parol izini hesablamaq üçün (bax: passwordFingerprint).
    private final SecretKeySpec fingerprintKey;
    // Yaradılan tokenlərin nə qədər müddətdən sonra bitəcəyi (millisaniyələrlə).
    private final long expirationMillis;

    // İmza açarını (secret-dən) hesablayır və bitmə müddətini millisaniyəyə çevirir.
    public JwtService(
        // JWT_SECRET environment dəyişənindən gəlir (bax: application.yml). Bu açarı bilən istənilən şəxs saxta admin tokeni
        // yarada bilər, ona görə repoda heç bir standart dəyər yoxdur (bax: resolveSecret).
        @Value("${app.jwt.secret:}") String secret,
        @Value("${app.jwt.expiration-minutes}") long expirationMinutes,
        @Value("${app.production:false}") boolean production
    ) {
        byte[] secretBytes = resolveSecret(secret, production);
        this.key = Keys.hmacShaKeyFor(secretBytes);
        this.fingerprintKey = new SecretKeySpec(secretBytes, "HmacSHA256");
        this.expirationMillis = expirationMinutes * 60_000;
    }

    // Açar verilməyibsə: production-da tətbiq başlamır; lokal işdə hər başlanğıcda təsadüfi açar yaradılır (repo açıqdır,
    // sabit standart açar olsaydı onu hamı bilərdi). Verilib, amma qısa və ya nümunə mətnidirsə, heç yerdə qəbul edilmir.
    private static byte[] resolveSecret(String secret, boolean production) {
        if (secret == null || secret.isBlank()) {
            if (production) {
                throw new IllegalStateException("JWT_SECRET təyin olunmayıb. Təsadüfi dəyər verin, məs.: openssl rand -hex 48");
            }
            log.warn("JWT_SECRET təyin olunmayıb: müvəqqəti təsadüfi açar yaradıldı, yenidən başladanda hamı təzədən giriş etməlidir");
            byte[] random = new byte[64];
            new SecureRandom().nextBytes(random);
            return random;
        }
        byte[] bytes = secret.trim().getBytes(StandardCharsets.UTF_8);
        if (bytes.length < MIN_SECRET_BYTES || secret.startsWith("CHANGE-ME")) {
            throw new IllegalStateException("JWT_SECRET ən azı " + MIN_SECRET_BYTES
                + " baytlıq təsadüfi dəyər olmalıdır, məs.: openssl rand -hex 48");
        }
        return bytes;
    }

    // Uğurlu login/qeydiyyatdan sonra istifadəçi üçün imzalanmış token yaradır.
    // Token daxilində: subject=email, uid, role və parol izi (pwd) claim-ləri, yaranma/bitmə vaxtı.
    public String generateToken(User user) {
        Instant now = Instant.now();
        String roleName;
        if (user.getRole() != null) {
            roleName = user.getRole().name();
        } else {
            roleName = null;
        }
        return Jwts.builder()
            .subject(user.getEmail())
            .claim("uid", user.getId())
            .claim("role", roleName)
            .claim(PASSWORD_CLAIM, passwordFingerprint(user))
            .issuedAt(Date.from(now))
            .expiration(Date.from(now.plusMillis(expirationMillis)))
            .signWith(key)
            .compact();
    }

    // Tokendən (imza yoxlanıldıqdan sonra) e-poçt ünvanını çıxarır —
    // JwtAuthFilter bunu istifadəçini yenidən yükləmək üçün istifadə edir.
    public String extractEmail(String token) {
        return parseClaims(token).getSubject();
    }

    // Token istifadəçinin HAZIRKI parolu ilə verilibmi. Parol sıfırlananda/dəyişəndə hash dəyişir və əvvəl verilmiş bütün
    // tokenlər dərhal etibarsız olur (əvvəl onlar müddət bitənə, yəni 12 saata qədər işləyirdi). Bazada əlavə sütun lazım deyil.
    public boolean matchesCurrentPassword(String token, User user) {
        String claimed = parseClaims(token).get(PASSWORD_CLAIM, String.class);
        return claimed != null && MessageDigest.isEqual(
            claimed.getBytes(StandardCharsets.US_ASCII), passwordFingerprint(user).getBytes(StandardCharsets.US_ASCII));
    }

    // Parol hash-inin server açarı ilə HMAC-ı: tokeni oxuyan şəxs ondan hash haqqında heç nə öyrənə bilmir.
    private String passwordFingerprint(User user) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(fingerprintKey);
            byte[] digest = mac.doFinal(("pwd:" + user.getPasswordHash()).getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(Arrays.copyOf(digest, 16));
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("HmacSHA256 mövcud deyil", e);
        }
    }

    // Tokenin həm imzasının düzgün olduğunu, həm də vaxtının bitmədiyini
    // yoxlayır. İstənilən problem (saxta imza, korlanmış format, bitmiş vaxt)
    // sadəcə "etibarsız" (false) kimi qəbul edilir, xəta atılmır.
    public boolean isValid(String token) {
        try {
            Claims claims = parseClaims(token);
            return claims.getExpiration().after(new Date());
        } catch (Exception e) {
            return false;
        }
    }

    // Tokeni açıb daxilindəki claim-ləri (subject, uid, role və s.) qaytarır.
    // İmza yanlışdırsa (token saxtalaşdırılıbsa) bu metod istisna atır.
    private Claims parseClaims(String token) {
        return Jwts.parser()
            .verifyWith(key)
            .build()
            .parseSignedClaims(token)
            .getPayload();
    }
}
