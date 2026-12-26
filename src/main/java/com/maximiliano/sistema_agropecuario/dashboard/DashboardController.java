package com.maximiliano.sistema_agropecuario.dashboard;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController @RequiredArgsConstructor
public class DashboardController {
    private final DashboardService dashboard;
    @GetMapping("/api/dashboard") public DashboardResponse obtener(Authentication auth) {
        return dashboard.obtener(auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMINISTRADOR")));
    }
}
