CREATE TABLE phan_quyen (
    ma_quyen  uuid        PRIMARY KEY DEFAULT gen_random_uuid(),
    ten_quyen varchar(50) NOT NULL UNIQUE
);

COMMENT ON COLUMN phan_quyen.ten_quyen IS 'Mã vai trò theo mục 2 của SPEC; tên hiển thị do giao diện quyết định';

INSERT INTO phan_quyen (ten_quyen) VALUES
    ('ADMIN'),
    ('KHO'),
    ('TAI_CHINH'),
    ('HO_TRO'),
    ('Y_TE'),
    ('KHACH_HANG');
