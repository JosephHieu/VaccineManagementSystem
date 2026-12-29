import type { ReactNode } from 'react'
import { Link } from 'react-router-dom'
import { kieuNut } from '@/components/Button'
import DanhSachTrang from '@/components/DanhSachTrang'
import DauTrang from '@/components/DauTrang'
import OTimKiem from '@/components/OTimKiem'
import ThongBaoLoi from '@/components/ThongBaoLoi'
import type { useBoLoc } from '@/hooks/useBoLoc'
import type { PageResponse } from '@/lib/pageResponse'
import type { MatKhauTam, TaiKhoan } from '../types'
import MatKhauTamNotice from './MatKhauTamNotice'
import TaiKhoanTable from './TaiKhoanTable'

interface Props {
  tieuDe: string
  duongDanTao: string
  loc: ReturnType<typeof useBoLoc<'tuKhoa'>>
  ketQua: { data?: PageResponse<TaiKhoan>; error?: unknown; refetch: () => unknown }
  loiThaoTac: unknown
  matKhauTam?: MatKhauTam
  hienQuyen?: boolean
  thaoTac: (t: TaiKhoan) => ReactNode
}

/** Phần chung của trang danh sách TK-03 và TK-04. */
export default function DanhSachTaiKhoan(p: Props) {
  const { data } = p.ketQua

  return (
    <>
      <DauTrang tieuDe={p.tieuDe} tomTat={data && `${data.totalItems.toLocaleString('vi-VN')} tài khoản`}>
        <Link className={kieuNut()} to={p.duongDanTao}>
          Tạo tài khoản
        </Link>
      </DauTrang>
      <OTimKiem
        className="mb-5 max-w-xl"
        nhan="Tìm theo tên đăng nhập, họ tên hoặc email"
        tuKhoa={p.loc.boLoc.tuKhoa}
        onTim={(tuKhoa) => p.loc.loc({ tuKhoa })}
      />
      <div className="mb-5 grid gap-3 empty:hidden">
        <ThongBaoLoi loi={p.loiThaoTac} />
        {p.matKhauTam && <MatKhauTamNotice ketQua={p.matKhauTam} />}
      </div>
      <DanhSachTrang
        ketQua={p.ketQua}
        donVi="tài khoản"
        dangLoc={p.loc.dangLoc}
        xoaLoc={p.loc.xoaLoc}
        onChuyen={p.loc.chuyenTrang}
        goiYKhiTrong="Bấm “Tạo tài khoản” để thêm người đầu tiên."
      >
        {(items) => <TaiKhoanTable items={items} hienQuyen={p.hienQuyen} thaoTac={p.thaoTac} />}
      </DanhSachTrang>
    </>
  )
}
