import type { ReactNode } from 'react'
import { useForm } from 'react-hook-form'
import { Link } from 'react-router-dom'
import Input from '@/components/Input'
import PhanTrang from '@/components/PhanTrang'
import ThongBaoLoi from '@/components/ThongBaoLoi'
import type { PageResponse } from '@/lib/pageResponse'
import type { MatKhauTam, TaiKhoan } from '../types'
import type { useBoLocTaiKhoan } from '../useBoLocTaiKhoan'
import MatKhauTamNotice from './MatKhauTamNotice'
import TaiKhoanTable from './TaiKhoanTable'

interface Props {
  tieuDe: string
  duongDanTao: string
  loc: ReturnType<typeof useBoLocTaiKhoan>
  ketQua: { data?: PageResponse<TaiKhoan>; error?: unknown; refetch: () => unknown }
  loiThaoTac: unknown
  matKhauTam?: MatKhauTam
  hienQuyen?: boolean
  thaoTac: (t: TaiKhoan) => ReactNode
}

/** Phần chung của trang danh sách TK-03 và TK-04. */
export default function DanhSachTaiKhoan(p: Props) {
  const { data, error, refetch } = p.ketQua
  const { register, handleSubmit } = useForm({ values: { tuKhoa: p.loc.boLoc.tuKhoa } })
  const khiTim = handleSubmit((v) => p.loc.tim(v.tuKhoa.trim()))

  return (
    <>
      <div className="dau-trang">
        <h1>{p.tieuDe}</h1>
        <Link className="nut" to={p.duongDanTao}>
          Tạo tài khoản
        </Link>
      </div>
      <form className="tim" role="search" onSubmit={(e) => void khiTim(e)}>
        <Input nhan="Tìm theo tên đăng nhập, họ tên hoặc email" {...register('tuKhoa')} />
        <button>Tìm</button>
      </form>
      <ThongBaoLoi loi={p.loiThaoTac} />
      {p.matKhauTam && <MatKhauTamNotice ketQua={p.matKhauTam} />}
      {error ? (
        <ThongBaoLoi loi={error} thuLai={() => void refetch()} />
      ) : !data ? (
        <p>Đang tải…</p>
      ) : data.totalItems === 0 ? (
        <p>Không có tài khoản nào.</p>
      ) : (
        <>
          <TaiKhoanTable items={data.items} hienQuyen={p.hienQuyen} thaoTac={p.thaoTac} />
          <PhanTrang trang={data} donVi="tài khoản" onChuyen={p.loc.chuyenTrang} />
        </>
      )}
    </>
  )
}
