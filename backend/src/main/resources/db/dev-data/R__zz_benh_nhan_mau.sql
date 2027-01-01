-- DỮ LIỆU MẪU, chỉ profile dev nạp. Mọi họ tên, ngày sinh, địa chỉ, điện thoại đều là bịa, không phải bệnh nhân thật.
INSERT INTO benh_nhan (ma_benh_nhan, ma_hien_thi, ten_benh_nhan, ngay_sinh, gioi_tinh, nguoi_giam_ho, dia_chi, sdt)
SELECT gen_random_uuid(), 'BN' || lpad(nextval('seq_ma_benh_nhan')::text, 6, '0'), m.ten, m.ngay_sinh, m.gioi_tinh,
       m.giam_ho, 'Địa chỉ mẫu', m.sdt
FROM (VALUES
    ('Bé Mẫu Một', current_date - 100, 'NU', 'Phụ Huynh Mẫu', '0000000001'),
    ('Bé Mẫu Hai', current_date - 1500, 'NAM', 'Phụ Huynh Mẫu', '0000000001'),
    ('Người Lớn Mẫu', current_date - 12000, 'NAM', NULL, '0000000002')
) AS m (ten, ngay_sinh, gioi_tinh, giam_ho, sdt)
WHERE NOT EXISTS (SELECT 1 FROM benh_nhan b WHERE b.ten_benh_nhan = m.ten);
