package com.thuvien.backend.repository;

import com.thuvien.backend.dto.response.LichSuMuonTraResponse;
import com.thuvien.backend.dto.response.SachDangMuonResponse;
import com.thuvien.backend.dto.response.ThongKeSachResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.sql.Date;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class ThongKeRepository {

    private final JdbcTemplate jdbcTemplate;

    public List<ThongKeSachResponse> getThongKeSach() {
        String sql = "SELECT SachId, MaSach, TenSach, TenTheLoai, TongSoBanSao, SoLuongSanSang, SoLuongDangMuon " +
                     "FROM dbo.vw_ThongKeSach ORDER BY TenSach";
        return jdbcTemplate.query(sql, (rs, rowNum) -> ThongKeSachResponse.builder()
                .sachId(toUuid(rs.getString("SachId")))
                .maSach(rs.getString("MaSach"))
                .tenSach(rs.getString("TenSach"))
                .tenTheLoai(rs.getString("TenTheLoai"))
                .tongSoBanSao(rs.getInt("TongSoBanSao"))
                .soLuongSanSang(rs.getInt("SoLuongSanSang"))
                .soLuongDangMuon(rs.getInt("SoLuongDangMuon"))
                .build());
    }

    public List<SachDangMuonResponse> getSachDangMuon() {
        return querySachDangMuon("SELECT * FROM dbo.vw_SachDangMuon ORDER BY HanTra");
    }

    public List<SachDangMuonResponse> getSachQuaHan() {
        return querySachDangMuon("SELECT * FROM dbo.vw_SachQuaHan ORDER BY HanTra");
    }

    public List<LichSuMuonTraResponse> getLichSuMuonTra() {
        String sql = "SELECT PhieuMuonId, MaPhieu, TenBanDoc, NhanVienLap, TenSach, MaBanSao, MaVach, " +
                     "NgayMuon, HanTra, NgayTraThucTe, TrangThaiTra " +
                     "FROM dbo.vw_LichSuMuonTra ORDER BY NgayMuon DESC, MaPhieu DESC";
        return jdbcTemplate.query(sql, (rs, rowNum) -> LichSuMuonTraResponse.builder()
                .phieuMuonId(toUuid(rs.getString("PhieuMuonId")))
                .maPhieu(rs.getString("MaPhieu"))
                .tenBanDoc(rs.getString("TenBanDoc"))
                .nhanVienLap(rs.getString("NhanVienLap"))
                .tenSach(rs.getString("TenSach"))
                .maBanSao(rs.getString("MaBanSao"))
                .maVach(rs.getString("MaVach"))
                .ngayMuon(toLocalDate(rs.getDate("NgayMuon")))
                .hanTra(toLocalDate(rs.getDate("HanTra")))
                .ngayTraThucTe(toLocalDate(rs.getDate("NgayTraThucTe")))
                .trangThaiTra(rs.getString("TrangThaiTra"))
                .build());
    }

    public BigDecimal getTongTienPhatChuaThanhToan() {
        String sql = "SELECT COALESCE(SUM(SoTien), 0) FROM dbo.PHIEU_PHAT WHERE TrangThai = N'Chưa thanh toán'";
        BigDecimal total = jdbcTemplate.queryForObject(sql, BigDecimal.class);
        return total != null ? total : BigDecimal.ZERO;
    }

    public UUID callSpLapPhieuMuon(UUID banDocId, UUID nhanVienId, Integer soNgayMuon, String danhSachBanSaoId, String maPhieu) {
        String result = jdbcTemplate.queryForObject(
                "EXEC dbo.sp_LapPhieuMuon @BanDocId = ?, @NhanVienId = ?, @SoNgayMuon = ?, @DanhSachBanSaoId = ?, @MaPhieu = ?",
                String.class,
                banDocId.toString(), nhanVienId.toString(), soNgayMuon, danhSachBanSaoId, maPhieu
        );
        return toUuid(result);
    }

    public void callSpTraSach(UUID chiTietMuonId, UUID nhanVienId, String ghiChu, String maPhieuTra) {
        jdbcTemplate.update(
                "EXEC dbo.sp_TraSach @ChiTietMuonId = ?, @NhanVienId = ?, @GhiChu = ?, @MaPhieuTra = ?",
                chiTietMuonId.toString(), nhanVienId.toString(), ghiChu, maPhieuTra
        );
    }

    private List<SachDangMuonResponse> querySachDangMuon(String sql) {
        return jdbcTemplate.query(sql, (rs, rowNum) -> SachDangMuonResponse.builder()
                .phieuMuonId(toUuid(rs.getString("PhieuMuonId")))
                .maPhieu(rs.getString("MaPhieu"))
                .banDocId(toUuid(rs.getString("BanDocId")))
                .maBanDoc(rs.getString("MaBanDoc"))
                .hoTen(rs.getString("HoTen"))
                .sachId(toUuid(rs.getString("SachId")))
                .maSach(rs.getString("MaSach"))
                .tenSach(rs.getString("TenSach"))
                .banSaoSachId(toUuid(rs.getString("BanSaoSachId")))
                .maBanSao(rs.getString("MaBanSao"))
                .maVach(rs.getString("MaVach"))
                .ngayMuon(toLocalDate(rs.getDate("NgayMuon")))
                .hanTra(toLocalDate(rs.getDate("HanTra")))
                .tinhTrangMuon(rs.getString("TinhTrangMuon"))
                .build());
    }

    private UUID toUuid(String raw) {
        return raw != null && !raw.isBlank() ? UUID.fromString(raw) : null;
    }

    private LocalDate toLocalDate(Date sqlDate) {
        return sqlDate != null ? sqlDate.toLocalDate() : null;
    }
}
