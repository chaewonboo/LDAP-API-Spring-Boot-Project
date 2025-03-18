package com.dsmentoring.ldapapi.controller;

import com.dsmentoring.ldapapi.dto.auth.LoginRequest;
import com.dsmentoring.ldapapi.service.auth.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/ldap/auth")
public class AuthController {
    private final AuthService authService;

    @Autowired
    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        String token = authService.authenticate(request.getBindDn(), request.getPassword());

        if (token != null) {
            return ResponseEntity.ok(token); // ✅ JWT 반환
        } else {
            return ResponseEntity.status(401).body("로그인 실패: 비밀번호가 올바르지 않습니다.");
        }
    }
}
