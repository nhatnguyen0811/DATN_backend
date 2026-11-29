package com.thuvien.backend.controller;

import com.thuvien.backend.dto.request.BanSaoSachRequest;
import com.thuvien.backend.dto.response.BanSaoSachResponse;
import com.thuvien.backend.service.BanSaoSachService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/ban-sao-sach")
@RequiredArgsConstructor
public class BanSaoSachController {

    private final BanSaoSachService banSaoSachService;

    @GetMapping
    public ResponseEntity<List<BanSaoSachResponse>> findAll(
            @RequestParam(required = false) UUID sachId,
            @RequestParam(required = false) String tinhTrang) {
        return ResponseEntity.ok(banSaoSachService.findAll(sachId, tinhTrang));
    }

    @GetMapping("/{id}")
    public ResponseEntity<BanSaoSachResponse> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(banSaoSachService.findById(id));
    }

    @GetMapping("/code/{code}")
    public ResponseEntity<BanSaoSachResponse> findByCode(@PathVariable String code) {
        return ResponseEntity.ok(banSaoSachService.findByCode(code));
    }

    @GetMapping("/ma-vach/{maVach}")
    public ResponseEntity<BanSaoSachResponse> findByMaVach(@PathVariable String maVach) {
        return ResponseEntity.ok(banSaoSachService.findByMaVach(maVach));
    }

    @PostMapping
    public ResponseEntity<BanSaoSachResponse> create(@Valid @RequestBody BanSaoSachRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(banSaoSachService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<BanSaoSachResponse> update(@PathVariable UUID id, @Valid @RequestBody BanSaoSachRequest request) {
        return ResponseEntity.ok(banSaoSachService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        banSaoSachService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
