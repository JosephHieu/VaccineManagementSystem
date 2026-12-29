import { zodResolver } from '@hookform/resolvers/zod'
import { useForm } from 'react-hook-form'
import { useAppDispatch } from '@/app/hooks'
import Button from '@/components/Button'
import { kieuChanHop } from '@/components/HopThoai'
import Input from '@/components/Input'
import ThongBaoLoi from '@/components/ThongBaoLoi'
import { dinhDangSo } from '@/lib/dinhDang'
import { ganLoiVaoForm } from '@/lib/ganLoiVaoForm'
import { thanhLoiApi } from '@/lib/loiApi'
import { baoXong } from '@/lib/thongBaoSlice'
import { useDieuChinhTonMutation } from '../api'
import { dieuChinhSchema } from '../schemas'
import type { LoVacXin } from '../types'

/** Nội dung hộp thoại điều chỉnh số lượng (Q16). */
export default function DieuChinhForm({ lo, onDong }: { lo: LoVacXin; onDong: () => void }) {
  const [dieuChinh, { isLoading, error }] = useDieuChinhTonMutation()
  const dispatch = useAppDispatch()
  const form = useForm({ resolver: zodResolver(dieuChinhSchema), defaultValues: { soLuongMoi: '', lyDo: '' } })
  const {
    register,
    formState: { errors },
  } = form

  const khiGui = form.handleSubmit(async (v) => {
    const kq = await dieuChinh({ ma: lo.maLo, body: { ...v, soLuongHienTai: lo.soLuong } })
    if (kq.error) {
      ganLoiVaoForm(thanhLoiApi(kq.error), form, ['soLuongMoi', 'lyDo'])
      return
    }
    dispatch(baoXong(`Đã điều chỉnh lô ${lo.soLo} còn ${dinhDangSo(kq.data.soLuong)} liều`))
    onDong()
  })

  const doiNoiKhac = error && thanhLoiApi(error).code === 'DU_LIEU_DA_THAY_DOI'
  return (
    <form onSubmit={(e) => void khiGui(e)} noValidate className="grid gap-5">
      <p>
        Lô {lo.soLo} đang có <strong className="tabular-nums">{dinhDangSo(lo.soLuong)} liều</strong>. Lần điều chỉnh này
        được lưu vào lịch sử, không xóa được.
      </p>
      {doiNoiKhac ? (
        <p role="alert" className="bg-lien-hong px-4 py-3 font-semibold text-do">
          Số lượng vừa thay đổi ở nơi khác. Hãy xem lại số liều đang có ở trên rồi điều chỉnh lại.
        </p>
      ) : (
        <ThongBaoLoi loi={error} />
      )}
      <Input
        nhan="Số liều thực tế"
        inputMode="numeric"
        required
        autoComplete="off"
        loi={errors.soLuongMoi?.message}
        {...register('soLuongMoi')}
      />
      <Input nhan="Lý do" required loi={errors.lyDo?.message} {...register('lyDo')} />
      <div className={kieuChanHop}>
        <Button type="button" kieu="phu" onClick={onDong}>
          Hủy
        </Button>
        <Button disabled={isLoading}>Điều chỉnh</Button>
      </div>
    </form>
  )
}
