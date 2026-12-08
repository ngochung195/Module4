package com.codegym.realestate.controller;

import com.codegym.realestate.dto.GiaoDichCreateDto;
import com.codegym.realestate.entity.GiaoDich;
import com.codegym.realestate.service.GiaoDichService;
import com.codegym.realestate.service.KhachHangService;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Optional;

@Controller
public class GiaoDichController {

    private static final List<String> LOAI_DICH_VU_LIST = List.of("Đất", "Nhà và đất");

    private final GiaoDichService giaoDichService;
    private final KhachHangService khachHangService;

    public GiaoDichController(GiaoDichService giaoDichService,
                              KhachHangService khachHangService) {
        this.giaoDichService = giaoDichService;
        this.khachHangService = khachHangService;
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/giao-dich";
    }

    @GetMapping("/giao-dich")
    public String list(@RequestParam(name = "tenKhachHang", required = false) String tenKhachHang,
                       @RequestParam(name = "loaiDichVu", required = false) String loaiDichVu,
                       Model model) {
        String cleanTen = tenKhachHang != null ? tenKhachHang.trim() : "";
        String cleanLoai = loaiDichVu != null ? loaiDichVu.trim() : "";
        boolean isSearching = !cleanTen.isEmpty() || !cleanLoai.isEmpty();

        List<GiaoDich> danhSachGiaoDich = giaoDichService.search(cleanTen, cleanLoai);
        model.addAttribute("danhSachGiaoDich", danhSachGiaoDich);
        model.addAttribute("loaiDichVuList", LOAI_DICH_VU_LIST);
        model.addAttribute("tenKhachHang", cleanTen);
        model.addAttribute("loaiDichVu", cleanLoai);
        model.addAttribute("isSearching", isSearching);
        return "giao-dich/list";
    }

    @GetMapping("/giao-dich/them-moi")
    public String showCreateForm(Model model) {
        model.addAttribute("giaoDichDto", new GiaoDichCreateDto());
        model.addAttribute("danhSachKhachHang", khachHangService.findAll());
        model.addAttribute("loaiDichVuList", LOAI_DICH_VU_LIST);
        return "giao-dich/create";
    }

    @PostMapping("/giao-dich/them-moi")
    public String create(@Valid @ModelAttribute("giaoDichDto") GiaoDichCreateDto giaoDichDto,
                         BindingResult bindingResult,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (giaoDichDto.getMaGiaoDich() != null
                && !giaoDichDto.getMaGiaoDich().isBlank()
                && !bindingResult.hasFieldErrors("maGiaoDich")
                && giaoDichService.existsByMaGiaoDich(giaoDichDto.getMaGiaoDich())) {
            bindingResult.rejectValue("maGiaoDich", "duplicate", "Mã giao dịch đã tồn tại.");
        }

        if (giaoDichDto.getMaKhachHang() != null
                && !bindingResult.hasFieldErrors("maKhachHang")
                && !khachHangService.existsById(giaoDichDto.getMaKhachHang())) {
            bindingResult.rejectValue("maKhachHang", "notFound", "Khách hàng được chọn không tồn tại.");
        }

        if (bindingResult.hasErrors()) {
            model.addAttribute("danhSachKhachHang", khachHangService.findAll());
            model.addAttribute("loaiDichVuList", LOAI_DICH_VU_LIST);
            return "giao-dich/create";
        }

        try {
            giaoDichService.create(giaoDichDto);
            redirectAttributes.addFlashAttribute("successMessage", "Thêm mới giao dịch thành công.");
            return "redirect:/giao-dich";
        } catch (DataIntegrityViolationException ex) {
            bindingResult.rejectValue("maGiaoDich", "duplicate", "Mã giao dịch đã tồn tại.");
            model.addAttribute("danhSachKhachHang", khachHangService.findAll());
            model.addAttribute("loaiDichVuList", LOAI_DICH_VU_LIST);
            return "giao-dich/create";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("danhSachKhachHang", khachHangService.findAll());
            model.addAttribute("loaiDichVuList", LOAI_DICH_VU_LIST);
            return "giao-dich/create";
        }
    }

    @GetMapping("/giao-dich/{maGiaoDich}")
    public String detail(@PathVariable("maGiaoDich") String maGiaoDich,
                         Model model) {
        Optional<GiaoDich> optionalGiaoDich = giaoDichService.findById(maGiaoDich);
        if (optionalGiaoDich.isEmpty()) {
            model.addAttribute("notFoundMessage", "Không tìm thấy giao dịch.");
            return "giao-dich/detail";
        }
        model.addAttribute("giaoDich", optionalGiaoDich.get());
        return "giao-dich/detail";
    }

    @PostMapping("/giao-dich/{maGiaoDich}/xoa")
    public String delete(@PathVariable("maGiaoDich") String maGiaoDich,
                         RedirectAttributes redirectAttributes) {
        boolean deleted = giaoDichService.deleteById(maGiaoDich);
        if (deleted) {
            redirectAttributes.addFlashAttribute("successMessage", "Xóa giao dịch thành công.");
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "Không tìm thấy giao dịch.");
        }
        return "redirect:/giao-dich";
    }
}
