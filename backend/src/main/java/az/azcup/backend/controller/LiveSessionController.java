package az.azcup.backend.controller;

import az.azcup.backend.dto.live.LiveCodeUpdateRequest;
import az.azcup.backend.dto.live.LiveHelpRequest;
import az.azcup.backend.dto.live.LiveSessionDto;
import az.azcup.backend.dto.live.LiveSessionStateDto;
import az.azcup.backend.dto.live.LiveStatusRequest;
import az.azcup.backend.security.UserPrincipal;
import az.azcup.backend.service.LiveSessionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// Onlayn dərs zamanı müəllim/şagird arasında canlı kod güzgüləməsi üçün
// endpoint-lər — bax: LiveSessionService (sadə "polling" mexanizmi, WebSocket
// YOX). Sessiya kodunu BİLƏN istənilən giriş etmiş istifadəçi ona qoşula
// bilər (əlavə "üzvlük" yoxlaması yoxdur) — qısa kod özü artıq bir növ
// giriş açarıdır (müəllim onu yalnız öz şagirdinə söz ilə deyir). Digər şagirdlərin
// kodunu isə yalnız müəllim/admin alır (bax: LiveSessionService.toDto).
@RestController
@RequestMapping("/api/live/sessions")
public class LiveSessionController {

    // Bütün faktiki sessiya idarəetməsini yerinə yetirən servis.
    private final LiveSessionService liveSessionService;

    // Spring tərəfindən inject olunan LiveSessionService-i sahəyə təyin edir.
    public LiveSessionController(LiveSessionService liveSessionService) {
        this.liveSessionService = liveSessionService;
    }

    // Yeni canlı dərs sessiyası yaradır — yalnız müəllim/admin başlada bilər.
    @PostMapping
    @PreAuthorize("hasAnyRole('TEACHER','ADMIN')")
    public ResponseEntity<LiveSessionDto> createSession() {
        return ResponseEntity.status(HttpStatus.CREATED).body(liveSessionService.createSession());
    }

    // Sessiyanın hazırkı vəziyyətini qaytarır — hər iki tərəf bunu tez-tez
    // (poll edərək) çağırır ki, digərinin kodundakı dəyişikliyi görsün.
    @GetMapping("/{code}")
    public LiveSessionStateDto getState(@PathVariable String code, @AuthenticationPrincipal UserPrincipal principal) {
        return liveSessionService.getState(code, principal.getUser());
    }

    // Müəllim panelinin kodunu yeniləyir.
    @PutMapping("/{code}/teacher")
    @PreAuthorize("hasAnyRole('TEACHER','ADMIN')")
    public LiveSessionStateDto updateTeacherCode(
            @PathVariable String code,
            @RequestBody LiveCodeUpdateRequest request,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        return liveSessionService.updateTeacherCode(code, principal.getUser(), request.getSourceCode());
    }

    // Şagirdin öz panelindəki kodunu yeniləyir — şagirdin kimliyi JWT-dən
    // (principal) götürülür, sorğu gövdəsindən YOX, ona görə şagird başqa
    // şagirdin adına yaza bilməz.
    @PutMapping("/{code}/student")
    @PreAuthorize("hasAnyRole('STUDENT','ADMIN')")
    public LiveSessionStateDto updateStudentCode(
            @PathVariable String code,
            @RequestBody LiveCodeUpdateRequest request,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        return liveSessionService.updateStudentCode(
                code, principal.getUser(), request.getSourceCode());
    }

    // Şagird "✋ Kömək istə" düyməsini açıb-bağlayır — müəllim panelindəki
    // çipi fərqləndirmək üçün (bax: index.html renderLiveStudentList).
    @PutMapping("/{code}/help")
    @PreAuthorize("hasAnyRole('STUDENT','ADMIN')")
    public LiveSessionStateDto setNeedsHelp(
            @PathVariable String code,
            @RequestBody LiveHelpRequest request,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        return liveSessionService.setStudentNeedsHelp(
                code, principal.getUser(), request.isNeedsHelp());
    }

    // Şagird öz kodunu "İşə sal" etdikdən sonra nəticəni (ACCEPTED,
    // COMPILE_ERROR və s.) bildirir — /api/run ümumi endpoint-i canlı
    // sessiyadan xəbərsiz olduğu üçün bu, AYRI bir çağırışdır (bax: index.html
    // runLiveCode). Müəllim panelindəki çip bununla rəngli işarələnir.
    @PutMapping("/{code}/status")
    @PreAuthorize("hasAnyRole('STUDENT','ADMIN')")
    public LiveSessionStateDto setLastStatus(
            @PathVariable String code,
            @RequestBody LiveStatusRequest request,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        return liveSessionService.setStudentLastStatus(
                code, principal.getUser(), request.getStatus());
    }
}
