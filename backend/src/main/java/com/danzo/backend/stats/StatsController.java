package com.danzo.backend.stats;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/accounts/{accountId}")
public class StatsController {
    private final StatsService statsService;

    public StatsController(StatsService statsService) {
        this.statsService = statsService;
    }

    @GetMapping("/stats")
    public ResponseEntity<StatsResponse> getStats(
            @PathVariable Long accountId,
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
    ) {
        Long userId = Long.valueOf(jwt.getSubject());
        return ResponseEntity.ok(statsService.getStats(userId, accountId,from,to));
    }
    @GetMapping("/equity-curve")
    public ResponseEntity<EquityCurveResponse> getEquityCurve(
            @PathVariable Long accountId,
            @AuthenticationPrincipal Jwt jwt
            ){
        Long userId = Long.valueOf(jwt.getSubject());
        return ResponseEntity.ok(statsService.getEquityCurve(userId,accountId));


    }

    @GetMapping("/breakdown")
    public ResponseEntity<List<BreakdownEntry>> getBreakdown(
            @PathVariable Long accountId,
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam BreakdownBy by,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
    ) {
        Long userId = Long.valueOf(jwt.getSubject());
        return ResponseEntity.ok(statsService.getBreakdown(userId, accountId, by, from, to));
    }
}
