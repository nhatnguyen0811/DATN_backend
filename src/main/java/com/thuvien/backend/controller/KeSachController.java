package com.thuvien.backend.controller;

import com.thuvien.backend.dto.request.KeSachRequest;
import com.thuvien.backend.dto.response.KeSachResponse;
import com.thuvien.backend.service.KeSachService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/ke-sach")
@RequiredArgsConstructor
public class KeSachController {

    private final KeSachService keSachService;

    @GetMapping
    public ResponseEntity<List<KeSachResponse>> findAll() {
        return ResponseEntity.ok(keSachService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<KeSachResponse> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(keSachService.findById(id));
    }

    @GetMapping("/code/{code}")
    public ResponseEntity<KeSachResponse> findByCode(@PathVariable String code) {
        return ResponseEntity.ok(keSachService.findByCode(code));
    }

    @PostMapping
    public ResponseEntity<KeSachResponse> create(@Valid @RequestBody KeSachRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(keSachService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<KeSachResponse> update(@PathVariable UUID id, @Valid @RequestBody KeSachRequest request) {
        return ResponseEntity.ok(keSachService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        keSachService.delete(id);
        return ResponseEntity.noContent().build();
    }
}

