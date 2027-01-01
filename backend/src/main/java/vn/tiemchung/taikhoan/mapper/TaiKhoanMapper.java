package vn.tiemchung.taikhoan.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import vn.tiemchung.taikhoan.dto.TaiKhoanDangNhap;
import vn.tiemchung.taikhoan.dto.ThongTinTaiKhoan;
import vn.tiemchung.taikhoan.dto.request.SuaTaiKhoanRequest;
import vn.tiemchung.taikhoan.dto.request.TaoKhachHangRequest;
import vn.tiemchung.taikhoan.dto.request.TaoTaiKhoanRequest;
import vn.tiemchung.taikhoan.dto.response.TaiKhoanChiTietResponse;
import vn.tiemchung.taikhoan.dto.response.TaiKhoanKhachResponse;
import vn.tiemchung.taikhoan.dto.response.TaiKhoanResponse;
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

    TaiKhoanKhachResponse toKhach(TaiKhoan t);

    /** @param nv hồ sơ nhân viên, hoặc null */
    @Mapping(target = "maTaiKhoan", source = "t.maTaiKhoan")
    TaiKhoanChiTietResponse toChiTiet(TaiKhoan t, NhanVien nv);

    TaiKhoanDangNhap toDangNhap(TaiKhoan t);
}
