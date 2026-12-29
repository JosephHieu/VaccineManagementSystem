-- DỮ LIỆU MẪU, chỉ profile dev nạp. Mọi tên, số lô, giá đều là số bịa để thử giao diện.
-- Tên file có "zz" để Flyway chạy sau R__vac_xin_mau.sql.
INSERT INTO nha_cung_cap (ma_nha_cung_cap, ten_nha_cung_cap, sdt, email, dia_chi) VALUES
    (gen_random_uuid(), 'Nhà cung cấp mẫu 1', '0000 000 001', 'ncc1@example.com', 'Địa chỉ mẫu 1'),
    (gen_random_uuid(), 'Nhà cung cấp mẫu 2', NULL, NULL, NULL)
ON CONFLICT DO NOTHING;

INSERT INTO lo_vac_xin (ma_lo, ma_vac_xin, ma_nha_cung_cap, so_lo, so_luong_nhap, so_luong, han_su_dung, ngay_nhan,
                        giay_phep, nuoc_san_xuat, gia_nhap)
SELECT gen_random_uuid(), v.ma_vac_xin, n.ma_nha_cung_cap, m.so_lo, m.nhap, m.con, current_date + m.con_ngay,
       current_date - 200, 'GP-MAU-' || m.so_lo, m.nuoc, m.gia
FROM (VALUES
    ('MAU-01', 'Nhà cung cấp mẫu 1', 'MAU-A1', 500, 480, 400, 'Nước mẫu 1', 77000),
    ('MAU-01', 'Nhà cung cấp mẫu 2', 'MAU-A2', 100, 35, 30, 'Nước mẫu 2', 78000),
    ('MAU-01', 'Nhà cung cấp mẫu 1', 'MAU-A3', 50, 12, -15, 'Nước mẫu 1', 76000),
    ('MAU-02', 'Nhà cung cấp mẫu 2', 'MAU-B1', 60, 0, 200, 'Nước mẫu 2', 1500000),
    ('MAU-04', 'Nhà cung cấp mẫu 1', 'MAU-D1', 20, 5, 60, 'Nước mẫu 1', 0)
) AS m (ma, ncc, so_lo, nhap, con, con_ngay, nuoc, gia)
JOIN vac_xin v ON v.ma_hien_thi = m.ma
JOIN nha_cung_cap n ON n.ten_nha_cung_cap = m.ncc
WHERE NOT EXISTS (SELECT 1 FROM lo_vac_xin l WHERE l.so_lo = m.so_lo);
