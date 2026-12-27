package vn.tiemchung.taikhoan.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import vn.tiemchung.taikhoan.dto.SuaTaiKhoanRequest;
import vn.tiemchung.taikhoan.dto.TaiKhoanChiTietResponse;
import vn.tiemchung.taikhoan.dto.TaiKhoanDangNhap;
import vn.tiemchung.taikhoan.dto.TaiKhoanResponse;
import vn.tiemchung.taikhoan.dto.TaoKhachHangRequest;
import vn.tiemchung.taikhoan.dto.TaoTaiKhoanRequest;
import vn.tiemchung.taikhoan.dto.ThongTinTaiKhoan;
import vn.tiemchung.taikhoan.entity.NhanVien;
import vn.tiemchung.taikhoan.entity.TaiKhoan;

@Mapper
public interface TaiKhoanMapper {

    ThongTinTaiKhoan toThongTin(TaoTaiKhoanRequest r);

    ThongTinTaiKhoan toThongTin(SuaTaiKhoanRequest r);

    @Mapping(target = "moTa", ignore = true)
    @Mapping(target = "namSinh", ignore = true)
    @Mapping(target = "sdt", ignore = true)
    ThongTinTaiKhoan toThongTin(TaoKhachHangRequest r);

    TaiKhoanResponse toResponse(TaiKhoan t);

    /** @param nv hồ sơ nhân viên, hoặc null */
    @Mapping(target = "maTaiKhoan", source = "t.maTaiKhoan")
    TaiKhoanChiTietResponse toChiTiet(TaiKhoan t, NhanVien nv);

    TaiKhoanDangNhap toDangNhap(TaiKhoan t);
}
