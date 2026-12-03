package com.salman.fhirportal.controller;
import com.salman.fhirportal.dto.AuthDtos.*; import com.salman.fhirportal.service.AuthService; import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/auth") public class AuthController {
 private final AuthService svc; public AuthController(AuthService s){svc=s;}
 @PostMapping("/register") AuthResponse register(@Valid @RequestBody RegisterRequest r){ return svc.register(r); }
 @PostMapping("/login") AuthResponse login(@Valid @RequestBody LoginRequest r){ return svc.login(r); }
}
