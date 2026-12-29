CREATE TABLE nha_cung_cap (
    ma_nha_cung_cap  uuid         PRIMARY KEY,
    ten_nha_cung_cap varchar(255) NOT NULL,
    sdt              varchar(20),
    email            varchar(254),
    dia_chi          varchar(255),
    phien_ban        integer      NOT NULL DEFAULT 0,
    ngay_tao         timestamptz  NOT NULL DEFAULT now(),
    ngay_cap_nhat    timestamptz
);
CREATE UNIQUE INDEX uq_nha_cung_cap_ten ON nha_cung_cap (lower(ten_nha_cung_cap));

CREATE TABLE lo_vac_xin (
    ma_lo           uuid          PRIMARY KEY,
    ma_vac_xin      uuid          NOT NULL REFERENCES vac_xin,
    ma_nha_cung_cap uuid          NOT NULL REFERENCES nha_cung_cap,
    so_lo           varchar(50)   NOT NULL,
    so_luong_nhap   integer       NOT NULL CHECK (so_luong_nhap > 0),
    so_luong        integer       NOT NULL CHECK (so_luong >= 0),
    han_su_dung     date          NOT NULL,
    ngay_nhan       date          NOT NULL,
    giay_phep       varchar(100)  NOT NULL,
    nuoc_san_xuat   varchar(100)  NOT NULL,
    gia_nhap        numeric(15,2) NOT NULL CHECK (gia_nhap >= 0),
    phien_ban       integer       NOT NULL DEFAULT 0,
    ngay_tao        timestamptz   NOT NULL DEFAULT now(),
    ngay_cap_nhat   timestamptz,
    CHECK (han_su_dung >= ngay_nhan)
);
-- Cũng dùng làm index cho khóa ngoại ma_vac_xin
CREATE UNIQUE INDEX uq_lo_vac_xin_dot_nhap ON lo_vac_xin (ma_vac_xin, lower(so_lo), ma_nha_cung_cap, ngay_nhan);
CREATE INDEX ix_lo_vac_xin_nha_cung_cap ON lo_vac_xin (ma_nha_cung_cap);
CREATE INDEX ix_lo_vac_xin_han_su_dung ON lo_vac_xin (han_su_dung);

COMMENT ON TABLE lo_vac_xin IS 'Mỗi đợt giao một dòng: cùng số lô được lặp lại nếu khác ngày nhận (Q17)';
COMMENT ON COLUMN lo_vac_xin.so_luong_nhap IS 'Số liều ghi lúc nhập, không đổi khi điều chỉnh (Q16)';
COMMENT ON COLUMN lo_vac_xin.so_luong IS 'Số liều còn trong kho';
COMMENT ON COLUMN lo_vac_xin.han_su_dung IS 'Vẫn dùng được trong ngày này';
COMMENT ON COLUMN lo_vac_xin.gia_nhap IS 'Giá một liều; 0 là hàng được cấp. Không đưa ra API ngoài kho';

CREATE TABLE dieu_chinh_ton (
    ma_dieu_chinh uuid         PRIMARY KEY,
    ma_lo         uuid         NOT NULL REFERENCES lo_vac_xin,
    ma_tai_khoan  uuid         NOT NULL REFERENCES tai_khoan,
    so_luong_cu   integer      NOT NULL CHECK (so_luong_cu >= 0),
    so_luong_moi  integer      NOT NULL CHECK (so_luong_moi >= 0),
    ly_do         varchar(255) NOT NULL,
    ngay_tao      timestamptz  NOT NULL DEFAULT now(),
    CHECK (so_luong_moi <> so_luong_cu)
);
CREATE INDEX ix_dieu_chinh_ton_lo ON dieu_chinh_ton (ma_lo, ngay_tao);
CREATE INDEX ix_dieu_chinh_ton_tai_khoan ON dieu_chinh_ton (ma_tai_khoan);

COMMENT ON TABLE dieu_chinh_ton IS 'Lịch sử sửa số lượng bằng tay (Q16). Chỉ thêm, không sửa hay xóa';
