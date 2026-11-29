package com.thuvien.backend.controller;

import com.thuvien.backend.dto.request.NhaXuatBanRequest;
import com.thuvien.backend.dto.response.NhaXuatBanResponse;
import com.thuvien.backend.service.NhaXuatBanService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/nha-xuat-ban")
@RequiredArgsConstructor
public class NhaXuatBanController {

    private final NhaXuatBanService nhaXuatBanService;

    @GetMapping
    public ResponseEntity<List<NhaXuatBanResponse>> findAll(@RequestParam(required = false) String keyword) {
        return ResponseEntity.ok(nhaXuatBanService.findAll(keyword));
    }

    @GetMapping("/{id}")
    public ResponseEntity<NhaXuatBanResponse> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(nhaXuatBanService.findById(id));
    }

    @GetMapping("/code/{code}")
    public ResponseEntity<NhaXuatBanResponse> findByCode(@PathVariable String code) {
        return ResponseEntity.ok(nhaXuatBanService.findByCode(code));
    }

    @PostMapping
    public ResponseEntity<NhaXuatBanResponse> create(@Valid @RequestBody NhaXuatBanRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(nhaXuatBanService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<NhaXuatBanResponse> update(@PathVariable UUID id, @Valid @RequestBody NhaXuatBanRequest request) {
        return ResponseEntity.ok(nhaXuatBanService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        nhaXuatBanService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
