package com.thuvien.backend.controller;

import com.thuvien.backend.dto.request.BanDocRequest;
import com.thuvien.backend.dto.response.BanDocResponse;
import com.thuvien.backend.service.BanDocService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/ban-doc")
@RequiredArgsConstructor
public class BanDocController {

    private final BanDocService banDocService;

    @GetMapping
    public ResponseEntity<List<BanDocResponse>> findAll(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String trangThai) {
        return ResponseEntity.ok(banDocService.findAll(keyword, trangThai));
    }

    @GetMapping("/{id}")
    public ResponseEntity<BanDocResponse> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(banDocService.findById(id));
    }

    @GetMapping("/code/{code}")
    public ResponseEntity<BanDocResponse> findByCode(@PathVariable String code) {
        return ResponseEntity.ok(banDocService.findByCode(code));
    }

    @PostMapping
    public ResponseEntity<BanDocResponse> create(@Valid @RequestBody BanDocRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(banDocService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<BanDocResponse> update(@PathVariable UUID id, @Valid @RequestBody BanDocRequest request) {
        return ResponseEntity.ok(banDocService.update(id, request));
    }

    @PatchMapping("/{id}/trang-thai")
    public ResponseEntity<BanDocResponse> updateTrangThai(@PathVariable UUID id, @RequestParam String trangThai) {
        return ResponseEntity.ok(banDocService.updateTrangThai(id, trangThai));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        banDocService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
