CREATE SEQUENCE seq_ma_benh_nhan;

CREATE TABLE benh_nhan (
    ma_benh_nhan  uuid         PRIMARY KEY,
    ma_hien_thi   varchar(20)  NOT NULL UNIQUE,
    ma_tai_khoan  uuid         REFERENCES tai_khoan,
    ten_benh_nhan varchar(255) NOT NULL,
    ngay_sinh     date         NOT NULL,
    gioi_tinh     varchar(10)  NOT NULL CHECK (gioi_tinh IN ('NAM', 'NU')),
    nguoi_giam_ho varchar(255),
    dia_chi       varchar(255) NOT NULL,
    sdt           varchar(20)  NOT NULL,
    phien_ban     integer      NOT NULL DEFAULT 0,
    ngay_tao      timestamptz  NOT NULL DEFAULT now(),
    ngay_cap_nhat timestamptz
);
CREATE INDEX ix_benh_nhan_tai_khoan ON benh_nhan (ma_tai_khoan);
CREATE INDEX ix_benh_nhan_ngay_sinh ON benh_nhan (ngay_sinh);

COMMENT ON COLUMN benh_nhan.ma_hien_thi IS 'Mã để tìm và đọc qua điện thoại, dạng BN000123, lấy số từ seq_ma_benh_nhan; có thể nhảy số';
COMMENT ON COLUMN benh_nhan.ma_tai_khoan IS 'Người được xem hồ sơ này; một tài khoản có nhiều bệnh nhân (D7), để trống khi chưa gắn (Q25)';
COMMENT ON COLUMN benh_nhan.nguoi_giam_ho IS 'Bắt buộc khi dưới 18 tuổi (Q26); ứng dụng kiểm tra vì phụ thuộc ngày hiện tại';
COMMENT ON COLUMN benh_nhan.sdt IS 'Dạng liền, đầu 0 thay cho +84. Nhiều bệnh nhân được dùng chung một số';
