import { useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import Button, { kieuNut } from '@/components/Button'
import DangTai from '@/components/DangTai'
import DauTrang from '@/components/DauTrang'
import HopThoai from '@/components/HopThoai'
import Phieu from '@/components/Phieu'
import ThongBaoLoi from '@/components/ThongBaoLoi'
import { dinhDangSo } from '@/lib/dinhDang'
import { useLoQuery, useTatCaNhaCungCapQuery } from '../api'
import DieuChinhForm from '../components/DieuChinhForm'
import LichSuDieuChinh from '../components/LichSuDieuChinh'
import NhanTinhTrang from '../components/NhanTinhTrang'
import SuaLoForm from '../components/SuaLoForm'

/** KHO-02 */
export default function SuaLoPage() {
  const { ma = '' } = useParams()
  return <SuaLo key={ma} ma={ma} />
}

function SuaLo({ ma }: { ma: string }) {
  const lo = useLoQuery(ma, { refetchOnMountOrArgChange: true })
  const ncc = useTatCaNhaCungCapQuery(undefined, { refetchOnMountOrArgChange: true })
  const [dangDieuChinh, setDangDieuChinh] = useState(false)
  // Form chỉ đọc giá trị ban đầu một lần nên chờ dữ liệu mới nhất; đã hiện thì không gỡ ra khi tải lại sau điều chỉnh
  const [daHien, setDaHien] = useState(false)
  if (!daHien && lo.data && ncc.data && !lo.isFetching && !ncc.isFetching) setDaHien(true)

  const loi = lo.error ?? ncc.error
  if (!daHien && loi) {
    return (
      <ThongBaoLoi
        loi={loi}
        thuLai={() => {
          if (lo.error) void lo.refetch()
          if (ncc.error) void ncc.refetch()
        }}
      />
    )
  }
  if (!daHien || !lo.data) return <DangTai />

  const l = lo.data
  return (
    <div className="grid max-w-xl gap-5">
      <div>
        <DauTrang tieuDe={`Lô ${l.soLo}`} tomTat={`${l.tenVacXin} · ${l.maHienThi}`} />
        <Link to="/kho" className={kieuNut({ kieu: 'dong', co: 'dong' })}>
          Về tồn kho
        </Link>
      </div>
      <Phieu
        chan={
          <>
            <Button kieu="phu" onClick={() => setDangDieuChinh(true)}>
              Điều chỉnh số lượng
            </Button>
            {l.soLuong > 0 && (
              <Link to={`/kho/lo/${l.maLo}/xuat`} className={kieuNut({ kieu: 'phu' })}>
                Xuất lô
              </Link>
            )}
          </>
        }
      >
        <div>
          <p className="tabular-nums">
            <span className={`font-tieu-de text-so-lon font-bold ${l.soLuong ? 'text-than' : 'text-do'}`}>
              {dinhDangSo(l.soLuong)}
            </span>{' '}
            liều trong kho
          </p>
          <p className="mt-1 text-mo tabular-nums">Nhập ban đầu {dinhDangSo(l.soLuongNhap)} liều</p>
          <p className="mt-2">
            <NhanTinhTrang lo={l} />
          </p>
        </div>
      </Phieu>
      <SuaLoForm lo={l} />
      <LichSuDieuChinh maLo={ma} />
      <HopThoai mo={dangDieuChinh} onDong={() => setDangDieuChinh(false)} tieuDe="Điều chỉnh số lượng">
        <DieuChinhForm lo={l} onDong={() => setDangDieuChinh(false)} />
      </HopThoai>
    </div>
  )
}
