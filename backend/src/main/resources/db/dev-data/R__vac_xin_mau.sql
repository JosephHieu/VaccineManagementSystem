-- DỮ LIỆU MẪU, chỉ profile dev nạp. Tên, tuổi và giá đều là số bịa để thử giao diện, không phải số liệu y tế.
INSERT INTO loai_vac_xin (ma_loai_vac_xin, ten_loai_vac_xin) VALUES
    (gen_random_uuid(), 'Loại mẫu 1'),
    (gen_random_uuid(), 'Loại mẫu 2')
ON CONFLICT DO NOTHING;

INSERT INTO vac_xin (ma_vac_xin, ma_hien_thi, ma_loai_vac_xin, ten_vac_xin, phong_ngua_benh, ham_luong,
                     do_tuoi_tiem_chung, tuoi_toi_thieu_thang, tuoi_toi_da_thang, dieu_kien_bao_quan, don_gia,
                     trang_thai)
SELECT gen_random_uuid(), m.ma, l.ma_loai_vac_xin, m.ten, m.benh, m.ham_luong, m.do_tuoi, m.tu, m.den, m.bao_quan,
       m.gia, m.dang_dung
FROM (VALUES
    ('MAU-01', 'Loại mẫu 1', 'Vắc xin mẫu A', 'Bệnh mẫu sởi', '1 liều mẫu', NULL, 1, 11, 'Bảo quản mẫu', 111000, true),
    ('MAU-02', 'Loại mẫu 1', 'Vắc xin mẫu B', 'Bệnh mẫu cúm', NULL, 'Độ tuổi mẫu', 22, NULL, NULL, 2222000, true),
    ('MAU-03', 'Loại mẫu 2', 'Vắc xin mẫu C miễn phí', 'Bệnh mẫu dại', '3 liều mẫu', NULL, 0, 33, NULL, 0, true),
    ('MAU-04', 'Loại mẫu 2', 'Vắc xin mẫu D ngừng dùng', 'Bệnh mẫu thủy đậu', NULL, NULL, 44, 55, NULL, 444000, false)
) AS m (ma, loai, ten, benh, ham_luong, do_tuoi, tu, den, bao_quan, gia, dang_dung)
JOIN loai_vac_xin l ON l.ten_loai_vac_xin = m.loai
ON CONFLICT DO NOTHING;
