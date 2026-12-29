import { zodResolver } from '@hookform/resolvers/zod'
import { useState } from 'react'
import { useForm } from 'react-hook-form'
import { Link, useNavigate } from 'react-router-dom'
import { useAppDispatch } from '@/app/hooks'
import Button, { kieuNut } from '@/components/Button'
import Phieu from '@/components/Phieu'
import ThongBaoLoi from '@/components/ThongBaoLoi'
import { dinhDangNgay, dinhDangSo } from '@/lib/dinhDang'
import { ganLoiVaoForm } from '@/lib/ganLoiVaoForm'
import { thanhLoiApi } from '@/lib/loiApi'
import { baoXong } from '@/lib/thongBaoSlice'
import { useSuaLoMutation } from '../api'
import { suaLoSchema } from '../schemas'
import type { LoVacXin } from '../types'
import ThongTinLoFields, { CAC_O_THONG_TIN } from './ThongTinLoFields'

/** Sửa thông tin lô. Không có số lượng: số lượng chỉ đổi qua điều chỉnh (Q16). */
export default function SuaLoForm({ lo }: { lo: LoVacXin }) {
  // Lô có thể được tải lại sau khi điều chỉnh. Giữ phiên bản lúc mở form, để không ghi đè thay đổi của người khác
  const [phienBan] = useState(lo.phienBan)
  const chuyenTrang = useNavigate()
  const dispatch = useAppDispatch()
  const [sua, { isLoading, error }] = useSuaLoMutation()
  const form = useForm({
    resolver: zodResolver(suaLoSchema),
    defaultValues: {
      maNhaCungCap: lo.maNhaCungCap,
      soLo: lo.soLo,
      hanSuDung: dinhDangNgay(lo.hanSuDung),
      ngayNhan: dinhDangNgay(lo.ngayNhan),
      giayPhep: lo.giayPhep,
      nuocSanXuat: lo.nuocSanXuat,
      giaNhap: dinhDangSo(lo.giaNhap),
    },
  })

  const khiGui = form.handleSubmit(async (v) => {
    const kq = await sua({ ma: lo.maLo, body: { ...v, phienBan } })
    if (kq.error) {
      ganLoiVaoForm(thanhLoiApi(kq.error), form, [...CAC_O_THONG_TIN])
      return
    }
    dispatch(baoXong(`Đã lưu lô ${kq.data.soLo}`))
    await chuyenTrang('/kho')
  })

  return (
    <form onSubmit={(e) => void khiGui(e)} noValidate>
      <Phieu
        chan={
          <>
            <Button disabled={isLoading}>Lưu</Button>
            <Link to="/kho" className={kieuNut({ kieu: 'dong', co: 'dong' })}>
              Hủy
            </Link>
          </>
        }
      >
        <h2 className="text-muc-lon">Thông tin lô</h2>
        <ThongBaoLoi loi={error} />
        <ThongTinLoFields register={form.register} errors={form.formState.errors} />
      </Phieu>
    </form>
  )
}
