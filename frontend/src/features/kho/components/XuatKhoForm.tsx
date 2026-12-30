import { zodResolver } from '@hookform/resolvers/zod'
import { useState } from 'react'
import { useForm, useWatch } from 'react-hook-form'
import { Link, useNavigate } from 'react-router-dom'
import { useAppDispatch, useAppSelector } from '@/app/hooks'
import Button, { kieuNut } from '@/components/Button'
import HopXacNhan, { type YeuCauXacNhan } from '@/components/HopXacNhan'
import Input from '@/components/Input'
import Phieu from '@/components/Phieu'
import Select from '@/components/Select'
import ThongBaoLoi, { KhoiLoi } from '@/components/ThongBaoLoi'
import { dinhDangSo } from '@/lib/dinhDang'
import { ganLoiVaoForm } from '@/lib/ganLoiVaoForm'
import { thanhLoiApi } from '@/lib/loiApi'
import { selectNguoiDung } from '@/lib/phienSlice'
import { baoXong } from '@/lib/thongBaoSlice'
import { usePhieuTheoYeuCauQuery, useXuatKhoMutation } from '../api'
import { CAC_LY_DO_XUAT, TEN_LY_DO_XUAT } from '../lyDoXuat'
import { docMaDaGui, nhoMaDaGui, quenMaDaGui } from '../maYeuCau'
import { xuatKhoSchema } from '../schemas'
import type { LoVacXin, XuatKhoInput } from '../types'
import PhieuDaLap from './PhieuDaLap'

