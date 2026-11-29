package com.thuvien.backend.service;

import com.thuvien.backend.dto.response.LichSuMuonTraResponse;
import com.thuvien.backend.dto.response.SachDangMuonResponse;
import com.thuvien.backend.dto.response.ThongKeSachResponse;

import java.math.BigDecimal;
import java.util.List;

public interface ThongKeService {
    List<ThongKeSachResponse> getThongKeSach();
    List<SachDangMuonResponse> getSachDangMuon();
    List<SachDangMuonResponse> getSachQuaHan();
    List<LichSuMuonTraResponse> getLichSuMuonTra();
    BigDecimal getTongTienPhatChuaThanhToan();
}
