package com.thuvien.backend.service.impl;

import com.thuvien.backend.dto.response.LichSuMuonTraResponse;
import com.thuvien.backend.dto.response.SachDangMuonResponse;
import com.thuvien.backend.dto.response.ThongKeSachResponse;
import com.thuvien.backend.repository.ThongKeRepository;
import com.thuvien.backend.service.ThongKeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ThongKeServiceImpl implements ThongKeService {

    private final ThongKeRepository thongKeRepository;

    @Override
    public List<ThongKeSachResponse> getThongKeSach() {
        return thongKeRepository.getThongKeSach();
    }

    @Override
    public List<SachDangMuonResponse> getSachDangMuon() {
        return thongKeRepository.getSachDangMuon();
    }

    @Override
    public List<SachDangMuonResponse> getSachQuaHan() {
        return thongKeRepository.getSachQuaHan();
    }

    @Override
    public List<LichSuMuonTraResponse> getLichSuMuonTra() {
        return thongKeRepository.getLichSuMuonTra();
    }

    @Override
    public BigDecimal getTongTienPhatChuaThanhToan() {
        return thongKeRepository.getTongTienPhatChuaThanhToan();
    }
}
