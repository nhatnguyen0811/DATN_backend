package com.thuvien.backend.controller;

import com.thuvien.backend.dto.request.SachRequest;
import com.thuvien.backend.dto.response.SachResponse;
import com.thuvien.backend.service.SachService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/sach")
@RequiredArgsConstructor
public class SachController {

    private final SachService sachService;

    @GetMapping
    public ResponseEntity<List<SachResponse>> findAll(@RequestParam(required = false) UUID nhaCungCapId) {
        return ResponseEntity.ok(sachService.findAll(nhaCungCapId));
    }

    @GetMapping("/tim-kiem")
    public ResponseEntity<List<SachResponse>> search(@RequestParam(required = false) String tuKhoa) {
        return ResponseEntity.ok(sachService.search(tuKhoa));
    }

    @GetMapping("/{id}")
    public ResponseEntity<SachResponse> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(sachService.findById(id));
    }

    @GetMapping("/code/{code}")
    public ResponseEntity<SachResponse> findByCode(@PathVariable String code) {
        return ResponseEntity.ok(sachService.findByCode(code));
    }

    @PostMapping
    public ResponseEntity<SachResponse> create(@Valid @RequestBody SachRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(sachService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<SachResponse> update(@PathVariable UUID id, @Valid @RequestBody SachRequest request) {
        return ResponseEntity.ok(sachService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        sachService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
