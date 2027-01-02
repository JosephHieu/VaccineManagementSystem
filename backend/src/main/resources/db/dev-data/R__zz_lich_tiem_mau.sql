-- DỮ LIỆU MẪU, chỉ profile dev nạp. Ngày, số lượng, địa điểm đều là bịa để thử giao diện.
-- Flyway chạy theo thứ tự tên nên file này chạy sau kho, bệnh nhân và vắc xin mẫu.
-- Không phân công nhân viên, vì dữ liệu mẫu không có tài khoản nhân viên y tế.
INSERT INTO lich_tiem_chung (ma_lich_tiem, ma_vac_xin, ngay_tiem, gio_bat_dau, gio_ket_thuc, so_luong_nguoi_tiem,
                             tuoi_toi_thieu_thang, tuoi_toi_da_thang, dia_diem, ghi_chu, trang_thai, ly_do_huy)
SELECT gen_random_uuid(), v.ma_vac_xin, current_date + m.con_ngay, m.tu::time, m.den::time, m.so_luong,
       v.tuoi_toi_thieu_thang, v.tuoi_toi_da_thang, m.dia_diem, 'Dữ liệu mẫu', m.trang_thai, m.ly_do
FROM (VALUES
    ('MAU-01', 20, '07:30', '11:00', 50, 'Điểm tiêm mẫu 1 (đủ liều)', 'DANG_MO', NULL),
    ('MAU-02', 25, '13:30', '16:30', 40, 'Điểm tiêm mẫu 2 (thiếu liều)', 'DANG_MO', NULL),
    ('MAU-01', -10, '08:00', '11:00', 30, 'Điểm tiêm mẫu 3 (đã qua)', 'DANG_MO', NULL),
    ('MAU-03', 15, '08:00', '10:00', 20, 'Điểm tiêm mẫu 4 (đã hủy)', 'DA_HUY', 'Lý do mẫu')
) AS m (ma, con_ngay, tu, den, so_luong, dia_diem, trang_thai, ly_do)
JOIN vac_xin v ON v.ma_hien_thi = m.ma
WHERE NOT EXISTS (SELECT 1 FROM lich_tiem_chung l WHERE l.dia_diem = m.dia_diem);

INSERT INTO chi_tiet_dk_tiem (ma_chi_tiet_dk_tiem, ma_benh_nhan, ma_vac_xin, ma_lich_tiem, trang_thai)
SELECT gen_random_uuid(), b.ma_benh_nhan, l.ma_vac_xin, l.ma_lich_tiem, m.trang_thai
FROM (VALUES
    ('Điểm tiêm mẫu 1 (đủ liều)', 'Bé Mẫu Một', 'DA_DANG_KY'),
    ('Điểm tiêm mẫu 2 (thiếu liều)', 'Bé Mẫu Hai', 'DA_DANG_KY'),
    ('Điểm tiêm mẫu 2 (thiếu liều)', 'Người Lớn Mẫu', 'DA_HUY'),
    ('Điểm tiêm mẫu 3 (đã qua)', 'Bé Mẫu Một', 'VANG_MAT')
) AS m (dia_diem, ten, trang_thai)
JOIN lich_tiem_chung l ON l.dia_diem = m.dia_diem
JOIN benh_nhan b ON b.ten_benh_nhan = m.ten
WHERE NOT EXISTS (SELECT 1 FROM chi_tiet_dk_tiem c
                  WHERE c.ma_lich_tiem = l.ma_lich_tiem AND c.ma_benh_nhan = b.ma_benh_nhan);
