package vn.tiemchung.lichtiem.mapper;

import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import vn.tiemchung.lichtiem.dto.DangKyKemBenhNhan;
import vn.tiemchung.lichtiem.dto.LichKemThongTin;
import vn.tiemchung.lichtiem.dto.NhanVienCuaLich;
import vn.tiemchung.lichtiem.dto.ThongTinLich;
import vn.tiemchung.lichtiem.dto.TinhTrangLich;
import vn.tiemchung.lichtiem.dto.request.SuaLichTiemRequest;
import vn.tiemchung.lichtiem.dto.request.TaoLichTiemRequest;
import vn.tiemchung.lichtiem.dto.response.LichTiemResponse;
import vn.tiemchung.lichtiem.dto.response.NguoiDangKyResponse;
import vn.tiemchung.lichtiem.dto.response.NhanVienThamGiaResponse;

@Mapper
public interface LichTiemMapper {

    ThongTinLich toThongTin(TaoLichTiemRequest r);

    ThongTinLich toThongTin(SuaLichTiemRequest r);

    NhanVienThamGiaResponse toResponse(NhanVienCuaLich n);

    @Mapping(target = ".", source = "l.lich")
    @Mapping(target = "cacNhanVien", source = "cacNhanVien")
    LichTiemResponse toResponse(LichKemThongTin l, TinhTrangLich tinhTrang, List<NhanVienCuaLich> cacNhanVien);

    @Mapping(target = ".", source = "d.dangKy")
    @Mapping(target = ".", source = "d.benhNhan")
    @Mapping(target = "maBenhNhan", source = "d.benhNhan.maBenhNhan")
    @Mapping(target = "ngayTao", source = "d.dangKy.ngayTao")
    NguoiDangKyResponse toResponse(DangKyKemBenhNhan d, int tuoiThang);
}
