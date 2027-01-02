import { zodResolver } from '@hookform/resolvers/zod'
import { useForm } from 'react-hook-form'
import { useAppDispatch } from '@/app/hooks'
import Button from '@/components/Button'
import { kieuChanHop } from '@/components/HopThoai'
import Input from '@/components/Input'
import ThongBaoLoi, { KhoiLoi } from '@/components/ThongBaoLoi'
import { dinhDangNgay, dinhDangSo } from '@/lib/dinhDang'
import { ganLoiVaoForm } from '@/lib/ganLoiVaoForm'
import { thanhLoiApi } from '@/lib/loiApi'
import { baoXong } from '@/lib/thongBaoSlice'
import { useHuyLichMutation } from '../api'
import { huyLichSchema } from '../schemas'
import type { LichTiem } from '../types'

/** Nội dung hộp thoại hủy đợt tiêm (Q36). Gửi kèm số người đang hiện, để không hủy nhiều người hơn số đã thấy. */
export default function HuyLichForm({ lich: l, onDong }: { lich: LichTiem; onDong: () => void }) {
  const [huy, { isLoading, error }] = useHuyLichMutation()
  const dispatch = useAppDispatch()
  const form = useForm({ resolver: zodResolver(huyLichSchema), defaultValues: { lyDoHuy: '' } })

  const khiGui = form.handleSubmit(async (v) => {
    const kq = await huy({ ma: l.maLichTiem, body: { ...v, phienBan: l.phienBan, soDangKy: l.soDangKy } })
    if (kq.error) {
      ganLoiVaoForm(thanhLoiApi(kq.error), form, ['lyDoHuy'])
      return
    }
    dispatch(baoXong(`Đã hủy đợt tiêm ngày ${dinhDangNgay(l.ngayTiem)}`))
    onDong()
  })

  const doiNoiKhac = error && thanhLoiApi(error).code === 'DU_LIEU_DA_THAY_DOI'
  return (
    <form onSubmit={(e) => void khiGui(e)} noValidate className="grid gap-5">
      <div className="grid gap-2 wrap-anywhere">
        <p>
          {l.tenVacXin}, ngày {dinhDangNgay(l.ngayTiem)}. Đợt đã hủy không mở lại được.
        </p>
        {l.soDangKy > 0 && (
          <p>
            <strong>{dinhDangSo(l.soDangKy)} người đã đăng ký sẽ bị hủy theo.</strong> Hệ thống chưa tự báo cho khách,
            hãy liên hệ với họ.
          </p>
        )}
      </div>
      {doiNoiKhac ? (
        <KhoiLoi>Đợt tiêm vừa thay đổi ở nơi khác. Hãy xem lại thông tin ở trên rồi hủy lại.</KhoiLoi>
      ) : (
        <ThongBaoLoi loi={error} />
      )}
      <Input nhan="Lý do hủy" required loi={form.formState.errors.lyDoHuy?.message} {...form.register('lyDoHuy')} />
      <div className={kieuChanHop}>
        <Button type="button" kieu="phu" onClick={onDong}>
          Không hủy
        </Button>
        <Button disabled={isLoading}>Hủy đợt tiêm</Button>
      </div>
    </form>
  )
}
