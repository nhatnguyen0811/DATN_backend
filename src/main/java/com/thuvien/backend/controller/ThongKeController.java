package com.thuvien.backend.controller;

import com.thuvien.backend.dto.response.LichSuMuonTraResponse;
import com.thuvien.backend.dto.response.SachDangMuonResponse;
import com.thuvien.backend.dto.response.ThongKeSachResponse;
import com.thuvien.backend.service.ThongKeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/thong-ke")
@RequiredArgsConstructor
public class ThongKeController {

    private final ThongKeService thongKeService;

    @GetMapping("/sach")
    public ResponseEntity<List<ThongKeSachResponse>> getThongKeSach() {
        return ResponseEntity.ok(thongKeService.getThongKeSach());
    }

    @GetMapping("/dang-muon")
    public ResponseEntity<List<SachDangMuonResponse>> getSachDangMuon() {
        return ResponseEntity.ok(thongKeService.getSachDangMuon());
    }

    @GetMapping("/qua-han")
    public ResponseEntity<List<SachDangMuonResponse>> getSachQuaHan() {
        return ResponseEntity.ok(thongKeService.getSachQuaHan());
    }

    @GetMapping("/lich-su")
    public ResponseEntity<List<LichSuMuonTraResponse>> getLichSuMuonTra() {
        return ResponseEntity.ok(thongKeService.getLichSuMuonTra());
    }

    @GetMapping("/tien-phat")
    public ResponseEntity<Map<String, BigDecimal>> getTongTienPhatChuaThanhToan() {
        return ResponseEntity.ok(Map.of("tongTienPhatChuaThanhToan", thongKeService.getTongTienPhatChuaThanhToan()));
    }
}
