CREATE TABLE gioi_han_thu (
    khoa    char(64)    PRIMARY KEY,
    so_lan  integer     NOT NULL CHECK (so_lan > 0),
    het_han timestamptz NOT NULL
);
CREATE INDEX ix_gioi_han_thu_het_han ON gioi_han_thu (het_han);

COMMENT ON TABLE gioi_han_thu IS 'Đếm lần đăng nhập và lần yêu cầu đặt lại mật khẩu, kể cả với tên và email không tồn tại';
COMMENT ON COLUMN gioi_han_thu.khoa IS 'SHA-256 dạng hex của loại thao tác kèm tên đăng nhập hoặc email';
COMMENT ON COLUMN gioi_han_thu.het_han IS 'Sau thời điểm này thì đếm lại từ đầu';
