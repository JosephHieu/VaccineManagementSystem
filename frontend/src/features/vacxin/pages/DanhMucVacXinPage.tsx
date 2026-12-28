import { useState } from 'react'
import { Link } from 'react-router-dom'
import { useAppDispatch } from '@/app/hooks'
import Button, { kieuNut } from '@/components/Button'
import DanhSachTrang from '@/components/DanhSachTrang'
import DauTrang from '@/components/DauTrang'
import HopXacNhan, { type YeuCauXacNhan } from '@/components/HopXacNhan'
import OTimKiem from '@/components/OTimKiem'
import Select from '@/components/Select'
import ThongBaoLoi from '@/components/ThongBaoLoi'
import { useBoLoc } from '@/hooks/useBoLoc'
import { baoXong } from '@/lib/thongBaoSlice'
import { useDanhSachVacXinQuery, useDoiTrangThaiVacXinMutation } from '../api'
import ChonLoai from '../components/ChonLoai'
import VacXinTable from '../components/VacXinTable'
import type { VacXin } from '../types'

/** TC-01 */
export default function DanhMucVacXinPage() {
  const { boLoc, dangLoc, loc, xoaLoc, chuyenTrang } = useBoLoc('tuKhoa', 'maLoai', 'trangThai')
  const ketQua = useDanhSachVacXinQuery(boLoc, { refetchOnMountOrArgChange: true })
  const [doiTrangThai, doi] = useDoiTrangThaiVacXinMutation()
  const [yeuCau, setYeuCau] = useState<YeuCauXacNhan | null>(null)
  const dispatch = useAppDispatch()

  async function doiNgay(v: VacXin) {
    const kq = await doiTrangThai({ ma: v.maVacXin, trangThai: !v.trangThai })
    if (!kq.error) dispatch(baoXong(`${v.trangThai ? 'Đã ngừng sử dụng' : 'Đã sử dụng lại'} ${v.tenVacXin}`))
  }

  function khiDoiTrangThai(v: VacXin) {
    if (!v.trangThai) {
      void doiNgay(v)
      return
    }
    setYeuCau({
      tieuDe: 'Ngừng sử dụng vắc xin?',
      noiDung: `Khách hàng sẽ không còn thấy ${v.tenVacXin} khi tra cứu. Bạn có thể sử dụng lại bất cứ lúc nào.`,
      nut: 'Ngừng sử dụng',
      khiDongY: () => void doiNgay(v),
    })
  }

  return (
    <>
      <DauTrang
        tieuDe="Vắc xin"
        tomTat={ketQua.data && `${ketQua.data.totalItems.toLocaleString('vi-VN')} vắc xin`}
      >
        <div className="flex flex-wrap gap-3">
          <Link className={kieuNut({ kieu: 'phu' })} to="/tai-chinh/vac-xin/loai">
            Loại vắc xin
          </Link>
          <Link className={kieuNut()} to="/tai-chinh/vac-xin/moi">
            Thêm vắc xin
          </Link>
        </div>
      </DauTrang>
      <div className="mb-5 grid grid-cols-2 items-end gap-3 md:grid-cols-[minmax(0,1fr)_10rem_10rem] xl:max-w-240 xl:grid-cols-[minmax(0,1fr)_14rem_11rem]">
        <OTimKiem
          className="col-span-2 md:col-span-1"
          nhan="Tìm theo mã, tên hoặc bệnh"
          tuKhoa={boLoc.tuKhoa}
          onTim={(tuKhoa) => loc({ tuKhoa })}
        />
        <ChonLoai maLoai={boLoc.maLoai} onChon={(maLoai) => loc({ maLoai })} />
        <Select
          kieu="loc"
          nhan="Trạng thái"
          value={boLoc.trangThai}
          onChange={(e) => loc({ trangThai: e.target.value })}
        >
          <option value="">Tất cả</option>
          <option value="true">Đang dùng</option>
          <option value="false">Ngừng sử dụng</option>
        </Select>
      </div>
      <div className="mb-5 empty:hidden">
        <ThongBaoLoi loi={doi.error} />
      </div>
      <DanhSachTrang
        ketQua={ketQua}
        donVi="vắc xin"
        dangLoc={dangLoc}
        xoaLoc={xoaLoc}
        onChuyen={chuyenTrang}
        goiYKhiTrong="Bấm “Thêm vắc xin” để bắt đầu danh mục."
      >
        {(items) => (
          <VacXinTable
            items={items}
            thaoTac={(v) => (
              <>
                <Link to={`/tai-chinh/vac-xin/${v.maVacXin}`} className={kieuNut({ kieu: 'dong', co: 'dong' })}>
                  Sửa
                </Link>
                <Button kieu="dong" co="dong" disabled={doi.isLoading} onClick={() => khiDoiTrangThai(v)}>
                  {v.trangThai ? 'Ngừng sử dụng' : 'Sử dụng lại'}
                </Button>
              </>
            )}
          />
        )}
      </DanhSachTrang>
      <HopXacNhan yeuCau={yeuCau} onDong={() => setYeuCau(null)} />
    </>
  )
}
