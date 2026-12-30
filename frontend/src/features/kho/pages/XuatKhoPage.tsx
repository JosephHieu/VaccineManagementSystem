import { useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import { kieuNut } from '@/components/Button'
import DangTai from '@/components/DangTai'
import DauTrang from '@/components/DauTrang'
import Phieu from '@/components/Phieu'
import ThongBaoLoi from '@/components/ThongBaoLoi'
import { dinhDangNgay, dinhDangSo } from '@/lib/dinhDang'
import { useLoQuery } from '../api'
import NhanTinhTrang from '../components/NhanTinhTrang'
import XuatKhoForm from '../components/XuatKhoForm'

/** KHO-03 */
export default function XuatKhoPage() {
  const { ma = '' } = useParams()
  return <XuatKho key={ma} ma={ma} />
}

function XuatKho({ ma }: { ma: string }) {
  const lo = useLoQuery(ma, { refetchOnMountOrArgChange: true })
  // Chờ số liều mới nhất rồi mới hiện form; đã hiện thì không gỡ ra khi tải lại, để không mất dữ liệu đang nhập
  // và vẫn thấy lỗi khi người khác vừa lấy hết liều
  const [hien, setHien] = useState<'FORM' | 'HET_HANG' | null>(null)
  if (!hien && lo.data && !lo.isFetching) setHien(lo.data.soLuong > 0 ? 'FORM' : 'HET_HANG')

  if (!hien && lo.error) return <ThongBaoLoi loi={lo.error} thuLai={() => void lo.refetch()} />
  if (!hien || !lo.data) return <DangTai />

  const l = lo.data
  return (
    <div className="max-w-xl">
      <DauTrang tieuDe={`Xuất lô ${l.soLo}`} tomTat={`${l.tenVacXin} · ${l.maHienThi}`} />
      <div className="mb-5 tabular-nums">
        <p>
          <span className={`font-tieu-de text-so-lon font-bold ${l.soLuong ? 'text-than' : 'text-do'}`}>
            {dinhDangSo(l.soLuong)}
          </span>{' '}
          liều trong kho
        </p>
        <p className="mt-1">
          Hạn dùng {dinhDangNgay(l.hanSuDung)} · <NhanTinhTrang lo={l} />
        </p>
      </div>
      {hien === 'FORM' ? (
        <XuatKhoForm lo={l} />
      ) : (
        <Phieu>
          <h2 className="text-muc-lon">Lô này không còn liều nào để xuất</h2>
          <div className="flex flex-wrap items-center gap-x-5 gap-y-2">
            <Link to="/kho" className={kieuNut()}>
              Về tồn kho
            </Link>
            <Link to="/kho/phieu-xuat" className={kieuNut({ kieu: 'dong', co: 'dong' })}>
              Xem lịch sử xuất
            </Link>
          </div>
        </Phieu>
      )}
    </div>
  )
}
