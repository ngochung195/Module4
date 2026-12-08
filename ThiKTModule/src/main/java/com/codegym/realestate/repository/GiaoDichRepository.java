package com.codegym.realestate.repository;

import com.codegym.realestate.entity.GiaoDich;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface GiaoDichRepository extends JpaRepository<GiaoDich, String> {

    @Query("SELECT g FROM GiaoDich g JOIN FETCH g.khachHang ORDER BY g.maGiaoDich ASC")
    List<GiaoDich> findAllWithKhachHang();

    @Query("SELECT g FROM GiaoDich g JOIN FETCH g.khachHang WHERE g.maGiaoDich = :maGiaoDich")
    Optional<GiaoDich> findByMaGiaoDichWithKhachHang(@Param("maGiaoDich") String maGiaoDich);

    boolean existsByMaGiaoDich(String maGiaoDich);

    @Query("SELECT g FROM GiaoDich g JOIN FETCH g.khachHang k " +
            "WHERE LOWER(k.tenKhachHang) LIKE LOWER(CONCAT('%', :tenKhachHang, '%')) " +
            "ORDER BY g.maGiaoDich ASC")
    List<GiaoDich> findByTenKhachHangContaining(@Param("tenKhachHang") String tenKhachHang);

    @Query("SELECT g FROM GiaoDich g JOIN FETCH g.khachHang " +
            "WHERE g.loaiDichVu = :loaiDichVu " +
            "ORDER BY g.maGiaoDich ASC")
    List<GiaoDich> findByLoaiDichVu(@Param("loaiDichVu") String loaiDichVu);

    @Query("SELECT g FROM GiaoDich g JOIN FETCH g.khachHang k " +
            "WHERE LOWER(k.tenKhachHang) LIKE LOWER(CONCAT('%', :tenKhachHang, '%')) " +
            "AND g.loaiDichVu = :loaiDichVu " +
            "ORDER BY g.maGiaoDich ASC")
    List<GiaoDich> findByTenKhachHangAndLoaiDichVu(@Param("tenKhachHang") String tenKhachHang,
                                                   @Param("loaiDichVu") String loaiDichVu);
}
