import type { ReactNode } from 'react'
import { useForm } from 'react-hook-form'
import { Link } from 'react-router-dom'
import Button, { kieuNut } from '@/components/Button'
import DangTai from '@/components/DangTai'
import DauTrang from '@/components/DauTrang'
import Input from '@/components/Input'
import PhanTrang from '@/components/PhanTrang'
import Phieu from '@/components/Phieu'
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
      <DauTrang tieuDe={p.tieuDe} tomTat={data && `${data.totalItems.toLocaleString('vi-VN')} tài khoản`}>
        <Link className={kieuNut()} to={p.duongDanTao}>
          Tạo tài khoản
        </Link>
      </DauTrang>
      <form className="mb-5 flex max-w-xl items-end gap-2" role="search" onSubmit={(e) => void khiTim(e)}>
        <Input
          kieu="loc"
          type="search"
          className="min-w-0 grow"
          nhan="Tìm theo tên đăng nhập, họ tên hoặc email"
          {...register('tuKhoa')}
        />
        <Button kieu="phu">Tìm</Button>
      </form>
      <div className="mb-5 grid gap-3 empty:hidden">
        <ThongBaoLoi loi={p.loiThaoTac} />
        {p.matKhauTam && <MatKhauTamNotice ketQua={p.matKhauTam} />}
      </div>
      {error ? (
        <ThongBaoLoi loi={error} thuLai={() => void refetch()} />
      ) : !data ? (
        <DangTai />
      ) : data.totalItems === 0 ? (
        <KhongCo tuKhoa={p.loc.boLoc.tuKhoa} xoaLoc={() => p.loc.tim('')} />
      ) : (
        <>
          <TaiKhoanTable items={data.items} hienQuyen={p.hienQuyen} thaoTac={p.thaoTac} />
          <PhanTrang trang={data} donVi="tài khoản" onChuyen={p.loc.chuyenTrang} />
        </>
      )}
    </>
  )
}

function KhongCo({ tuKhoa, xoaLoc }: { tuKhoa: string; xoaLoc: () => void }) {
  return (
    <Phieu>
      <h2 className="text-muc-lon">{tuKhoa ? 'Không có tài khoản nào khớp' : 'Chưa có tài khoản nào'}</h2>
      {tuKhoa ? (
        <>
          <p className="wrap-anywhere">Không tìm thấy “{tuKhoa}”. Thử tên khác hoặc xem lại toàn bộ danh sách.</p>
          <Button kieu="phu" className="justify-self-start" onClick={xoaLoc}>
            Xóa bộ lọc
          </Button>
        </>
      ) : (
        <p>Bấm “Tạo tài khoản” để thêm người đầu tiên.</p>
      )}
    </Phieu>
  )
}
