package vn.tiemchung.taikhoan.service.impl;

import java.util.EnumSet;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.tiemchung.common.dto.PageResponse;
import vn.tiemchung.common.exception.AppException;
import vn.tiemchung.common.exception.ErrorCode;
import vn.tiemchung.common.security.VaiTro;
import vn.tiemchung.common.security.service.GioiHanThuService;
import vn.tiemchung.common.util.Chuoi;
import vn.tiemchung.common.util.RangBuoc;
import vn.tiemchung.common.util.TimKiem;
import vn.tiemchung.taikhoan.dto.ThongTinTaiKhoan;
import vn.tiemchung.taikhoan.dto.NguoiNhanThu;
import vn.tiemchung.taikhoan.dto.request.SuaTaiKhoanRequest;
import vn.tiemchung.taikhoan.dto.request.TaoKhachHangRequest;
import vn.tiemchung.taikhoan.dto.request.TaoTaiKhoanRequest;
import vn.tiemchung.taikhoan.dto.response.MatKhauTamResponse;
import vn.tiemchung.taikhoan.dto.response.NhanVienResponse;
import vn.tiemchung.taikhoan.dto.response.TaiKhoanChiTietResponse;
import vn.tiemchung.taikhoan.dto.response.TaiKhoanKhachResponse;
import vn.tiemchung.taikhoan.dto.response.TaiKhoanResponse;
import vn.tiemchung.taikhoan.entity.NhanVien;
import vn.tiemchung.taikhoan.entity.TaiKhoan;
import vn.tiemchung.taikhoan.mapper.TaiKhoanMapper;
import vn.tiemchung.taikhoan.repository.NhanVienRepository;
import vn.tiemchung.taikhoan.repository.PhanQuyenRepository;
import vn.tiemchung.taikhoan.repository.TaiKhoanRepository;
import vn.tiemchung.taikhoan.repository.TokenDatLaiRepository;
import vn.tiemchung.taikhoan.service.TaiKhoanService;

/** Thứ tự khóa dòng luôn là quyền ADMIN, tài khoản, rồi token, để không khóa chéo nhau. */
@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
class TaiKhoanServiceImpl implements TaiKhoanService {

    private static final Set<String> COT_SAP_XEP = Set.of("tenDangNhap", "hoTen", "email", "ngayTao");

    private final TaiKhoanRepository taiKhoan;
    private final PhanQuyenRepository phanQuyen;
    private final NhanVienRepository nhanVien;
    private final TokenDatLaiRepository token;
    private final PasswordEncoder bam;
    private final TaiKhoanMapper mapper;
    private final GioiHanThuService gioiHan;

