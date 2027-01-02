package vn.tiemchung.benhnhan.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import vn.tiemchung.benhnhan.dto.ThongTinBenhNhan;
import vn.tiemchung.benhnhan.dto.request.SuaBenhNhanRequest;
import vn.tiemchung.benhnhan.dto.request.TaoBenhNhanRequest;
import vn.tiemchung.benhnhan.dto.request.ThemHoSoRequest;
import vn.tiemchung.benhnhan.dto.response.BenhNhanChiTietResponse;
import vn.tiemchung.benhnhan.dto.response.BenhNhanResponse;
import vn.tiemchung.benhnhan.dto.response.HoSoResponse;
import vn.tiemchung.benhnhan.entity.BenhNhan;
import vn.tiemchung.taikhoan.dto.response.TaiKhoanKhachResponse;

@Mapper
public interface BenhNhanMapper {

    ThongTinBenhNhan toThongTin(TaoBenhNhanRequest r);

    ThongTinBenhNhan toThongTin(SuaBenhNhanRequest r);

    ThongTinBenhNhan toThongTin(ThemHoSoRequest r);

    HoSoResponse toHoSo(BenhNhan b, int tuoiThang);

    @Mapping(target = "daGanTaiKhoan", expression = "java(b.getMaTaiKhoan() != null)")
    BenhNhanResponse toResponse(BenhNhan b, int tuoiThang);

    /** @param taiKhoan null khi chưa gắn */
    @Mapping(target = "taiKhoan", source = "taiKhoan")
    BenhNhanChiTietResponse toChiTiet(BenhNhan b, int tuoiThang, TaiKhoanKhachResponse taiKhoan);
}
