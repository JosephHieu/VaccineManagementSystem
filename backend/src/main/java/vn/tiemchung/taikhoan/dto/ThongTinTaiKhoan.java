package vn.tiemchung.taikhoan.dto;

/** Phần chung của các request, đã được kiểm tra. Chỉ dùng trong service. */
public record ThongTinTaiKhoan(
        String hoTen, String email, String cmnd, String noiO, String moTa, Integer namSinh, String sdt) {
}
