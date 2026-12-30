import { Link } from 'react-router-dom'
import { kieuNut } from '@/components/Button'
import DangTai from '@/components/DangTai'
import DanhSachTrang from '@/components/DanhSachTrang'
import DauTrang from '@/components/DauTrang'
import ThongBaoLoi from '@/components/ThongBaoLoi'
import { useBoLoc } from '@/hooks/useBoLoc'
import { cn } from '@/lib/cn'
import { dinhDangSo } from '@/lib/dinhDang'
import { useLoTheoTinhTrangQuery, useTonKhoQuery } from '../api'
import BoLocTonKho from '../components/BoLocTonKho'
import DongTonKho from '../components/DongTonKho'
import PhieuCanXuLy from '../components/PhieuCanXuLy'

/** KHO-01. Phiếu cần xử lý không theo bộ lọc, để lọc không làm mất cảnh báo. */
export default function TonKhoPage() {
  const { boLoc, dangLoc, loc, xoaLoc, chuyenTrang } = useBoLoc('tuKhoa', 'maLoai', 'nuocSanXuat', 'tuoiThang')
  const ketQua = useTonKhoQuery(boLoc, { refetchOnMountOrArgChange: true })
  const het = useLoTheoTinhTrangQuery('HET_HAN', { refetchOnMountOrArgChange: true })
  const sap = useLoTheoTinhTrangQuery('SAP_HET_HAN', { refetchOnMountOrArgChange: true })
  // Chưa biết chắc là không có thì vẫn giữ chỗ, để danh sách không nhảy ngang
  const coViec = [het, sap].some((q) => !q.data || q.error || q.data.totalItems > 0)

  return (
    <>
      <DauTrang tieuDe="Tồn kho" tomTat={ketQua.data && `${dinhDangSo(ketQua.data.totalItems)} vắc xin`}>
        <div className="flex flex-wrap gap-3">
          <Link className={kieuNut({ kieu: 'phu' })} to="/kho/phieu-xuat">
            Lịch sử xuất
          </Link>
          <Link className={kieuNut({ kieu: 'phu' })} to="/kho/nha-cung-cap">
            Nhà cung cấp
          </Link>
          <Link className={kieuNut()} to="/kho/nhap-lo">
            Nhập lô
          </Link>
        </div>
      </DauTrang>
      <div
        className={cn('grid gap-7', coViec && 'xl:grid-cols-[21.875rem_minmax(0,1fr)] xl:items-start xl:gap-5')}
      >
        {coViec && (
          <div className="grid gap-5 md:grid-cols-2 xl:grid-cols-1">
            {(['HET_HAN', 'SAP_HET_HAN'] as const).map((t) => {
              const q = t === 'HET_HAN' ? het : sap
              if (q.error) return <ThongBaoLoi key={t} loi={q.error} thuLai={() => void q.refetch()} />
              return q.data ? <PhieuCanXuLy key={t} tinhTrang={t} trang={q.data} /> : <DangTai key={t} />
            })}
          </div>
        )}
        <section className="min-w-0">
          <h2 className="mb-3 text-muc-lon">Tất cả vắc xin</h2>
          <BoLocTonKho boLoc={boLoc} loc={loc} />
          <DanhSachTrang
            ketQua={ketQua}
            donVi="vắc xin"
            dangLoc={dangLoc}
            xoaLoc={xoaLoc}
            onChuyen={chuyenTrang}
            goiYKhiTrong="Bộ phận tài chính cần thêm vắc xin vào danh mục trước, sau đó bạn nhập lô."
          >
            {(items) => (
              <ul className="grid gap-0.5">
                {items.map((v) => (
                  <li key={v.maVacXin}>
                    <DongTonKho tonKho={v} />
                  </li>
                ))}
              </ul>
            )}
          </DanhSachTrang>
        </section>
      </div>
    </>
  )
}
