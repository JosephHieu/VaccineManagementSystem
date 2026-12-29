package vn.tiemchung.vacxin.repository;

import jakarta.persistence.LockModeType;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import vn.tiemchung.vacxin.entity.LoaiVacXin;

public interface LoaiVacXinRepository extends JpaRepository<LoaiVacXin, UUID> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select l from LoaiVacXin l where l.maLoaiVacXin = :ma")
    Optional<LoaiVacXin> timDeSua(UUID ma);
}
