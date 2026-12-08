package com.codegym.realestate.service.impl;

import com.codegym.realestate.dto.GiaoDichCreateDto;
import com.codegym.realestate.entity.GiaoDich;
import com.codegym.realestate.entity.KhachHang;
import com.codegym.realestate.repository.GiaoDichRepository;
import com.codegym.realestate.repository.KhachHangRepository;
import com.codegym.realestate.service.GiaoDichService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Pattern;

@Service
@Transactional(readOnly = true)
public class GiaoDichServiceImpl implements GiaoDichService {

    private static final Pattern MA_GIAO_DICH_PATTERN = Pattern.compile("^MGD-[0-9]{4}$");
    private static final Set<String> VALID_LOAI_DICH_VU = Set.of("Đất", "Nhà và đất", "Nhà đất");
    private static final BigDecimal MIN_DON_GIA = new BigDecimal("500000");
    private static final double MIN_DIEN_TICH = 20.0;

    private final GiaoDichRepository giaoDichRepository;
    private final KhachHangRepository khachHangRepository;

    public GiaoDichServiceImpl(GiaoDichRepository giaoDichRepository,
                               KhachHangRepository khachHangRepository) {
        this.giaoDichRepository = giaoDichRepository;
        this.khachHangRepository = khachHangRepository;
    }

    @Override
    public List<GiaoDich> findAll() {
        return giaoDichRepository.findAllWithKhachHang();
    }

    @Override
    public List<GiaoDich> search(String tenKhachHang, String loaiDichVu) {
        String cleanTen = tenKhachHang != null ? tenKhachHang.trim() : "";
        String cleanLoai = loaiDichVu != null ? loaiDichVu.trim() : "";

        boolean hasTen = !cleanTen.isEmpty();
        boolean hasLoai = !cleanLoai.isEmpty();

        if (hasTen && hasLoai) {
            return giaoDichRepository.findByTenKhachHangAndLoaiDichVu(cleanTen, cleanLoai);
        }
        if (hasTen) {
            return giaoDichRepository.findByTenKhachHangContaining(cleanTen);
        }
        if (hasLoai) {
            return giaoDichRepository.findByLoaiDichVu(cleanLoai);
        }
        return giaoDichRepository.findAllWithKhachHang();
    }

    @Override
    public Optional<GiaoDich> findById(String maGiaoDich) {
        if (maGiaoDich == null || maGiaoDich.isBlank()) {
            return Optional.empty();
        }
        return giaoDichRepository.findByMaGiaoDichWithKhachHang(maGiaoDich.trim());
    }

    @Override
    public boolean existsByMaGiaoDich(String maGiaoDich) {
        return maGiaoDich != null && giaoDichRepository.existsByMaGiaoDich(maGiaoDich.trim());
    }

    @Override
    @Transactional
    public GiaoDich create(GiaoDichCreateDto dto) {
        validateBusinessRules(dto);

        KhachHang khachHang = khachHangRepository.findById(dto.getMaKhachHang())
                .orElseThrow(() -> new IllegalArgumentException("Khách hàng không tồn tại"));

        GiaoDich giaoDich = new GiaoDich();
        giaoDich.setMaGiaoDich(dto.getMaGiaoDich().trim());
        giaoDich.setKhachHang(khachHang);
        String loaiDichVu = dto.getLoaiDichVu().trim();
        if ("Nhà đất".equals(loaiDichVu)) {
            loaiDichVu = "Nhà và đất";
        }
        giaoDich.setLoaiDichVu(loaiDichVu);
        giaoDich.setNgayGiaoDich(dto.getNgayGiaoDich());
        giaoDich.setDonGia(dto.getDonGia());
        giaoDich.setDienTich(dto.getDienTich());

        return giaoDichRepository.save(giaoDich);
    }

    @Override
    @Transactional
    public boolean deleteById(String maGiaoDich) {
        if (maGiaoDich == null || maGiaoDich.isBlank()) {
            return false;
        }
        String trimmedId = maGiaoDich.trim();
        if (!giaoDichRepository.existsByMaGiaoDich(trimmedId)) {
            return false;
        }
        giaoDichRepository.deleteById(trimmedId);
        return true;
    }

    private void validateBusinessRules(GiaoDichCreateDto dto) {
        if (dto == null) {
            throw new IllegalArgumentException("Dữ liệu giao dịch không hợp lệ");
        }
        if (dto.getMaGiaoDich() == null || dto.getMaGiaoDich().isBlank()) {
            throw new IllegalArgumentException("Mã giao dịch không được để trống");
        }
        String maGiaoDich = dto.getMaGiaoDich().trim();
        if (!MA_GIAO_DICH_PATTERN.matcher(maGiaoDich).matches()) {
            throw new IllegalArgumentException("Mã giao dịch phải đúng định dạng MGD-XXXX");
        }
        if (giaoDichRepository.existsByMaGiaoDich(maGiaoDich)) {
            throw new IllegalArgumentException("Mã giao dịch đã tồn tại");
        }
        if (dto.getMaKhachHang() == null) {
            throw new IllegalArgumentException("Vui lòng chọn khách hàng");
        }
        if (dto.getLoaiDichVu() == null || !VALID_LOAI_DICH_VU.contains(dto.getLoaiDichVu().trim())) {
            throw new IllegalArgumentException("Loại dịch vụ chỉ chấp nhận Đất hoặc Nhà và đất");
        }
        if (dto.getNgayGiaoDich() == null || !dto.getNgayGiaoDich().isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Ngày giao dịch phải lớn hơn ngày hiện tại");
        }
        if (dto.getDonGia() == null || dto.getDonGia().compareTo(MIN_DON_GIA) <= 0) {
            throw new IllegalArgumentException("Đơn giá phải lớn hơn 500.000 VND");
        }
        if (dto.getDienTich() == null || dto.getDienTich() <= MIN_DIEN_TICH) {
            throw new IllegalArgumentException("Diện tích phải lớn hơn 20 m²");
        }
    }
}
