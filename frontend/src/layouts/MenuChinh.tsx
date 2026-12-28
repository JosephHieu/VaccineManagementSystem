import { KeyRound, LogOut } from 'lucide-react'
import { Dialog } from 'radix-ui'
import { matchPath, useLocation } from 'react-router-dom'
import type { MucChucNang } from '@/lib/vaiTro'
import MenuThem from './MenuThem'
import { LienKetMenu, NutMenu } from './MucMenu'

/** Số ô tối đa trên thanh dưới ở điện thoại, chưa kể "Thêm". */
const TOI_DA = 4

const DOI_MAT_KHAU = { duongDan: '/doi-mat-khau', nhan: 'Đổi mật khẩu', bieuTuong: KeyRound }

interface Props {
  chucNang: MucChucNang[]
  /** Đang dùng mật khẩu tạm thì chỉ được đăng xuất. */
  chiDangXuat: boolean
  dangXuat: () => void
  dangXuLy: boolean
}

/** Menu sau đăng nhập: thanh dưới ở điện thoại, thanh bên từ 768px. */
export default function MenuChinh({ chucNang, chiDangXuat, dangXuat, dangXuLy }: Props) {
  const { pathname } = useLocation()
  const mucDangXuat = { nhan: 'Đăng xuất', bieuTuong: LogOut, onClick: dangXuat, disabled: dangXuLy }

  const canThem = !chiDangXuat && chucNang.length + 2 > TOI_DA
  const trongThem = canThem ? [...chucNang.slice(TOI_DA), DOI_MAT_KHAU] : []
  // Thanh bên luôn hiện đủ; ở điện thoại các mục này chuyển vào bảng "Thêm"
  const anODienThoai = canThem ? 'max-md:hidden' : ''

  return (
    <nav aria-label="Chức năng" className="md:grow">
      <ul className="flex *:flex-1 md:h-full md:flex-col md:*:flex-none">
        {chucNang.map(({ duongDan, nhan, bieuTuong }, i) => (
          <li key={duongDan} className={i >= TOI_DA ? anODienThoai : undefined}>
            <LienKetMenu to={duongDan} nhan={nhan} bieuTuong={bieuTuong} />
          </li>
        ))}
        {!chiDangXuat && (
          <li className={`md:mt-auto ${anODienThoai}`}>
            <LienKetMenu to={DOI_MAT_KHAU.duongDan} nhan={DOI_MAT_KHAU.nhan} bieuTuong={DOI_MAT_KHAU.bieuTuong} />
          </li>
        )}
        <li className={chiDangXuat ? 'md:mt-auto' : anODienThoai}>
          <NutMenu {...mucDangXuat} />
        </li>
        {canThem && (
          <li className="md:hidden">
            <MenuThem dangMo={trongThem.some((m) => matchPath({ path: m.duongDan, end: false }, pathname))}>
              {trongThem.map(({ duongDan, nhan, bieuTuong }) => (
                <li key={duongDan}>
                  <Dialog.Close asChild>
                    <LienKetMenu kieu="bang" to={duongDan} nhan={nhan} bieuTuong={bieuTuong} />
                  </Dialog.Close>
                </li>
              ))}
              <li>
                <Dialog.Close asChild>
                  <NutMenu kieu="bang" {...mucDangXuat} />
                </Dialog.Close>
              </li>
            </MenuThem>
          </li>
        )}
      </ul>
    </nav>
  )
}
