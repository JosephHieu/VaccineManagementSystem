package vn.tiemchung.kho.repository;

import jakarta.persistence.LockModeType;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import vn.tiemchung.kho.entity.NhaCungCap;

public interface NhaCungCapRepository extends JpaRepository<NhaCungCap, UUID> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select n from NhaCungCap n where n.maNhaCungCap = :ma")
    Optional<NhaCungCap> timDeSua(UUID ma);

    /** @param mau xem {@link vn.tiemchung.common.util.TimKiem#mauChua} */
    @Query("""
            select n from NhaCungCap n
            where cast(function('unaccent', lower(n.tenNhaCungCap)) as String)
                like cast(function('unaccent', :mau) as String) escape '!'""")
    Page<NhaCungCap> tim(String mau, Pageable trang);
}
