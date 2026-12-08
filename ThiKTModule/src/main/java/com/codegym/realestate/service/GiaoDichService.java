package com.codegym.realestate.service;

import com.codegym.realestate.dto.GiaoDichCreateDto;
import com.codegym.realestate.entity.GiaoDich;

import java.util.List;
import java.util.Optional;

public interface GiaoDichService {

    List<GiaoDich> findAll();

    List<GiaoDich> search(String tenKhachHang, String loaiDichVu);

    Optional<GiaoDich> findById(String maGiaoDich);

    boolean existsByMaGiaoDich(String maGiaoDich);

    GiaoDich create(GiaoDichCreateDto dto);

    boolean deleteById(String maGiaoDich);
}
