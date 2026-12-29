ALTER TABLE vac_xin ADD COLUMN phien_ban integer NOT NULL DEFAULT 0;
ALTER TABLE tai_khoan ADD COLUMN phien_ban integer NOT NULL DEFAULT 0;

COMMENT ON COLUMN vac_xin.phien_ban IS 'Tăng mỗi lần sửa; form gửi lại số cũ thì bị từ chối, để không ghi đè người khác';
COMMENT ON COLUMN tai_khoan.phien_ban IS 'Tăng mỗi lần sửa thông tin hoặc quyền. Khác phien_ban_phien, vốn dùng cho đăng nhập';
