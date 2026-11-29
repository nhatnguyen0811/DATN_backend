package com.thuvien.backend.controller;

import com.thuvien.backend.dto.request.LoginRequest;
import com.thuvien.backend.dto.response.LoginResponse;
import com.thuvien.backend.service.TaiKhoanService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final TaiKhoanService taiKhoanService;

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(taiKhoanService.login(request));
    }
}
