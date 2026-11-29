package com.thuvien.backend.controller;

import com.thuvien.backend.dto.request.TaiKhoanRequest;
import com.thuvien.backend.dto.response.TaiKhoanResponse;
import com.thuvien.backend.service.TaiKhoanService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/tai-khoan")
@RequiredArgsConstructor
public class TaiKhoanController {

    private final TaiKhoanService taiKhoanService;

    @GetMapping
    public ResponseEntity<List<TaiKhoanResponse>> findAll() {
        return ResponseEntity.ok(taiKhoanService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<TaiKhoanResponse> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(taiKhoanService.findById(id));
    }

    @GetMapping("/code/{code}")
    public ResponseEntity<TaiKhoanResponse> findByCode(@PathVariable String code) {
        return ResponseEntity.ok(taiKhoanService.findByCode(code));
    }

    @PostMapping
    public ResponseEntity<TaiKhoanResponse> create(@Valid @RequestBody TaiKhoanRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(taiKhoanService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TaiKhoanResponse> update(@PathVariable UUID id, @Valid @RequestBody TaiKhoanRequest request) {
        return ResponseEntity.ok(taiKhoanService.update(id, request));
    }

    @PatchMapping("/{id}/trang-thai")
    public ResponseEntity<TaiKhoanResponse> updateTrangThai(@PathVariable UUID id, @RequestParam Boolean trangThai) {
        return ResponseEntity.ok(taiKhoanService.updateTrangThai(id, trangThai));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        taiKhoanService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
