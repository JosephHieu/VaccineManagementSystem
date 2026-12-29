-- Để tìm được khi gõ không dấu
CREATE EXTENSION IF NOT EXISTS unaccent;

CREATE TABLE loai_vac_xin (
    ma_loai_vac_xin  uuid         PRIMARY KEY,
    ten_loai_vac_xin varchar(255) NOT NULL
);
CREATE UNIQUE INDEX uq_loai_vac_xin_ten ON loai_vac_xin (lower(ten_loai_vac_xin));

CREATE SEQUENCE seq_ma_vac_xin;

CREATE TABLE vac_xin (
    ma_vac_xin           uuid          PRIMARY KEY,
    ma_hien_thi          varchar(20)   NOT NULL UNIQUE,
    ma_loai_vac_xin      uuid          NOT NULL CONSTRAINT fk_vac_xin_loai REFERENCES loai_vac_xin,
    ten_vac_xin          varchar(255)  NOT NULL,
    phong_ngua_benh      varchar(255)  NOT NULL,
    ham_luong            varchar(255),
    do_tuoi_tiem_chung   varchar(255),
    tuoi_toi_thieu_thang integer       NOT NULL CHECK (tuoi_toi_thieu_thang >= 0),
    tuoi_toi_da_thang    integer       CHECK (tuoi_toi_da_thang >= tuoi_toi_thieu_thang),
    dieu_kien_bao_quan   varchar(255),
    don_gia              numeric(15,2) NOT NULL CHECK (don_gia >= 0),
    trang_thai           boolean       NOT NULL DEFAULT true,
    ngay_tao             timestamptz   NOT NULL DEFAULT now(),
    ngay_cap_nhat        timestamptz
);
CREATE INDEX ix_vac_xin_loai ON vac_xin (ma_loai_vac_xin);
CREATE UNIQUE INDEX uq_vac_xin_ten_ham_luong ON vac_xin (lower(ten_vac_xin), lower(coalesce(ham_luong, '')));

COMMENT ON TABLE vac_xin IS 'Hạn sử dụng nằm ở từng lô, không ở đây (D1)';
COMMENT ON COLUMN vac_xin.ma_hien_thi IS 'Mã cho người dùng đọc và tìm, dạng VX-0001, lấy số từ seq_ma_vac_xin';
COMMENT ON COLUMN vac_xin.do_tuoi_tiem_chung IS 'Chỉ để hiển thị; kiểm tra tuổi dùng hai cột số tháng (D3)';
COMMENT ON COLUMN vac_xin.tuoi_toi_da_thang IS 'Tính cả tháng này; để trống là không giới hạn';
COMMENT ON COLUMN vac_xin.don_gia IS '0 là miễn phí';
COMMENT ON COLUMN vac_xin.trang_thai IS 'true: đang dùng, false: ngừng sử dụng';
