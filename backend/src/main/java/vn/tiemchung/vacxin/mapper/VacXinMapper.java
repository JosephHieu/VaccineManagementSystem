package vn.tiemchung.vacxin.mapper;

import org.mapstruct.Mapper;
import vn.tiemchung.vacxin.dto.ThongTinVacXin;
import vn.tiemchung.vacxin.dto.request.SuaVacXinRequest;
import vn.tiemchung.vacxin.dto.request.TaoVacXinRequest;
import vn.tiemchung.vacxin.dto.response.LoaiVacXinResponse;
import vn.tiemchung.vacxin.dto.response.VacXinResponse;
import vn.tiemchung.vacxin.dto.response.VacXinTraCuuResponse;
import vn.tiemchung.vacxin.entity.LoaiVacXin;
import vn.tiemchung.vacxin.entity.VacXin;

@Mapper
public interface VacXinMapper {

    ThongTinVacXin toThongTin(TaoVacXinRequest r);

    ThongTinVacXin toThongTin(SuaVacXinRequest r);

    LoaiVacXinResponse toResponse(LoaiVacXin l);

    VacXinResponse toResponse(VacXin v);

    VacXinTraCuuResponse toTraCuu(VacXin v);
}
