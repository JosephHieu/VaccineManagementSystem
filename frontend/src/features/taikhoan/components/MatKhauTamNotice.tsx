import type { MatKhauTam } from '../types'

export default function MatKhauTamNotice({ ketQua }: { ketQua: MatKhauTam }) {
  return (
    <section role="status" className="mat-khau-tam">
      <p>
        Mật khẩu tạm của <strong>{ketQua.tenDangNhap}</strong>:
      </p>
      <code>{ketQua.matKhauTam}</code>
      <p>Hãy đưa cho người dùng ngay. Mật khẩu chỉ hiện một lần và phải đổi khi đăng nhập.</p>
    </section>
  )
}
