package vn.tiemchung.taikhoan.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import vn.tiemchung.common.security.VaiTro;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PhanQuyen {

    @Id
    private UUID maQuyen;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    private VaiTro tenQuyen;
}
