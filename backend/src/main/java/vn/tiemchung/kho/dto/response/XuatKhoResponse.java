package vn.tiemchung.kho.dto.response;

import java.util.UUID;

/**
 * Kết quả vừa xuất.
 *
 * @param soLuongCon số liều còn lại của lô
 */
public record XuatKhoResponse(UUID maPhieuXuat, String soPhieu, UUID maLo, String soLo, int soLuong, int soLuongCon) {
}
