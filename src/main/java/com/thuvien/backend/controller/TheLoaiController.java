package com.thuvien.backend.controller;

import com.thuvien.backend.dto.request.TheLoaiRequest;
import com.thuvien.backend.dto.response.TheLoaiResponse;
import com.thuvien.backend.service.TheLoaiService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/the-loai")
@RequiredArgsConstructor
public class TheLoaiController {

    private final TheLoaiService theLoaiService;

    @GetMapping
    public ResponseEntity<List<TheLoaiResponse>> findAll() {
        return ResponseEntity.ok(theLoaiService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<TheLoaiResponse> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(theLoaiService.findById(id));
    }

    @GetMapping("/code/{code}")
    public ResponseEntity<TheLoaiResponse> findByCode(@PathVariable String code) {
        return ResponseEntity.ok(theLoaiService.findByCode(code));
    }

    @PostMapping
    public ResponseEntity<TheLoaiResponse> create(@Valid @RequestBody TheLoaiRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(theLoaiService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TheLoaiResponse> update(@PathVariable UUID id, @Valid @RequestBody TheLoaiRequest request) {
        return ResponseEntity.ok(theLoaiService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        theLoaiService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
