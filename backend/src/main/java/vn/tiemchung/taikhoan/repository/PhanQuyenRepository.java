package vn.tiemchung.taikhoan.repository;

import jakarta.persistence.LockModeType;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import vn.tiemchung.common.security.VaiTro;
import vn.tiemchung.taikhoan.entity.PhanQuyen;

public interface PhanQuyenRepository extends JpaRepository<PhanQuyen, UUID> {

    List<PhanQuyen> findByTenQuyenIn(Collection<VaiTro> vaiTro);

    /** Xếp hàng các thao tác có thể làm thay đổi số Admin, để luôn còn ít nhất một. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select q from PhanQuyen q where q.tenQuyen = ADMIN")
    PhanQuyen khoaQuyenAdmin();
}
