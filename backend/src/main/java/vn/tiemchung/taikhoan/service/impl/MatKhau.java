package vn.tiemchung.taikhoan.service.impl;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import vn.tiemchung.common.exception.AppException;
import vn.tiemchung.common.exception.ErrorCode;

/** Quy định về mật khẩu và cách sinh mật khẩu tạm. */
final class MatKhau {

    private static final int TOI_THIEU_KY_TU = 8;
    /** BCrypt chỉ dùng 72 byte đầu. */
    private static final int TOI_DA_BYTE = 72;

    /** Bỏ các ký tự dễ đọc nhầm: 0 O o 1 l I i. */
    private static final String KY_TU = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghjkmnpqrstuvwxyz23456789";
    private static final int DO_DAI_TAM = 12;
    private static final SecureRandom NGAU_NHIEN = new SecureRandom();

    private MatKhau() {
    }

    static String sinhTam() {
        StringBuilder s = new StringBuilder(DO_DAI_TAM);
        for (int i = 0; i < DO_DAI_TAM; i++) {
            s.append(KY_TU.charAt(NGAU_NHIEN.nextInt(KY_TU.length())));
        }
        return s.toString();
    }

    static void kiemTra(String matKhauMoi) {
        if (matKhauMoi.codePointCount(0, matKhauMoi.length()) < TOI_THIEU_KY_TU) {
            throw loi(ErrorCode.MAT_KHAU_QUA_NGAN);
        }
        if (matKhauMoi.getBytes(StandardCharsets.UTF_8).length > TOI_DA_BYTE) {
            throw loi(ErrorCode.MAT_KHAU_QUA_DAI);
        }
    }

    static AppException loi(ErrorCode ma) {
        return new AppException(ma, "matKhauMoi");
    }
}
