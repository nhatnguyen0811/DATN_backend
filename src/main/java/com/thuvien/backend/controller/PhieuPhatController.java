package com.thuvien.backend.controller;

import com.thuvien.backend.dto.request.PhieuPhatRequest;
import com.thuvien.backend.dto.response.PhieuPhatResponse;
import com.thuvien.backend.service.PhieuPhatService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/phieu-phat")
@RequiredArgsConstructor
public class PhieuPhatController {

    private final PhieuPhatService phieuPhatService;

    @GetMapping
    public ResponseEntity<List<PhieuPhatResponse>> findAll(@RequestParam(required = false) String trangThai) {
        return ResponseEntity.ok(phieuPhatService.findAll(trangThai));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PhieuPhatResponse> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(phieuPhatService.findById(id));
    }

    @GetMapping("/code/{code}")
    public ResponseEntity<PhieuPhatResponse> findByCode(@PathVariable String code) {
        return ResponseEntity.ok(phieuPhatService.findByCode(code));
    }

    @PostMapping
    public ResponseEntity<PhieuPhatResponse> create(@Valid @RequestBody PhieuPhatRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(phieuPhatService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PhieuPhatResponse> update(@PathVariable UUID id, @Valid @RequestBody PhieuPhatRequest request) {
        return ResponseEntity.ok(phieuPhatService.update(id, request));
    }

    @PatchMapping("/{id}/thanh-toan")
    public ResponseEntity<PhieuPhatResponse> thanhToan(@PathVariable UUID id) {
        return ResponseEntity.ok(phieuPhatService.thanhToan(id));
    }

    @PatchMapping("/{id}/mien")
    public ResponseEntity<PhieuPhatResponse> mienPhat(@PathVariable UUID id) {
        return ResponseEntity.ok(phieuPhatService.mienPhat(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        phieuPhatService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