    @Override
    @Transactional(readOnly = true)
    public PageResponse<TaiKhoanResponse> tim(String tuKhoa, Pageable trang) {
        return tim(tuKhoa, trang, false);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<TaiKhoanResponse> timKhachHang(String tuKhoa, Pageable trang) {
        return tim(tuKhoa, trang, true);
    }

    private PageResponse<TaiKhoanResponse> tim(String tuKhoa, Pageable trang, boolean chiKhachHang) {
        return PageResponse.from(taiKhoan
                .tim(TimKiem.mauChua(tuKhoa), chiKhachHang, TimKiem.trang(trang, COT_SAP_XEP, "maTaiKhoan"))
                .map(mapper::toResponse));
    }

    @Override
    @Transactional(readOnly = true)
    public TaiKhoanChiTietResponse xem(UUID ma) {
        return chiTiet(taiKhoan.timKemQuyen(ma).orElseThrow(TaiKhoanServiceImpl::khongTimThay));
    }

    private TaiKhoanChiTietResponse chiTiet(TaiKhoan t) {
        return mapper.toChiTiet(t, nhanVien.findByMaTaiKhoan(t.getMaTaiKhoan()).orElse(null));
    }

    @Override
    public MatKhauTamResponse tao(TaoTaiKhoanRequest yeuCau) {
        return taoVoiMatKhauTam(yeuCau.tenDangNhap(), mapper.toThongTin(yeuCau), yeuCau.vaiTro());
    }

    @Override
    public MatKhauTamResponse taoKhachHang(TaoKhachHangRequest yeuCau) {
        return taoVoiMatKhauTam(yeuCau.tenDangNhap(), mapper.toThongTin(yeuCau), EnumSet.of(VaiTro.KHACH_HANG));
    }

    private MatKhauTamResponse taoVoiMatKhauTam(String tenDangNhap, ThongTinTaiKhoan thongTin, Set<VaiTro> vaiTro) {
        String matKhau = MatKhau.sinhTam();
        TaiKhoan t = luuMoi(tenDangNhap, matKhau, thongTin, vaiTro);
        log.info("Tạo tài khoản maTaiKhoan={} vaiTro={}", t.getMaTaiKhoan(), vaiTro);
        return new MatKhauTamResponse(t.getMaTaiKhoan(), t.getTenDangNhap(), matKhau);
    }

    @Override
    public boolean taoAdminDauTien(String tenDangNhap, String email, String matKhau) {
        phanQuyen.khoaQuyenAdmin();
        if (taiKhoan.daCoAdmin()) {
            return false;
        }
        MatKhau.kiemTra(matKhau);
        luuMoi(tenDangNhap, matKhau, new ThongTinTaiKhoan("Quản trị viên", email, null, null, null, null, null),
                EnumSet.of(VaiTro.ADMIN));
        return true;
    }

    private TaiKhoan luuMoi(String tenDangNhap, String matKhau, ThongTinTaiKhoan thongTin, Set<VaiTro> vaiTro) {
        TaiKhoan t = new TaiKhoan(chuanHoa(tenDangNhap), bam.encode(matKhau));
        ganThongTin(t, thongTin);
        t.datQuyen(phanQuyen.findByTenQuyenIn(vaiTro));
        taiKhoan.save(t);
        ghiNgay();
        capNhatNhanVien(t, thongTin);
        return t;
    }

    @Override
    public TaiKhoanChiTietResponse sua(UUID ma, SuaTaiKhoanRequest yeuCau) {
        phanQuyen.khoaQuyenAdmin();
        TaiKhoan t = layDeSua(ma);
        if (t.getPhienBan() != yeuCau.phienBan()) {
            throw new AppException(ErrorCode.DU_LIEU_DA_THAY_DOI);
        }
        if (!yeuCau.vaiTro().contains(VaiTro.ADMIN)) {
            giuAdminCuoiCung(t);
        }
        ThongTinTaiKhoan thongTin = mapper.toThongTin(yeuCau);
        String emailCu = t.getEmail();
        ganThongTin(t, thongTin);
        ghiNgay();
        if (!t.getEmail().equals(emailCu)) {
            token.xoaCua(ma);
        }
        if (!t.getVaiTro().equals(yeuCau.vaiTro())) {
            t.datQuyen(phanQuyen.findByTenQuyenIn(yeuCau.vaiTro()));
        }
        capNhatNhanVien(t, thongTin);
        log.info("Cập nhật tài khoản maTaiKhoan={} vaiTro={}", ma, t.getVaiTro());
        return chiTiet(t);
    }

    /** Ghi xuống database ngay để biết tên đăng nhập hay email có bị trùng không. */
    private void ghiNgay() {
        try {
            taiKhoan.flush();
        } catch (DataIntegrityViolationException e) {
            if (RangBuoc.biViPham(e, "uq_tai_khoan_ten_dang_nhap")) {
                throw new AppException(ErrorCode.TEN_DANG_NHAP_DA_DUNG, "tenDangNhap");
            }
            if (RangBuoc.biViPham(e, "uq_tai_khoan_email")) {
                throw new AppException(ErrorCode.EMAIL_DA_DUNG, "email");
            }
            throw e;
        }
    }

    @Override
    public TaiKhoanChiTietResponse khoa(UUID ma) {
        phanQuyen.khoaQuyenAdmin();
        TaiKhoan t = layDeSua(ma);
        giuAdminCuoiCung(t);
        t.datTrangThai(false);
        token.xoaCua(ma);
        log.info("Khóa tài khoản maTaiKhoan={}", ma);
        return chiTiet(t);
    }

    @Override
    public TaiKhoanChiTietResponse moKhoa(UUID ma) {
        TaiKhoan t = layDeSua(ma);
        t.datTrangThai(true);
        log.info("Mở khóa tài khoản maTaiKhoan={}", ma);
        return chiTiet(t);
    }

    @Override
    public MatKhauTamResponse capMatKhauTam(UUID ma) {
        return capMatKhauTam(layDeSua(ma));
    }

    @Override
    public MatKhauTamResponse capMatKhauTamChoKhach(UUID ma) {
        TaiKhoan t = layDeSua(ma);
        if (!t.chiLaKhachHang()) {
            throw khongTimThay();
        }
        return capMatKhauTam(t);
    }

    @Override
    @Transactional(readOnly = true)
    public TaiKhoanKhachResponse timKhachHoatDong(String dinhDanh) {
        return taiKhoan.timKhachHoatDong(chuanHoa(dinhDanh)).map(mapper::toKhach)
                .orElseThrow(() -> new AppException(ErrorCode.TAI_KHOAN_KHACH_CHUA_DUNG, "dinhDanh"));
    }

    @Override
    @Transactional(readOnly = true)
    public void kiemTraKhachHoatDong(UUID ma) {
        if (!taiKhoan.laKhachHoatDong(ma)) {
            throw new AppException(ErrorCode.TAI_KHOAN_KHACH_CHUA_DUNG, "maTaiKhoan");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public TaiKhoanKhachResponse tomTat(UUID ma) {
        return mapper.toKhach(taiKhoan.findById(ma).orElseThrow(TaiKhoanServiceImpl::khongTimThay));
    }

    @Override
    @Transactional(readOnly = true)
    public NguoiNhanThu nguoiNhanThu(UUID ma) {
        TaiKhoan t = taiKhoan.findById(ma).orElseThrow(TaiKhoanServiceImpl::khongTimThay);
        return new NguoiNhanThu(t.getMaTaiKhoan(), t.getHoTen(), t.getEmail());
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<NhanVienResponse> nhanVienYTe(Pageable trang) {
        return PageResponse.from(nhanVien.nhanVienYTe(TimKiem.trangKhongSapXep(trang)));
    }

    @Override
    @Transactional(readOnly = true)
    public void kiemTraNhanVienYTe(Set<UUID> cacMaNhanVien) {
        if (nhanVien.demNhanVienYTe(cacMaNhanVien) != cacMaNhanVien.size()) {
            throw new AppException(ErrorCode.NHAN_VIEN_CHUA_DUNG, "maNhanVien");
        }
    }

    private MatKhauTamResponse capMatKhauTam(TaiKhoan t) {
        String matKhau = MatKhau.sinhTam();
        t.datMatKhau(bam.encode(matKhau), true);
        token.xoaCua(t.getMaTaiKhoan());
        gioiHan.xoaDangNhap(t.getTenDangNhap());
        log.info("Cấp mật khẩu tạm maTaiKhoan={}", t.getMaTaiKhoan());
        return new MatKhauTamResponse(t.getMaTaiKhoan(), t.getTenDangNhap(), matKhau);
    }

    private TaiKhoan layDeSua(UUID ma) {
        return taiKhoan.timDeSua(ma).orElseThrow(TaiKhoanServiceImpl::khongTimThay);
    }

    private void giuAdminCuoiCung(TaiKhoan t) {
        boolean laAdminHoatDong = t.isTrangThai() && t.getVaiTro().contains(VaiTro.ADMIN);
        if (laAdminHoatDong && taiKhoan.demAdminHoatDongKhac(t.getMaTaiKhoan()) == 0) {
            throw new AppException(ErrorCode.PHAI_CON_QUAN_TRI_VIEN);
        }
    }

    private static void ganThongTin(TaiKhoan t, ThongTinTaiKhoan i) {
        t.capNhatThongTin(i.hoTen().strip(), chuanHoa(i.email()), Chuoi.boTrong(i.cmnd()), Chuoi.boTrong(i.noiO()),
                Chuoi.boTrong(i.moTa()));
    }

    /** Có quyền nhân viên thì có hồ sơ nhân viên; mất quyền vẫn giữ hồ sơ để không mất lịch sử. */
    private void capNhatNhanVien(TaiKhoan t, ThongTinTaiKhoan i) {
        var hoSo = nhanVien.findByMaTaiKhoan(t.getMaTaiKhoan());
        if (hoSo.isEmpty() && t.chiLaKhachHang()) {
            // Không có chỗ lưu, nên báo lại thay vì lặng lẽ bỏ đi
            if (i.namSinh() != null) {
                throw new AppException(ErrorCode.CHI_DANH_CHO_NHAN_VIEN, "namSinh");
            }
            if (Chuoi.boTrong(i.sdt()) != null) {
                throw new AppException(ErrorCode.CHI_DANH_CHO_NHAN_VIEN, "sdt");
            }
            return;
        }
        NhanVien nv = hoSo.orElseGet(() -> new NhanVien(t.getMaTaiKhoan()));
        nv.capNhat(t.getHoTen(), i.namSinh(), Chuoi.boTrong(i.sdt()));
        nhanVien.save(nv);
    }

    static String chuanHoa(String s) {
        return s.strip().toLowerCase(Locale.ROOT);
    }

    private static AppException khongTimThay() {
        return new AppException(ErrorCode.TAI_KHOAN_KHONG_TON_TAI);
    }
}
