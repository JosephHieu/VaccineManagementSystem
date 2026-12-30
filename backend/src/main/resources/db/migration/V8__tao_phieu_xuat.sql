CREATE SEQUENCE seq_so_phieu_xuat;

CREATE TABLE phieu_xuat (
    ma_phieu_xuat uuid         PRIMARY KEY,
    so_phieu      varchar(20)  NOT NULL UNIQUE,
    ma_yeu_cau    uuid         NOT NULL CONSTRAINT uq_phieu_xuat_yeu_cau UNIQUE,
    ma_lo         uuid         NOT NULL REFERENCES lo_vac_xin,
    ma_tai_khoan  uuid         NOT NULL REFERENCES tai_khoan,
    so_luong      integer      NOT NULL CHECK (so_luong > 0),
    ly_do         varchar(30)  NOT NULL CHECK (ly_do IN ('CHUYEN_DI', 'TRA_NHA_CUNG_CAP', 'HUY')),
    noi_nhan      varchar(255),
    ghi_chu       varchar(500),
    ngay_xuat     timestamptz  NOT NULL DEFAULT now(),
    CHECK (ly_do = 'HUY' OR noi_nhan IS NOT NULL),
    CHECK (ly_do <> 'HUY' OR ghi_chu IS NOT NULL)
);
CREATE INDEX ix_phieu_xuat_lo ON phieu_xuat (ma_lo);
CREATE INDEX ix_phieu_xuat_tai_khoan ON phieu_xuat (ma_tai_khoan);
CREATE INDEX ix_phieu_xuat_ngay ON phieu_xuat (ngay_xuat);

COMMENT ON TABLE phieu_xuat IS 'Vắc xin rời trung tâm, không gồm việc tiêm (Q1). Chỉ thêm, không sửa hay xóa';
COMMENT ON COLUMN phieu_xuat.so_phieu IS 'Dạng PX-0001, lấy số từ seq_so_phieu_xuat; có thể nhảy số';
COMMENT ON COLUMN phieu_xuat.ma_yeu_cau IS 'Do form sinh ra, để gửi lại khi mất mạng không bị xuất hai lần';
COMMENT ON COLUMN phieu_xuat.ma_tai_khoan IS 'Người xuất';
COMMENT ON COLUMN phieu_xuat.noi_nhan IS 'Khi trả nhà cung cấp: tên nhà cung cấp tại lúc trả';
