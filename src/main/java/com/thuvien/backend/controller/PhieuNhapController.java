package com.thuvien.backend.controller;

import com.thuvien.backend.dto.request.PhieuNhapRequest;
import com.thuvien.backend.dto.request.XepKePhieuNhapRequest;
import com.thuvien.backend.dto.response.PhieuNhapResponse;
import com.thuvien.backend.service.PhieuNhapService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/phieu-nhap")
@RequiredArgsConstructor
public class PhieuNhapController {

    private final PhieuNhapService phieuNhapService;

    @GetMapping
    public ResponseEntity<List<PhieuNhapResponse>> findAll(@RequestParam(required = false) UUID nhaCungCapId) {
        return ResponseEntity.ok(phieuNhapService.findAll(nhaCungCapId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PhieuNhapResponse> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(phieuNhapService.findById(id));
    }

    @GetMapping("/code/{code}")
    public ResponseEntity<PhieuNhapResponse> findByCode(@PathVariable String code) {
        return ResponseEntity.ok(phieuNhapService.findByCode(code));
    }

    @PostMapping
    public ResponseEntity<PhieuNhapResponse> create(@Valid @RequestBody PhieuNhapRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(phieuNhapService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PhieuNhapResponse> update(@PathVariable UUID id, @Valid @RequestBody PhieuNhapRequest request) {
        return ResponseEntity.ok(phieuNhapService.update(id, request));
    }

    @PutMapping("/{id}/xep-ke")
    public ResponseEntity<PhieuNhapResponse> xepKe(@PathVariable UUID id, @Valid @RequestBody XepKePhieuNhapRequest request) {
        return ResponseEntity.ok(phieuNhapService.xepKe(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        phieuNhapService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
