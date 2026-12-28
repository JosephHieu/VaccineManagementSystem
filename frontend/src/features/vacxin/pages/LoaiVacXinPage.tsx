import { useState } from 'react'
import { Link } from 'react-router-dom'
import { useAppDispatch } from '@/app/hooks'
import Button, { kieuNut } from '@/components/Button'
import DanhSachTrang from '@/components/DanhSachTrang'
import DauTrang from '@/components/DauTrang'
import HopThoai from '@/components/HopThoai'
import HopXacNhan, { type YeuCauXacNhan } from '@/components/HopXacNhan'
import ThongBaoLoi from '@/components/ThongBaoLoi'
import { useBoLoc } from '@/hooks/useBoLoc'
import { baoXong } from '@/lib/thongBaoSlice'
import { useDanhSachLoaiQuery, useXoaLoaiMutation } from '../api'
import LoaiVacXinForm from '../components/LoaiVacXinForm'
import type { LoaiVacXin } from '../types'

/** TC-01, phần loại vắc xin. */
export default function LoaiVacXinPage() {
  const { boLoc, xoaLoc, chuyenTrang } = useBoLoc()
  const ketQua = useDanhSachLoaiQuery({ page: boLoc.page }, { refetchOnMountOrArgChange: true })
  const [xoa, kqXoa] = useXoaLoaiMutation()
  const [dangSua, setDangSua] = useState<LoaiVacXin | 'MOI' | null>(null)
  const [yeuCau, setYeuCau] = useState<YeuCauXacNhan | null>(null)
  const dispatch = useAppDispatch()

  function khiXoa(l: LoaiVacXin) {
    setYeuCau({
      tieuDe: 'Xóa loại vắc xin?',
      noiDung: `${l.tenLoaiVacXin} sẽ bị xóa hẳn. Chỉ xóa được loại chưa có vắc xin nào.`,
      nut: 'Xóa loại',
      khiDongY: () =>
        void xoa(l.maLoaiVacXin).then((kq) => {
          if (!kq.error) dispatch(baoXong(`Đã xóa loại ${l.tenLoaiVacXin}`))
        }),
    })
  }

  return (
    <div className="max-w-180">
      <DauTrang tieuDe="Loại vắc xin" tomTat={ketQua.data && `${ketQua.data.totalItems} loại`}>
        <Button onClick={() => setDangSua('MOI')}>Thêm loại</Button>
      </DauTrang>
      <Link to="/tai-chinh/vac-xin" className={kieuNut({ kieu: 'dong', co: 'dong', className: 'mb-3' })}>
        Về danh mục vắc xin
      </Link>
      <div className="mb-5 empty:hidden">
        <ThongBaoLoi loi={kqXoa.error} />
      </div>
      <DanhSachTrang
        ketQua={ketQua}
        donVi="loại"
        dangLoc={false}
        xoaLoc={xoaLoc}
        onChuyen={chuyenTrang}
        goiYKhiTrong="Bấm “Thêm loại” để tạo loại đầu tiên."
      >
        {(items) => (
          <ul className="grid gap-0.5">
            {items.map((l) => (
              <li
                key={l.maLoaiVacXin}
                className="flex flex-wrap items-center justify-between gap-x-5 bg-giay px-4 pt-3 pb-1 md:py-1"
              >
                <span className="text-chu-dam wrap-anywhere">{l.tenLoaiVacXin}</span>
                <div className="flex gap-x-5 max-md:w-full">
                  <Button kieu="dong" co="dong" onClick={() => setDangSua(l)}>
                    Đổi tên
                  </Button>
                  <Button kieu="dong" co="dong" disabled={kqXoa.isLoading} onClick={() => khiXoa(l)}>
                    Xóa
                  </Button>
                </div>
              </li>
            ))}
          </ul>
        )}
      </DanhSachTrang>
      <HopThoai
        mo={dangSua !== null}
        onDong={() => setDangSua(null)}
        tieuDe={dangSua === 'MOI' ? 'Thêm loại vắc xin' : 'Đổi tên loại vắc xin'}
      >
        <LoaiVacXinForm cu={dangSua === 'MOI' ? undefined : (dangSua ?? undefined)} onDong={() => setDangSua(null)} />
      </HopThoai>
      <HopXacNhan yeuCau={yeuCau} onDong={() => setYeuCau(null)} />
    </div>
  )
}
