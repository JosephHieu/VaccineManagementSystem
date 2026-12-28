import { Check } from 'lucide-react'
import type { MatKhauTam } from '../types'

export default function MatKhauTamNotice({ ketQua }: { ketQua: MatKhauTam }) {
  return (
    <section role="status" className="flex gap-3 bg-lien-la p-5">
      <Check aria-hidden="true" className="mt-0.5 size-5 shrink-0" strokeWidth={3} />
      <div className="min-w-0 wrap-anywhere">
        <p>
          Mật khẩu tạm của <strong>{ketQua.tenDangNhap}</strong>:
        </p>
        <code className="my-2 block font-sans text-muc-lon font-semibold select-all">{ketQua.matKhauTam}</code>
        <p>Hãy đưa cho người dùng ngay. Mật khẩu chỉ hiện một lần và phải đổi khi đăng nhập.</p>
      </div>
    </section>
  )
}
