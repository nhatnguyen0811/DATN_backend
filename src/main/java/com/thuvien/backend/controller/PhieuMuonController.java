package com.thuvien.backend.controller;

import com.thuvien.backend.dto.request.LapPhieuMuonRequest;
import com.thuvien.backend.dto.request.UpdatePhieuMuonRequest;
import com.thuvien.backend.dto.response.PhieuMuonResponse;
import com.thuvien.backend.service.PhieuMuonService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/phieu-muon")
@RequiredArgsConstructor
public class PhieuMuonController {

    private final PhieuMuonService phieuMuonService;

    @GetMapping
    public ResponseEntity<List<PhieuMuonResponse>> findAll(
            @RequestParam(required = false) UUID banDocId,
            @RequestParam(required = false) String trangThai) {
        return ResponseEntity.ok(phieuMuonService.findAll(banDocId, trangThai));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PhieuMuonResponse> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(phieuMuonService.findById(id));
    }

    @GetMapping("/code/{code}")
    public ResponseEntity<PhieuMuonResponse> findByCode(@PathVariable String code) {
        return ResponseEntity.ok(phieuMuonService.findByCode(code));
    }

    @PostMapping("/lap-phieu")
    public ResponseEntity<PhieuMuonResponse> lapPhieuMuon(@Valid @RequestBody LapPhieuMuonRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(phieuMuonService.lapPhieuMuon(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PhieuMuonResponse> update(
            @PathVariable UUID id,
            @Valid @RequestBody UpdatePhieuMuonRequest request) {
        return ResponseEntity.ok(phieuMuonService.update(id, request));
    }

    @PatchMapping("/{id}/huy")
    public ResponseEntity<PhieuMuonResponse> huyPhieuMuon(@PathVariable UUID id) {
        return ResponseEntity.ok(phieuMuonService.huyPhieuMuon(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        phieuMuonService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
