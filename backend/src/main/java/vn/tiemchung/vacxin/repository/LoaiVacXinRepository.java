package vn.tiemchung.vacxin.repository;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import vn.tiemchung.vacxin.entity.LoaiVacXin;

public interface LoaiVacXinRepository extends JpaRepository<LoaiVacXin, UUID> {
}
