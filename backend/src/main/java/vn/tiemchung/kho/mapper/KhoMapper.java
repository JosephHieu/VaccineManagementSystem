package vn.tiemchung.kho.mapper;

import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import vn.tiemchung.kho.dto.LoKemVacXin;
import vn.tiemchung.kho.dto.ThongTinLo;
import vn.tiemchung.kho.dto.TinhTrangLo;
import vn.tiemchung.kho.dto.VacXinKemTon;
import vn.tiemchung.kho.dto.request.NhapLoRequest;
import vn.tiemchung.kho.dto.request.SuaLoRequest;
import vn.tiemchung.kho.dto.response.LoVacXinResponse;
import vn.tiemchung.kho.dto.response.NhaCungCapResponse;
import vn.tiemchung.kho.dto.response.TonKhoResponse;
import vn.tiemchung.kho.entity.NhaCungCap;
import vn.tiemchung.vacxin.dto.response.LoaiVacXinResponse;
import vn.tiemchung.vacxin.entity.LoaiVacXin;

@Mapper
public interface KhoMapper {

    ThongTinLo toThongTin(NhapLoRequest r);

    ThongTinLo toThongTin(SuaLoRequest r);

    NhaCungCapResponse toResponse(NhaCungCap n);

    LoaiVacXinResponse toResponse(LoaiVacXin l);

    @Mapping(target = ".", source = "l.lo")
    @Mapping(target = "maNhaCungCap", source = "l.lo.nhaCungCap.maNhaCungCap")
    @Mapping(target = "tenNhaCungCap", source = "l.lo.nhaCungCap.tenNhaCungCap")
    LoVacXinResponse toResponse(LoKemVacXin l, TinhTrangLo tinhTrang, long soNgayCon);

    @Mapping(target = ".", source = "v.vacXin")
    TonKhoResponse toResponse(VacXinKemTon v, List<LoVacXinResponse> cacLo);
}
