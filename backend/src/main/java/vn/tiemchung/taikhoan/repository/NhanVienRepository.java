package vn.tiemchung.taikhoan.repository;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import vn.tiemchung.taikhoan.entity.NhanVien;

public interface NhanVienRepository extends JpaRepository<NhanVien, UUID> {

    Optional<NhanVien> findByMaTaiKhoan(UUID maTaiKhoan);
}
