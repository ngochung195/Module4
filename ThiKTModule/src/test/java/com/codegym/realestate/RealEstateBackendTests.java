package com.codegym.realestate;

import com.codegym.realestate.entity.GiaoDich;
import com.codegym.realestate.entity.KhachHang;
import com.codegym.realestate.service.GiaoDichService;
import com.codegym.realestate.service.KhachHangService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest
@AutoConfigureMockMvc
class RealEstateBackendTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private KhachHangService khachHangService;

    @Autowired
    private GiaoDichService giaoDichService;

    @Test
    void seedDataAndSearchShouldWork() {
        List<KhachHang> khachHangList = khachHangService.findAll();
        assertThat(khachHangList).hasSizeGreaterThanOrEqualTo(5);

        List<GiaoDich> all = giaoDichService.findAll();
        assertThat(all).hasSizeGreaterThanOrEqualTo(4);

        List<GiaoDich> byName = giaoDichService.search("Nguyễn Vân Anh", null);
        assertThat(byName).isNotEmpty();
        assertThat(byName).allMatch(gd -> gd.getKhachHang().getTenKhachHang().contains("Nguyễn Vân Anh"));

        List<GiaoDich> byType = giaoDichService.search(null, "Đất");
        assertThat(byType).isNotEmpty();
        assertThat(byType).allMatch(gd -> "Đất".equals(gd.getLoaiDichVu()));

        List<GiaoDich> byBoth = giaoDichService.search("Nguyễn", "Nhà và đất");
        assertThat(byBoth).isNotEmpty();
        assertThat(byBoth).allMatch(gd ->
                gd.getKhachHang().getTenKhachHang().contains("Nguyễn")
                        && "Nhà và đất".equals(gd.getLoaiDichVu()));
    }

    @Test
    void endpointsAndValidationShouldWorkEndToEnd() throws Exception {
        // 1. Trang chủ redirect sang /giao-dich
        mockMvc.perform(get("/"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/giao-dich"));

        // 2. Danh sách & tìm kiếm
        mockMvc.perform(get("/giao-dich"))
                .andExpect(status().isOk())
                .andExpect(view().name("giao-dich/list"))
                .andExpect(model().attributeExists("danhSachGiaoDich"));

        mockMvc.perform(get("/giao-dich").param("tenKhachHang", "Nguyễn").param("loaiDichVu", "Đất"))
                .andExpect(status().isOk())
                .andExpect(view().name("giao-dich/list"));

        // 3. Form thêm mới
        mockMvc.perform(get("/giao-dich/them-moi"))
                .andExpect(status().isOk())
                .andExpect(view().name("giao-dich/create"))
                .andExpect(model().attributeExists("danhSachKhachHang"));

        // 4. Validation thất bại: sai định dạng, ngày hiện tại, đơn giá <= 500000, diện tích <= 20, loại sai
        mockMvc.perform(post("/giao-dich/them-moi")
                        .param("maGiaoDich", "SAI-01")
                        .param("maKhachHang", "999999")
                        .param("loaiDichVu", "Chung cư")
                        .param("ngayGiaoDich", LocalDate.now().toString())
                        .param("donGia", "500000")
                        .param("dienTich", "20"))
                .andExpect(status().isOk())
                .andExpect(view().name("giao-dich/create"))
                .andExpect(model().attributeHasFieldErrors(
                        "giaoDichDto",
                        "maGiaoDich", "maKhachHang", "loaiDichVu", "ngayGiaoDich", "donGia", "dienTich"));

        // 5. Validation trùng mã giao dịch
        Long validCustomerId = khachHangService.findAll().get(0).getMaKhachHang();
        mockMvc.perform(post("/giao-dich/them-moi")
                        .param("maGiaoDich", "MGD-0001")
                        .param("maKhachHang", String.valueOf(validCustomerId))
                        .param("loaiDichVu", "Đất")
                        .param("ngayGiaoDich", LocalDate.now().plusDays(5).toString())
                        .param("donGia", "1000000")
                        .param("dienTich", "50"))
                .andExpect(status().isOk())
                .andExpect(view().name("giao-dich/create"))
                .andExpect(model().attributeHasFieldErrors("giaoDichDto", "maGiaoDich"));

        // 6. Tạo mới hợp lệ -> Xem chi tiết -> Xóa
        mockMvc.perform(post("/giao-dich/them-moi")
                        .param("maGiaoDich", "MGD-9999")
                        .param("maKhachHang", String.valueOf(validCustomerId))
                        .param("loaiDichVu", "Nhà và đất")
                        .param("ngayGiaoDich", LocalDate.now().plusDays(10).toString())
                        .param("donGia", "2500000")
                        .param("dienTich", "85.5"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/giao-dich"))
                .andExpect(flash().attributeExists("successMessage"));

        assertThat(giaoDichService.existsByMaGiaoDich("MGD-9999")).isTrue();

        mockMvc.perform(get("/giao-dich/MGD-9999"))
                .andExpect(status().isOk())
                .andExpect(view().name("giao-dich/detail"))
                .andExpect(model().attributeExists("giaoDich"));

        mockMvc.perform(post("/giao-dich/MGD-9999/xoa"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/giao-dich"))
                .andExpect(flash().attributeExists("successMessage"));

        assertThat(giaoDichService.existsByMaGiaoDich("MGD-9999")).isFalse();
    }

    @Test
    void listPageShouldRenderVietnameseFormattingAndEmptyState() throws Exception {
        mockMvc.perform(get("/giao-dich"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Danh sách giao dịch nhà đất")))
                .andExpect(content().string(containsString("Thêm mới")))
                .andExpect(content().string(containsString("Tất cả")))
                .andExpect(content().string(containsString("Tìm kiếm")))
                .andExpect(content().string(containsString("Thao tác")))
                .andExpect(content().string(containsString("Nguyễn Vân Anh")))
                .andExpect(content().string(containsString("2.000.000")))
                .andExpect(content().string(containsString("/giao-dich/them-moi")))
                .andExpect(content().string(containsString("/giao-dich/MGD-0001")))
                .andExpect(content().string(not(containsString("Actions"))));

        mockMvc.perform(get("/giao-dich").param("tenKhachHang", "KhongTonTaiXYZ"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Không tìm thấy giao dịch phù hợp.")));
    }

    @Test
    void createFormValidationScenariosShouldReturnVietnameseMessages() throws Exception {
        Long validCustomerId = khachHangService.findAll().get(0).getMaKhachHang();

        // 1. Bỏ trống toàn bộ các trường
        mockMvc.perform(post("/giao-dich/them-moi"))
                .andExpect(status().isOk())
                .andExpect(view().name("giao-dich/create"))
                .andExpect(content().string(containsString("Vui lòng nhập mã giao dịch.")))
                .andExpect(content().string(containsString("Vui lòng chọn khách hàng.")))
                .andExpect(content().string(containsString("Vui lòng chọn loại bất động sản.")))
                .andExpect(content().string(containsString("Vui lòng chọn ngày giao dịch.")))
                .andExpect(content().string(containsString("Vui lòng nhập đơn giá.")))
                .andExpect(content().string(containsString("Vui lòng nhập diện tích.")));

        // 2. Mã sai định dạng, ngày quá khứ, đơn giá 500000, diện tích 20 (và giữ lại dữ liệu đã nhập)
        mockMvc.perform(post("/giao-dich/them-moi")
                        .param("maGiaoDich", "MGD-12A")
                        .param("maKhachHang", String.valueOf(validCustomerId))
                        .param("loaiDichVu", "Đất")
                        .param("ngayGiaoDich", LocalDate.now().minusDays(2).toString())
                        .param("donGia", "500000")
                        .param("dienTich", "20"))
                .andExpect(status().isOk())
                .andExpect(view().name("giao-dich/create"))
                .andExpect(content().string(containsString("MGD-12A")))
                .andExpect(content().string(containsString("Mã giao dịch phải có định dạng MGD-XXXX.")))
                .andExpect(content().string(containsString("Ngày giao dịch phải lớn hơn ngày hiện tại.")))
                .andExpect(content().string(containsString("Đơn giá phải lớn hơn 500.000 VND.")))
                .andExpect(content().string(containsString("Diện tích phải lớn hơn 20 m².")));

        // 3. Mã trùng & ngày hôm nay
        mockMvc.perform(post("/giao-dich/them-moi")
                        .param("maGiaoDich", "MGD-0001")
                        .param("maKhachHang", String.valueOf(validCustomerId))
                        .param("loaiDichVu", "Nhà và đất")
                        .param("ngayGiaoDich", LocalDate.now().toString())
                        .param("donGia", "1500000")
                        .param("dienTich", "60"))
                .andExpect(status().isOk())
                .andExpect(view().name("giao-dich/create"))
                .andExpect(content().string(containsString("Mã giao dịch đã tồn tại.")))
                .andExpect(content().string(containsString("Ngày giao dịch phải lớn hơn ngày hiện tại.")));

        // 4. Dữ liệu hợp lệ -> lưu thành công và hiện đúng thông báo
        mockMvc.perform(post("/giao-dich/them-moi")
                        .param("maGiaoDich", "MGD-8888")
                        .param("maKhachHang", String.valueOf(validCustomerId))
                        .param("loaiDichVu", "Nhà và đất")
                        .param("ngayGiaoDich", LocalDate.now().plusDays(7).toString())
                        .param("donGia", "1200000")
                        .param("dienTich", "45"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/giao-dich"))
                .andExpect(flash().attribute("successMessage", "Thêm mới giao dịch thành công."));

        assertThat(giaoDichService.deleteById("MGD-8888")).isTrue();
    }

    @Test
    void detailAndDeleteFlowShouldWorkProperly() throws Exception {
        // 1. Chi tiết giao dịch tồn tại (MGD-0001)
        mockMvc.perform(get("/giao-dich/MGD-0001"))
                .andExpect(status().isOk())
                .andExpect(view().name("giao-dich/detail"))
                .andExpect(content().string(containsString("Chi tiết giao dịch")))
                .andExpect(content().string(containsString("MGD-0001")))
                .andExpect(content().string(containsString("Nguyễn Vân Anh")))
                .andExpect(content().string(containsString("0905973155")))
                .andExpect(content().string(containsString("nguyenvananh@gmail.com")))
                .andExpect(content().string(containsString("2.000.000")))
                .andExpect(content().string(containsString("Bạn có muốn xóa giao dịch này không?")))
                .andExpect(content().string(containsString("/giao-dich/MGD-0001/xoa")));

        // 2. Không tìm thấy giao dịch
        mockMvc.perform(get("/giao-dich/MGD-4040"))
                .andExpect(status().isOk())
                .andExpect(view().name("giao-dich/detail"))
                .andExpect(content().string(containsString("Không tìm thấy giao dịch.")))
                .andExpect(content().string(containsString("Quay lại danh sách")));

        // 3. Không cho phép xóa bằng GET
        mockMvc.perform(get("/giao-dich/MGD-0001/xoa"))
                .andExpect(status().isMethodNotAllowed());
        assertThat(giaoDichService.existsByMaGiaoDich("MGD-0001")).isTrue();

        // 4. Tạo bản ghi tạm rồi xóa bằng POST và kiểm tra DB
        Long validCustomerId = khachHangService.findAll().get(0).getMaKhachHang();
        mockMvc.perform(post("/giao-dich/them-moi")
                        .param("maGiaoDich", "MGD-7777")
                        .param("maKhachHang", String.valueOf(validCustomerId))
                        .param("loaiDichVu", "Đất")
                        .param("ngayGiaoDich", LocalDate.now().plusDays(12).toString())
                        .param("donGia", "1800000")
                        .param("dienTich", "75"))
                .andExpect(status().is3xxRedirection());

        assertThat(giaoDichService.existsByMaGiaoDich("MGD-7777")).isTrue();

        mockMvc.perform(post("/giao-dich/MGD-7777/xoa"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/giao-dich"))
                .andExpect(flash().attribute("successMessage", "Xóa giao dịch thành công."));

        assertThat(giaoDichService.existsByMaGiaoDich("MGD-7777")).isFalse();
    }

    @Test
    void searchAllEightScenariosShouldWorkProperly() throws Exception {
        // 1. Tìm tên khách hàng đầy đủ
        mockMvc.perform(get("/giao-dich").param("tenKhachHang", "Nguyễn Vân Anh"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("MGD-0001")))
                .andExpect(content().string(not(containsString("MGD-0002"))))
                .andExpect(content().string(containsString("Làm mới")));

        // 2. Tìm theo một phần tên (không phân biệt hoa thường)
        mockMvc.perform(get("/giao-dich").param("tenKhachHang", "nguyễn"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("MGD-0001")))
                .andExpect(content().string(containsString("MGD-0002")))
                .andExpect(content().string(not(containsString("MGD-0003"))));

        // 3. Tìm loại dịch vụ Đất
        mockMvc.perform(get("/giao-dich").param("loaiDichVu", "Đất"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("MGD-0002")))
                .andExpect(content().string(containsString("MGD-0004")))
                .andExpect(content().string(not(containsString("MGD-0001"))));

        // 4. Tìm loại dịch vụ Nhà và đất
        mockMvc.perform(get("/giao-dich").param("loaiDichVu", "Nhà và đất"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("MGD-0001")))
                .andExpect(content().string(containsString("MGD-0003")))
                .andExpect(content().string(not(containsString("MGD-0002"))));

        // 5. Tìm tên khách hàng kết hợp loại dịch vụ Đất
        mockMvc.perform(get("/giao-dich")
                        .param("tenKhachHang", "Nguyễn")
                        .param("loaiDichVu", "Đất"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("MGD-0002")))
                .andExpect(content().string(not(containsString("MGD-0001"))))
                .andExpect(content().string(not(containsString("MGD-0004"))));

        // 6. Tìm tên khách hàng kết hợp loại dịch vụ Nhà và đất
        mockMvc.perform(get("/giao-dich")
                        .param("tenKhachHang", "Nguyễn")
                        .param("loaiDichVu", "Nhà và đất"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("MGD-0001")))
                .andExpect(content().string(not(containsString("MGD-0002"))))
                .andExpect(content().string(not(containsString("MGD-0003"))));

        // 7. Tìm kiếm không có kết quả (giữ lại từ khóa và hiển thị thông báo phù hợp)
        mockMvc.perform(get("/giao-dich")
                        .param("tenKhachHang", "Không Tồn Tại")
                        .param("loaiDichVu", "Đất"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Không tìm thấy giao dịch phù hợp.")))
                .andExpect(content().string(containsString("Không Tồn Tại")))
                .andExpect(content().string(containsString("Làm mới")));

        // 8. Từ khóa chỉ chứa khoảng trắng & Làm mới tìm kiếm -> hiển thị toàn bộ
        mockMvc.perform(get("/giao-dich").param("tenKhachHang", "   "))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("MGD-0001")))
                .andExpect(content().string(containsString("MGD-0002")))
                .andExpect(content().string(containsString("MGD-0003")))
                .andExpect(content().string(containsString("MGD-0004")))
                .andExpect(content().string(not(containsString("Làm mới"))));
    }
}