/** KHO-03. Phiếu đã lập không sửa, không xóa được nên luôn hỏi lại trước khi gửi. */
export default function XuatKhoForm({ lo }: { lo: LoVacXin }) {
  const chuyenTrang = useNavigate()
  const dispatch = useAppDispatch()
  const maNguoi = useAppSelector(selectNguoiDung)?.maTaiKhoan ?? ''
  const [xuat, { isLoading, error, reset }] = useXuatKhoMutation()
  // Chỉ đổi khi người dùng chọn lập phiếu khác: mất mạng rồi gửi lại thì backend nhận ra, không xuất hai lần
  const [{ maYeuCau, daGuiTruoc }, setYeuCau] = useState(() => {
    const cu = docMaDaGui(maNguoi, lo.maLo)
    return { maYeuCau: cu ?? crypto.randomUUID(), daGuiTruoc: cu !== null }
  })
  const [vuaGui, setVuaGui] = useState<XuatKhoInput | null>(null)
  const [xacNhan, setXacNhan] = useState<YeuCauXacNhan | null>(null)
  const form = useForm({
    resolver: zodResolver(xuatKhoSchema),
    defaultValues: { lyDo: '', soLuong: '', noiNhan: '', ghiChu: '' },
  })
  const {
    register,
    control,
    formState: { errors },
  } = form
  const lyDo = useWatch({ control, name: 'lyDo' })
  // Không dùng `tinhTrang`: lô quá hạn mà vừa hết liều thì là "hết hàng"
  const hetHan = lo.soNgayCon < 0
  const loi = error && thanhLoiApi(error)
  const biTrung = loi?.code === 'PHIEU_DA_LAP'
  const phieuCu = usePhieuTheoYeuCauQuery(maYeuCau, { skip: !daGuiTruoc && !biTrung }).currentData
  const daLap = biTrung || !!phieuCu

  const gui = async (v: XuatKhoInput) => {
    // Nhớ trước khi gửi, vì trang có thể bị tải lại trong lúc chờ
    nhoMaDaGui(maNguoi, lo.maLo, maYeuCau)
    setVuaGui(v)
    const kq = await xuat({ ...v, maYeuCau, maLo: lo.maLo, maNhaCungCap: lo.maNhaCungCap })
    if (kq.error) {
      ganLoiVaoForm(thanhLoiApi(kq.error), form, ['lyDo', 'soLuong', 'noiNhan', 'ghiChu'])
      return
    }
    quenMaDaGui(maNguoi, lo.maLo)
    const { soLuong, soLo, soPhieu } = kq.data
    dispatch(baoXong(`Đã xuất ${dinhDangSo(soLuong)} liều lô ${soLo}, phiếu ${soPhieu}`))
    await chuyenTrang('/kho')
  }

  const lapPhieuKhac = () => {
    quenMaDaGui(maNguoi, lo.maLo)
    setYeuCau({ maYeuCau: crypto.randomUUID(), daGuiTruoc: false })
    setVuaGui(null)
    reset()
  }

  const khiGui = form.handleSubmit((v) => {
    if (v.soLuong > lo.soLuong) {
      form.setError('soLuong', { message: lo.soLuong ? `Lô chỉ còn ${dinhDangSo(lo.soLuong)} liều` : 'Lô không còn liều nào' }, { shouldFocus: true })
      return
    }
    setXacNhan({
      tieuDe: 'Xuất vắc xin?',
      noiDung: `${moTa(v, lo)}. Kho sẽ còn ${dinhDangSo(lo.soLuong - v.soLuong)} liều của lô này. Phiếu đã lập không sửa, không xóa được.`,
      nut: `Xuất ${dinhDangSo(v.soLuong)} liều`,
      khiDongY: () => void gui(v),
    })
  })

  return (
    <form onSubmit={(e) => void khiGui(e)} noValidate>
      <Phieu
        chan={
          <>
            <Button disabled={isLoading || daLap}>Xuất lô</Button>
            <Link to="/kho" className={kieuNut({ kieu: 'dong', co: 'dong' })}>
              {daLap ? 'Về tồn kho' : 'Hủy'}
            </Link>
          </>
        }
      >
        {daLap ? (
          <PhieuDaLap phieu={phieuCu} vuaGui={biTrung ? vuaGui : null} onLapPhieuKhac={lapPhieuKhac} />
        ) : loi?.code === 'DU_LIEU_DA_THAY_DOI' ? (
          <KhoiLoi>Nhà cung cấp của lô vừa được sửa. Hãy xem lại nơi nhận rồi xuất lại.</KhoiLoi>
        ) : (
          <>
            <ThongBaoLoi loi={error} />
            {loi && (loi.status === 0 || loi.status >= 500) && (
              <p>
                Chưa rõ phiếu đã được lập hay chưa. Hãy gửi lại ngay tại trang này: nếu phiếu đã lập, hệ thống sẽ báo
                và không xuất lần hai.
              </p>
            )}
          </>
        )}
        <div>
          <Select nhan="Lý do" required loi={errors.lyDo?.message} {...register('lyDo')}>
            <option value="">Chọn lý do</option>
            {CAC_LY_DO_XUAT.filter((l) => !hetHan || l !== 'CHUYEN_DI').map((l) => (
              <option key={l} value={l}>
                {TEN_LY_DO_XUAT[l]}
              </option>
            ))}
          </Select>
          {hetHan && <p className="mt-1 text-mo">Lô đã hết hạn nên chỉ được hủy hoặc trả nhà cung cấp.</p>}
        </div>
        <Input
          nhan="Số lượng (liều)"
          inputMode="numeric"
          required
          autoComplete="off"
          loi={errors.soLuong?.message}
          {...register('soLuong')}
        />
        {lyDo === 'TRA_NHA_CUNG_CAP' ? (
          <Input key="ncc" nhan="Nơi nhận" readOnly value={lo.tenNhaCungCap} />
        ) : (
          <Input
            key="noiNhan"
            nhan="Nơi nhận"
            required={lyDo === 'CHUYEN_DI'}
            loi={errors.noiNhan?.message}
            {...register('noiNhan')}
          />
        )}
        <Input
          nhan={lyDo === 'HUY' ? 'Ghi chú (vì sao hủy)' : 'Ghi chú'}
          required={lyDo === 'HUY'}
          loi={errors.ghiChu?.message}
          {...register('ghiChu')}
        />
      </Phieu>
      <HopXacNhan yeuCau={xacNhan} onDong={() => setXacNhan(null)} />
    </form>
  )
}

function moTa(v: XuatKhoInput, lo: LoVacXin): string {
  const soLieu = `${dinhDangSo(v.soLuong)} liều lô ${lo.soLo}`
  switch (v.lyDo) {
    case 'CHUYEN_DI':
      return `Chuyển ${soLieu} đến ${v.noiNhan}`
    case 'TRA_NHA_CUNG_CAP':
      return `Trả ${soLieu} cho ${lo.tenNhaCungCap}`
    case 'HUY':
      return `Hủy ${soLieu}`
  }
}
