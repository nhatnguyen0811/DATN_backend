package com.thuvien.backend.controller;

import com.thuvien.backend.dto.request.TacGiaRequest;
import com.thuvien.backend.dto.response.TacGiaResponse;
import com.thuvien.backend.service.TacGiaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/tac-gia")
@RequiredArgsConstructor
public class TacGiaController {

    private final TacGiaService tacGiaService;

    @GetMapping
    public ResponseEntity<List<TacGiaResponse>> findAll(@RequestParam(required = false) String keyword) {
        return ResponseEntity.ok(tacGiaService.findAll(keyword));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TacGiaResponse> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(tacGiaService.findById(id));
    }

    @GetMapping("/code/{code}")
    public ResponseEntity<TacGiaResponse> findByCode(@PathVariable String code) {
        return ResponseEntity.ok(tacGiaService.findByCode(code));
    }

    @PostMapping
    public ResponseEntity<TacGiaResponse> create(@Valid @RequestBody TacGiaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(tacGiaService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TacGiaResponse> update(@PathVariable UUID id, @Valid @RequestBody TacGiaRequest request) {
        return ResponseEntity.ok(tacGiaService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        tacGiaService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
