-- QT-02: một bệnh nhân chỉ có một đăng ký còn hiệu lực trong mỗi đợt. Hủy rồi thì đăng ký lại được (Q45).
CREATE UNIQUE INDEX ux_dang_ky_mot_lan ON chi_tiet_dk_tiem (ma_lich_tiem, ma_benh_nhan)
    WHERE trang_thai <> 'DA_HUY';

-- Q43: email gần nhất của đăng ký, để nhân viên biết ai chưa được báo
ALTER TABLE chi_tiet_dk_tiem
    ADD COLUMN ma_thu         uuid,
    ADD COLUMN loai_thu       varchar(20) CHECK (loai_thu IN ('DANG_KY', 'KHACH_HUY', 'HUY_DOT', 'DOI_LICH')),
    ADD COLUMN trang_thai_thu varchar(20) CHECK (trang_thai_thu IN ('CHO_GUI', 'DA_GUI', 'LOI')),
    ADD COLUMN thoi_diem_thu  timestamptz,
    ADD CONSTRAINT ck_chi_tiet_dk_tiem_thu
        CHECK (num_nulls(ma_thu, loai_thu, trang_thai_thu, thoi_diem_thu) IN (0, 4));

COMMENT ON COLUMN chi_tiet_dk_tiem.ma_thu IS 'Đổi mỗi lần có email mới, để kết quả của email cũ không ghi đè';
COMMENT ON COLUMN chi_tiet_dk_tiem.trang_thai_thu IS 'DA_GUI: máy chủ email đã nhận, không chắc khách đã đọc';
COMMENT ON COLUMN chi_tiet_dk_tiem.thoi_diem_thu IS 'Lúc cần gửi';
