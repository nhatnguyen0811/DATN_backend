package com.thuvien.backend.controller;

import com.thuvien.backend.dto.request.TraSachRequest;
import com.thuvien.backend.dto.request.UpdatePhieuTraRequest;
import com.thuvien.backend.dto.response.PhieuTraResponse;
import com.thuvien.backend.service.PhieuTraService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/phieu-tra")
@RequiredArgsConstructor
public class PhieuTraController {

    private final PhieuTraService phieuTraService;

    @GetMapping
    public ResponseEntity<List<PhieuTraResponse>> findAll(@RequestParam(required = false) UUID phieuMuonId) {
        return ResponseEntity.ok(phieuTraService.findAll(phieuMuonId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PhieuTraResponse> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(phieuTraService.findById(id));
    }

    @GetMapping("/code/{code}")
    public ResponseEntity<PhieuTraResponse> findByCode(@PathVariable String code) {
        return ResponseEntity.ok(phieuTraService.findByCode(code));
    }

    @PostMapping("/tra-sach")
    public ResponseEntity<Map<String, String>> traSach(@Valid @RequestBody TraSachRequest request) {
        phieuTraService.traSach(request);
        return ResponseEntity.ok(Map.of("message", "Ghi nhận trả sách thành công."));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PhieuTraResponse> update(
            @PathVariable UUID id,
            @Valid @RequestBody UpdatePhieuTraRequest request) {
        return ResponseEntity.ok(phieuTraService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        phieuTraService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
