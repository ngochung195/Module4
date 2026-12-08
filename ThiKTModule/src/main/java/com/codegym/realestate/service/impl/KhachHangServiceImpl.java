package com.codegym.realestate.service.impl;

import com.codegym.realestate.entity.KhachHang;
import com.codegym.realestate.repository.KhachHangRepository;
import com.codegym.realestate.service.KhachHangService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class KhachHangServiceImpl implements KhachHangService {

    private final KhachHangRepository khachHangRepository;

    public KhachHangServiceImpl(KhachHangRepository khachHangRepository) {
        this.khachHangRepository = khachHangRepository;
    }

    @Override
    public List<KhachHang> findAll() {
        return khachHangRepository.findAllByOrderByTenKhachHangAsc();
    }

    @Override
    public Optional<KhachHang> findById(Long maKhachHang) {
        if (maKhachHang == null) {
            return Optional.empty();
        }
        return khachHangRepository.findById(maKhachHang);
    }

    @Override
    public boolean existsById(Long maKhachHang) {
        return maKhachHang != null && khachHangRepository.existsById(maKhachHang);
    }
}
