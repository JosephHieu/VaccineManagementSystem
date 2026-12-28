package vn.tiemchung.auth.mapper;

import org.mapstruct.Mapper;
import vn.tiemchung.auth.dto.response.NguoiDungResponse;
import vn.tiemchung.taikhoan.dto.TaiKhoanDangNhap;

@Mapper
public interface NguoiDungMapper {

    NguoiDungResponse toResponse(TaiKhoanDangNhap t);
}
