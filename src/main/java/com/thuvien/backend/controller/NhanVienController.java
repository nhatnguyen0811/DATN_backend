package com.thuvien.backend.controller;

import com.thuvien.backend.dto.request.NhanVienRequest;
import com.thuvien.backend.dto.response.NhanVienResponse;
import com.thuvien.backend.service.NhanVienService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/nhan-vien")
@RequiredArgsConstructor
public class NhanVienController {

    private final NhanVienService nhanVienService;

    @GetMapping
    public ResponseEntity<List<NhanVienResponse>> findAll(@RequestParam(required = false) String keyword) {
        return ResponseEntity.ok(nhanVienService.findAll(keyword));
    }

    @GetMapping("/{id}")
    public ResponseEntity<NhanVienResponse> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(nhanVienService.findById(id));
    }

    @GetMapping("/code/{code}")
    public ResponseEntity<NhanVienResponse> findByCode(@PathVariable String code) {
        return ResponseEntity.ok(nhanVienService.findByCode(code));
    }

    @PostMapping
    public ResponseEntity<NhanVienResponse> create(@Valid @RequestBody NhanVienRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(nhanVienService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<NhanVienResponse> update(@PathVariable UUID id, @Valid @RequestBody NhanVienRequest request) {
        return ResponseEntity.ok(nhanVienService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        nhanVienService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
