package vn.tiemchung.vacxin.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class LoaiVacXin {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID maLoaiVacXin;

    private String tenLoaiVacXin;

    public LoaiVacXin(String tenLoaiVacXin) {
        this.tenLoaiVacXin = tenLoaiVacXin;
    }

    public void doiTen(String tenMoi) {
        tenLoaiVacXin = tenMoi;
    }
}
