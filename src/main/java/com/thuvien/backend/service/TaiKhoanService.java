package com.thuvien.backend.service;

import com.thuvien.backend.dto.request.LoginRequest;
import com.thuvien.backend.dto.request.TaiKhoanRequest;
import com.thuvien.backend.dto.response.LoginResponse;
import com.thuvien.backend.dto.response.TaiKhoanResponse;

import java.util.List;
import java.util.UUID;

public interface TaiKhoanService {
    List<TaiKhoanResponse> findAll();
    TaiKhoanResponse findById(UUID id);
    TaiKhoanResponse findByCode(String code);
    TaiKhoanResponse create(TaiKhoanRequest request);
    TaiKhoanResponse update(UUID id, TaiKhoanRequest request);
    TaiKhoanResponse updateTrangThai(UUID id, Boolean trangThai);
    void delete(UUID id);
    LoginResponse login(LoginRequest request);
}
