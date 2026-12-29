import { zodResolver } from '@hookform/resolvers/zod'
import { useForm } from 'react-hook-form'
import { useAppDispatch } from '@/app/hooks'
import Button from '@/components/Button'
import { kieuChanHop } from '@/components/HopThoai'
import Input from '@/components/Input'
import ThongBaoLoi from '@/components/ThongBaoLoi'
import { ganLoiVaoForm } from '@/lib/ganLoiVaoForm'
import { thanhLoiApi } from '@/lib/loiApi'
import { baoXong } from '@/lib/thongBaoSlice'
import { useDoiTenLoaiMutation, useThemLoaiMutation } from '../api'
import { loaiVacXinSchema } from '../schemas'
import type { LoaiVacXin } from '../types'

interface Props {
  /** Có khi đổi tên. */
  cu?: LoaiVacXin
  onDong: () => void
}

/** Nội dung hộp thoại thêm hoặc đổi tên loại. */
export default function LoaiVacXinForm({ cu, onDong }: Props) {
  const [them, kqThem] = useThemLoaiMutation()
  const [doiTen, kqDoi] = useDoiTenLoaiMutation()
  const dispatch = useAppDispatch()
  const form = useForm({
    resolver: zodResolver(loaiVacXinSchema),
    defaultValues: { tenLoaiVacXin: cu?.tenLoaiVacXin ?? '' },
  })

  const khiGui = form.handleSubmit(async (body) => {
    const kq = await (cu ? doiTen({ ma: cu.maLoaiVacXin, body }) : them(body))
    if (kq.error) {
      ganLoiVaoForm(thanhLoiApi(kq.error), form, ['tenLoaiVacXin'])
      return
    }
    dispatch(baoXong(cu ? `Đã đổi tên thành ${kq.data.tenLoaiVacXin}` : `Đã thêm loại ${kq.data.tenLoaiVacXin}`))
    onDong()
  })

  const loiO = form.formState.errors.tenLoaiVacXin?.message
  return (
    <form onSubmit={(e) => void khiGui(e)} noValidate>
      <Input nhan="Tên loại" required loi={loiO} {...form.register('tenLoaiVacXin')} />
      {/* Lỗi của ô nhập đã hiện ngay dưới ô */}
      {!loiO && (
        <div className="mt-5 empty:hidden">
          <ThongBaoLoi loi={kqThem.error ?? kqDoi.error} />
        </div>
      )}
      <div className={kieuChanHop}>
        <Button type="button" kieu="phu" onClick={onDong}>
          Hủy
        </Button>
        <Button disabled={kqThem.isLoading || kqDoi.isLoading}>{cu ? 'Đổi tên' : 'Thêm loại'}</Button>
      </div>
    </form>
  )
}
