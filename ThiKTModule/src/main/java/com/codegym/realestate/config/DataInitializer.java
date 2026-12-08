package com.codegym.realestate.config;

import com.codegym.realestate.entity.GiaoDich;
import com.codegym.realestate.entity.KhachHang;
import com.codegym.realestate.repository.GiaoDichRepository;
import com.codegym.realestate.repository.KhachHangRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private final KhachHangRepository khachHangRepository;
    private final GiaoDichRepository giaoDichRepository;

    public DataInitializer(KhachHangRepository khachHangRepository,
                           GiaoDichRepository giaoDichRepository) {
        this.khachHangRepository = khachHangRepository;
        this.giaoDichRepository = giaoDichRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (khachHangRepository.count() > 0) {
            return;
        }

        List<KhachHang> khachHangList = khachHangRepository.saveAll(List.of(
                new KhachHang("Nguyễn Vân Anh", "0905973155", "nguyenvananh@gmail.com"),
                new KhachHang("Nguyễn Văn Bình", "0912345678", "nguyenvanbinh@gmail.com"),
                new KhachHang("Vũ Văn Chiến", "0987654321", "vuvanchien@gmail.com"),
                new KhachHang("Trần Thị Dung", "0935112233", "tranthidung@gmail.com"),
                new KhachHang("Lê Minh Yến", "0978445566", "leminhyen@gmail.com")
        ));

        if (giaoDichRepository.count() == 0) {
            LocalDate baseDate = LocalDate.now().plusDays(10);
            giaoDichRepository.saveAll(List.of(
                    new GiaoDich("MGD-0001", khachHangList.get(0), baseDate,
                            "Nhà và đất", new BigDecimal("2000000"), 100.0),
                    new GiaoDich("MGD-0002", khachHangList.get(1), baseDate.plusDays(5),
                            "Đất", new BigDecimal("3000000"), 200.0),
                    new GiaoDich("MGD-0003", khachHangList.get(2), baseDate.plusDays(10),
                            "Nhà và đất", new BigDecimal("5000000"), 100.0),
                    new GiaoDich("MGD-0004", khachHangList.get(3), baseDate.plusDays(15),
                            "Đất", new BigDecimal("1500000"), 150.0)
            ));
        }
    }
}
