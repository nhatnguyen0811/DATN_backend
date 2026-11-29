package com.thuvien.backend.controller;

import com.thuvien.backend.dto.request.NhaCungCapRequest;
import com.thuvien.backend.dto.response.NhaCungCapResponse;
import com.thuvien.backend.service.NhaCungCapService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/nha-cung-cap")
@RequiredArgsConstructor
public class NhaCungCapController {

    private final NhaCungCapService nhaCungCapService;

    @GetMapping
    public ResponseEntity<List<NhaCungCapResponse>> findAll(@RequestParam(required = false) String keyword) {
        return ResponseEntity.ok(nhaCungCapService.findAll(keyword));
    }

    @GetMapping("/{id}")
    public ResponseEntity<NhaCungCapResponse> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(nhaCungCapService.findById(id));
    }

    @GetMapping("/code/{code}")
    public ResponseEntity<NhaCungCapResponse> findByCode(@PathVariable String code) {
        return ResponseEntity.ok(nhaCungCapService.findByCode(code));
    }

    @PostMapping
    public ResponseEntity<NhaCungCapResponse> create(@Valid @RequestBody NhaCungCapRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(nhaCungCapService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<NhaCungCapResponse> update(@PathVariable UUID id, @Valid @RequestBody NhaCungCapRequest request) {
        return ResponseEntity.ok(nhaCungCapService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        nhaCungCapService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
