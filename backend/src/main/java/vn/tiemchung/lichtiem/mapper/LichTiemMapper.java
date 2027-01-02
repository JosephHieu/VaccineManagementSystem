package vn.tiemchung.lichtiem.mapper;

import java.time.LocalDate;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import vn.tiemchung.benhnhan.dto.response.HoSoResponse;
import vn.tiemchung.lichtiem.dto.DangKyKemBenhNhan;
import vn.tiemchung.lichtiem.dto.DangKyKemLich;
import vn.tiemchung.lichtiem.dto.DotKemThongTin;
import vn.tiemchung.lichtiem.dto.LichKemThongTin;
import vn.tiemchung.lichtiem.dto.LyDoKhongChon;
import vn.tiemchung.lichtiem.dto.NhanVienCuaLich;
import vn.tiemchung.lichtiem.dto.ThongTinLich;
import vn.tiemchung.lichtiem.dto.TinhTrangDot;
import vn.tiemchung.lichtiem.dto.TinhTrangLich;
import vn.tiemchung.lichtiem.dto.request.SuaLichTiemRequest;
import vn.tiemchung.lichtiem.dto.request.TaoLichTiemRequest;
import vn.tiemchung.lichtiem.dto.response.DotTiemResponse;
import vn.tiemchung.lichtiem.dto.response.HoSoDangKyResponse;
import vn.tiemchung.lichtiem.dto.response.LichHenResponse;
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
    NguoiDangKyResponse toResponse(DangKyKemBenhNhan d, int tuoiThang, boolean chuaBaoDuoc);

    @Mapping(target = ".", source = "d.lich")
    @Mapping(target = "soChoConLai", expression = "java(d.soChoConLai())")
    DotTiemResponse toDotTiem(DotKemThongTin d, TinhTrangDot tinhTrang);

    @Mapping(target = "tuoiThang", source = "tuoiKhiTiem")
    HoSoDangKyResponse toHoSoDangKy(HoSoResponse hoSo, int tuoiKhiTiem, LyDoKhongChon lyDoKhongChon,
            List<LocalDate> ngayCungVacXin);

    @Mapping(target = ".", source = "d.lich")
    @Mapping(target = ".", source = "d.dangKy")
    @Mapping(target = "maLichTiem", source = "d.lich.maLichTiem")
    @Mapping(target = "maVacXin", source = "d.lich.maVacXin")
    @Mapping(target = "trangThai", source = "d.dangKy.trangThai")
    @Mapping(target = "tenBenhNhan", source = "d.benhNhan.tenBenhNhan")
    @Mapping(target = "lyDoHuy", source = "lyDoHuy")
    LichHenResponse toLichHen(DangKyKemLich d, boolean trungTamHuy, String lyDoHuy, boolean huyDuoc);
}
