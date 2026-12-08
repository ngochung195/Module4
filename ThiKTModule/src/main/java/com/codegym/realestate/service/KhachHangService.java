package com.codegym.realestate.service;

import com.codegym.realestate.entity.KhachHang;

import java.util.List;
import java.util.Optional;

public interface KhachHangService {

    List<KhachHang> findAll();

    Optional<KhachHang> findById(Long maKhachHang);

    boolean existsById(Long maKhachHang);
}
