package com.thuvien.backend.controller;

import com.thuvien.backend.dto.request.DatTruocRequest;
import com.thuvien.backend.dto.response.DatTruocResponse;
import com.thuvien.backend.service.DatTruocService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/dat-truoc")
@RequiredArgsConstructor
public class DatTruocController {

    private final DatTruocService datTruocService;

    @GetMapping
    public ResponseEntity<List<DatTruocResponse>> findAll(
            @RequestParam(required = false) UUID banDocId,
            @RequestParam(required = false) String trangThai) {
        return ResponseEntity.ok(datTruocService.findAll(banDocId, trangThai));
    }

    @GetMapping("/{id}")
    public ResponseEntity<DatTruocResponse> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(datTruocService.findById(id));
    }

    @GetMapping("/code/{code}")
    public ResponseEntity<DatTruocResponse> findByCode(@PathVariable String code) {
        return ResponseEntity.ok(datTruocService.findByCode(code));
    }

    @PostMapping
    public ResponseEntity<DatTruocResponse> create(@Valid @RequestBody DatTruocRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(datTruocService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<DatTruocResponse> update(@PathVariable UUID id, @Valid @RequestBody DatTruocRequest request) {
        return ResponseEntity.ok(datTruocService.update(id, request));
    }

    @PatchMapping("/{id}/trang-thai")
    public ResponseEntity<DatTruocResponse> updateTrangThai(@PathVariable UUID id, @RequestParam String trangThai) {
        return ResponseEntity.ok(datTruocService.updateTrangThai(id, trangThai));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        datTruocService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
