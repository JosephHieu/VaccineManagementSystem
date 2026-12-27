CREATE TABLE refresh_token (
    token           char(64)    PRIMARY KEY,
    ma_tai_khoan    uuid        NOT NULL REFERENCES tai_khoan,
    phien_ban_phien integer     NOT NULL,
    ngay_het_han    timestamptz NOT NULL,
    ngay_tao        timestamptz NOT NULL DEFAULT now()
);
CREATE INDEX ix_refresh_token_tai_khoan ON refresh_token (ma_tai_khoan);

COMMENT ON COLUMN refresh_token.token IS 'SHA-256 dạng hex của token; token gốc chỉ có trong cookie của trình duyệt';
COMMENT ON COLUMN refresh_token.phien_ban_phien IS 'tai_khoan.phien_ban_phien lúc đăng nhập; khác nhau thì phiên hết hiệu lực';

-- Đăng nhập bằng JWT thay cho phiên lưu trên máy chủ. Hai bảng này chỉ chứa phiên tạm thời.
DROP TABLE spring_session_attributes;
DROP TABLE spring_session;
