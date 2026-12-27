import { zodResolver } from '@hookform/resolvers/zod'
import { FormProvider, useForm } from 'react-hook-form'
import { useNavigate } from 'react-router-dom'
import { useAppSelector } from '@/app/hooks'
import Input from '@/components/Input'
import ThongBaoLoi from '@/components/ThongBaoLoi'
import { ganLoiVaoForm } from '@/lib/ganLoiVaoForm'
import { thanhLoiApi } from '@/lib/loiApi'
import { selectNguoiDung } from '@/lib/phienSlice'
import { trangDau } from '@/lib/vaiTro'
import { useDoiMatKhauMutation } from '../api'
import MatKhauMoiFields from '../components/MatKhauMoiFields'
import { doiMatKhauSchema } from '../schemas'

/** TK-01 */
export default function DoiMatKhauPage() {
  const nguoiDung = useAppSelector(selectNguoiDung)
  const chuyenTrang = useNavigate()
  const [doiMatKhau, { isLoading, error }] = useDoiMatKhauMutation()
  const form = useForm({
    resolver: zodResolver(doiMatKhauSchema),
    defaultValues: { matKhauHienTai: '', matKhauMoi: '', nhapLai: '' },
  })
  if (!nguoiDung) return null

  const khiGui = form.handleSubmit(async ({ matKhauHienTai, matKhauMoi }) => {
    const kq = await doiMatKhau({ matKhauHienTai, matKhauMoi })
    if (kq.error) ganLoiVaoForm(thanhLoiApi(kq.error), form, ['matKhauHienTai', 'matKhauMoi'])
    else await chuyenTrang(trangDau(nguoiDung.vaiTro), { replace: true })
  })

  return (
    <FormProvider {...form}>
      <form onSubmit={(e) => void khiGui(e)} className="hep" noValidate>
        <h1>Đổi mật khẩu</h1>
        {nguoiDung.phaiDoiMatKhau && <p>Bạn đang dùng mật khẩu tạm. Hãy đặt mật khẩu riêng để tiếp tục.</p>}
        <ThongBaoLoi loi={error} />
        <Input
          nhan={nguoiDung.phaiDoiMatKhau ? 'Mật khẩu tạm' : 'Mật khẩu hiện tại'}
          type="password"
          autoComplete="current-password"
          required
          loi={form.formState.errors.matKhauHienTai?.message}
          {...form.register('matKhauHienTai')}
        />
        <MatKhauMoiFields />
        <button disabled={isLoading}>Đổi mật khẩu</button>
      </form>
    </FormProvider>
  )
}
