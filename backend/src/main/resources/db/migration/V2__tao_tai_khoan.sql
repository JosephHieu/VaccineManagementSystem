CREATE TABLE tai_khoan (
    ma_tai_khoan      uuid         PRIMARY KEY,
    ten_dang_nhap     varchar(50)  NOT NULL,
    mat_khau          varchar(255) NOT NULL,
    ho_ten            varchar(255) NOT NULL,
    cmnd              varchar(20),
    noi_o             varchar(255),
    mo_ta             text,
    email             varchar(254) NOT NULL,
    trang_thai        boolean      NOT NULL DEFAULT true,
    phai_doi_mat_khau boolean      NOT NULL DEFAULT true,
    phien_ban_phien   integer      NOT NULL DEFAULT 0,
    ngay_tao          timestamptz  NOT NULL DEFAULT now(),
    ngay_cap_nhat     timestamptz
);

CREATE UNIQUE INDEX uq_tai_khoan_ten_dang_nhap ON tai_khoan (lower(ten_dang_nhap));
CREATE UNIQUE INDEX uq_tai_khoan_email ON tai_khoan (lower(email));

COMMENT ON COLUMN tai_khoan.mat_khau IS 'Băm BCrypt';
COMMENT ON COLUMN tai_khoan.trang_thai IS 'true: hoạt động, false: bị khóa';
COMMENT ON COLUMN tai_khoan.phien_ban_phien IS 'Tăng khi khóa, đổi quyền hoặc đổi mật khẩu; phiên mang số cũ bị từ chối';

CREATE TABLE chi_tiet_phan_quyen (
    ma_quyen     uuid NOT NULL REFERENCES phan_quyen,
    ma_tai_khoan uuid NOT NULL REFERENCES tai_khoan,
    PRIMARY KEY (ma_quyen, ma_tai_khoan)
);
CREATE INDEX ix_chi_tiet_phan_quyen_tai_khoan ON chi_tiet_phan_quyen (ma_tai_khoan);

CREATE TABLE nhan_vien (
    ma_nhan_vien  uuid         PRIMARY KEY,
    ma_tai_khoan  uuid         NOT NULL UNIQUE REFERENCES tai_khoan,
    ten_nhan_vien varchar(255) NOT NULL,
    nam_sinh      integer      CHECK (nam_sinh >= 1900),
    sdt           varchar(20)
);

CREATE TABLE password_reset_tokens (
    id           uuid        PRIMARY KEY DEFAULT gen_random_uuid(),
    token        char(64)    NOT NULL UNIQUE,
    ma_tai_khoan uuid        NOT NULL REFERENCES tai_khoan,
    expiry_date  timestamptz NOT NULL,
    ngay_su_dung timestamptz
);
CREATE INDEX ix_password_reset_tokens_tai_khoan ON password_reset_tokens (ma_tai_khoan);

COMMENT ON COLUMN password_reset_tokens.token IS 'SHA-256 dạng hex của token; token gốc chỉ có trong email';

-- Theo schema-postgresql.sql của spring-session-jdbc 4.2.0
CREATE TABLE spring_session (
    primary_id            char(36) NOT NULL,
    session_id            char(36) NOT NULL,
    creation_time         bigint   NOT NULL,
    last_access_time      bigint   NOT NULL,
    max_inactive_interval int      NOT NULL,
    expiry_time           bigint   NOT NULL,
    principal_name        varchar(100),
    CONSTRAINT spring_session_pk PRIMARY KEY (primary_id)
);
CREATE UNIQUE INDEX spring_session_ix1 ON spring_session (session_id);
CREATE INDEX spring_session_ix2 ON spring_session (expiry_time);
CREATE INDEX spring_session_ix3 ON spring_session (principal_name);

CREATE TABLE spring_session_attributes (
    session_primary_id char(36)     NOT NULL,
    attribute_name     varchar(200) NOT NULL,
    attribute_bytes    bytea        NOT NULL,
    CONSTRAINT spring_session_attributes_pk PRIMARY KEY (session_primary_id, attribute_name),
    CONSTRAINT spring_session_attributes_fk FOREIGN KEY (session_primary_id)
        REFERENCES spring_session (primary_id) ON DELETE CASCADE
);
