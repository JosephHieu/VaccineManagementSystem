package vn.tiemchung.kho.repository;

import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import vn.tiemchung.kho.dto.response.DieuChinhTonResponse;
import vn.tiemchung.kho.entity.DieuChinhTon;

public interface DieuChinhTonRepository extends JpaRepository<DieuChinhTon, UUID> {

    @Query(value = """
            select new vn.tiemchung.kho.dto.response.DieuChinhTonResponse(
                d.maDieuChinh, d.soLuongCu, d.soLuongMoi, d.lyDo, t.hoTen, d.ngayTao)
            from DieuChinhTon d join TaiKhoan t on t.maTaiKhoan = d.maTaiKhoan
            where d.maLo = :maLo
            order by d.ngayTao desc, d.maDieuChinh""",
            countQuery = "select count(d) from DieuChinhTon d where d.maLo = :maLo")
    Page<DieuChinhTonResponse> lichSu(UUID maLo, Pageable trang);
}
