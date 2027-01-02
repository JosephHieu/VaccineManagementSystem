CREATE TABLE lich_tiem_chung (
    ma_lich_tiem         uuid         PRIMARY KEY,
    ma_vac_xin           uuid         NOT NULL REFERENCES vac_xin,
    ngay_tiem            date         NOT NULL,
    gio_bat_dau          time         NOT NULL,
    gio_ket_thuc         time         NOT NULL,
    so_luong_nguoi_tiem  integer      NOT NULL CHECK (so_luong_nguoi_tiem > 0),
    tuoi_toi_thieu_thang integer      NOT NULL CHECK (tuoi_toi_thieu_thang >= 0),
    tuoi_toi_da_thang    integer      CHECK (tuoi_toi_da_thang >= tuoi_toi_thieu_thang),
    dia_diem             varchar(255) NOT NULL,
    ghi_chu              varchar(500),
    trang_thai           varchar(20)  NOT NULL DEFAULT 'DANG_MO' CHECK (trang_thai IN ('DANG_MO', 'DA_HUY')),
    ly_do_huy            varchar(255),
    phien_ban            integer      NOT NULL DEFAULT 0,
    ngay_tao             timestamptz  NOT NULL DEFAULT now(),
    ngay_cap_nhat        timestamptz,
    CHECK (gio_ket_thuc > gio_bat_dau),
    CHECK ((trang_thai = 'DA_HUY') = (ly_do_huy IS NOT NULL))
);
CREATE INDEX ix_lich_tiem_chung_vac_xin ON lich_tiem_chung (ma_vac_xin);
CREATE INDEX ix_lich_tiem_chung_ngay ON lich_tiem_chung (ngay_tiem);

COMMENT ON TABLE lich_tiem_chung IS 'Một đợt tiêm một vắc xin; lô chọn lúc tiêm (D18). Không xóa, chỉ hủy (Q36)';
COMMENT ON COLUMN lich_tiem_chung.ngay_tiem IS 'Ngày và giờ của đợt đều theo giờ Việt Nam';
COMMENT ON COLUMN lich_tiem_chung.so_luong_nguoi_tiem IS 'Số lượng tối đa; không thấp hơn số đăng ký đang giữ chỗ (QT-11)';
COMMENT ON COLUMN lich_tiem_chung.tuoi_toi_da_thang IS 'Tính cả tháng này; để trống là không giới hạn';

CREATE TABLE chi_tiet_nv_tham_gia (
    ma_lich_tiem uuid NOT NULL REFERENCES lich_tiem_chung,
    ma_nhan_vien uuid NOT NULL REFERENCES nhan_vien,
    PRIMARY KEY (ma_lich_tiem, ma_nhan_vien)
);
CREATE INDEX ix_chi_tiet_nv_tham_gia_nhan_vien ON chi_tiet_nv_tham_gia (ma_nhan_vien);

CREATE TABLE chi_tiet_dk_tiem (
    ma_chi_tiet_dk_tiem uuid        PRIMARY KEY,
    ma_benh_nhan        uuid        NOT NULL REFERENCES benh_nhan,
    ma_vac_xin          uuid        NOT NULL REFERENCES vac_xin,
    ma_lich_tiem        uuid        REFERENCES lich_tiem_chung,
    trang_thai          varchar(20) NOT NULL
        CHECK (trang_thai IN ('CHO_DAT_LICH', 'DA_DANG_KY', 'DA_TIEM', 'DA_HUY', 'VANG_MAT')),
    ngay_tao            timestamptz NOT NULL DEFAULT now(),
    CHECK (trang_thai <> 'DA_DANG_KY' OR ma_lich_tiem IS NOT NULL)
);
CREATE INDEX ix_chi_tiet_dk_tiem_lich_tiem ON chi_tiet_dk_tiem (ma_lich_tiem);
CREATE INDEX ix_chi_tiet_dk_tiem_benh_nhan ON chi_tiet_dk_tiem (ma_benh_nhan);
CREATE INDEX ix_chi_tiet_dk_tiem_vac_xin ON chi_tiet_dk_tiem (ma_vac_xin);

COMMENT ON COLUMN chi_tiet_dk_tiem.ma_lich_tiem IS 'Để trống khi mới được kê đơn, chưa chọn đợt tiêm';
