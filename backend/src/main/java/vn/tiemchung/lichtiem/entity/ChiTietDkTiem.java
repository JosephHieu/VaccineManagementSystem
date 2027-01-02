package vn.tiemchung.lichtiem.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.time.Instant;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import vn.tiemchung.lichtiem.dto.TrangThaiDangKy;

/** Một bệnh nhân trong một đợt tiêm, hoặc một mũi được kê đơn đang chờ đặt lịch. */
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ChiTietDkTiem {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID maChiTietDkTiem;

    private UUID maBenhNhan;
    private UUID maVacXin;
    private UUID maLichTiem;
    @Enumerated(EnumType.STRING)
    private TrangThaiDangKy trangThai;
    private Instant ngayTao = Instant.now();
}
