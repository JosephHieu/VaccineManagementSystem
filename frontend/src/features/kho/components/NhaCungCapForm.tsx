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
import { useSuaNhaCungCapMutation, useThemNhaCungCapMutation } from '../api'
import { nhaCungCapSchema } from '../schemas'
import type { NhaCungCap } from '../types'

interface Props {
  /** Có khi sửa. */
  cu?: NhaCungCap
  onDong: () => void
}

/** Nội dung hộp thoại thêm hoặc sửa nhà cung cấp. */
export default function NhaCungCapForm({ cu, onDong }: Props) {
  const [them, kqThem] = useThemNhaCungCapMutation()
  const [sua, kqSua] = useSuaNhaCungCapMutation()
  const dispatch = useAppDispatch()
  const form = useForm({
    resolver: zodResolver(nhaCungCapSchema),
    defaultValues: {
      tenNhaCungCap: cu?.tenNhaCungCap ?? '',
      sdt: cu?.sdt ?? '',
      email: cu?.email ?? '',
      diaChi: cu?.diaChi ?? '',
    },
  })
  const {
    register,
    formState: { errors },
  } = form

  const khiGui = form.handleSubmit(async (v) => {
    const kq = await (cu ? sua({ ma: cu.maNhaCungCap, body: { ...v, phienBan: cu.phienBan } }) : them(v))
    if (kq.error) {
      ganLoiVaoForm(thanhLoiApi(kq.error), form, ['tenNhaCungCap', 'sdt', 'email', 'diaChi'])
      return
    }
    dispatch(baoXong(`${cu ? 'Đã lưu' : 'Đã thêm'} nhà cung cấp ${kq.data.tenNhaCungCap}`))
    onDong()
  })

  return (
    <form onSubmit={(e) => void khiGui(e)} noValidate className="grid gap-5">
      <ThongBaoLoi loi={kqThem.error ?? kqSua.error} />
      <Input nhan="Tên nhà cung cấp" required loi={errors.tenNhaCungCap?.message} {...register('tenNhaCungCap')} />
      <Input nhan="Số điện thoại" type="tel" loi={errors.sdt?.message} {...register('sdt')} />
      <Input nhan="Email" type="email" loi={errors.email?.message} {...register('email')} />
      <Input nhan="Địa chỉ" loi={errors.diaChi?.message} {...register('diaChi')} />
      <div className={kieuChanHop}>
        <Button type="button" kieu="phu" onClick={onDong}>
          Hủy
        </Button>
        <Button disabled={kqThem.isLoading || kqSua.isLoading}>{cu ? 'Lưu' : 'Thêm nhà cung cấp'}</Button>
      </div>
    </form>
  )
}
