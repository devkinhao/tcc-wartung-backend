package com.engenhariamaas.wartung.controllers;

import com.engenhariamaas.wartung.domain.dashboard.DashboardService;
import com.engenhariamaas.wartung.domain.dashboard.dto.DashboardResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    /**
     * Retorna todos os dados do dashboard em uma única chamada.
     *
     * <p>Response:
     * <pre>
     * {
     *   "inspectionStatus": {
     *     "expired": 3,
     *     "nearExpiration": 7,
     *     "onTrack": 42
     *   },
     *   "companyCounts": {
     *     "total": 40,
     *     "clients": 33,
     *     "nonClients": 7,
     *     "inactive": 5
     *   },
     *   "expirationsByMonth": [
     *     { "year": 2025, "month": 6, "count": 5 },
     *     ...
     *   ],
     *   "serviceRanking": [
     *     { "serviceName": "Auditoria ABVTEX", "count": 18 },
     *     ...
     *   ],
     *   "customersByCity": [
     *     { "city": "São Paulo", "count": 14 },
     *     ...
     *   ]
     * }
     * </pre>
     */
    @GetMapping
    public ResponseEntity<DashboardResponseDTO> getDashboard() {
        return ResponseEntity.ok(dashboardService.getDashboard());
    }
}
